package com.jieqi.yangyang.module.weather;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jieqi.yangyang.module.admin.entity.SysConfig;
import com.jieqi.yangyang.module.admin.mapper.SysConfigMapper;
import com.jieqi.yangyang.module.weather.dto.WeatherData;
import com.jieqi.yangyang.module.weather.vo.ForecastDayVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.zip.GZIPInputStream;

/** 和风天气数据源（商业版专属域名），key 存于 sys_config */
@Slf4j
@Component
@RequiredArgsConstructor
public class QWeatherProvider implements WeatherProvider {

    private final SysConfigMapper configMapper;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5)).build();
    /** location_id → "lat,lon" 缓存（airquality v1 只收经纬度） */
    private final Map<String, String> coordCache = new ConcurrentHashMap<>();

    private String getKey() {
        SysConfig cfg = configMapper.selectOne(new LambdaQueryWrapper<SysConfig>()
                .eq(SysConfig::getConfigKey, "weather.qweather.key"));
        return cfg == null ? "" : cfg.getConfigValue();
    }

    @Override
    public WeatherData fetch(String cityCode, String cityName) {
        String key = getKey();
        WeatherData w = new WeatherData();
        w.setCityCode(cityCode);
        w.setCityName(cityName);
        try {
            JsonNode root = getJson("https://m87jpk3h4e.re.qweatherapi.com/v7/weather/now?location=" + cityCode + "&key=" + key);
            JsonNode err = root.path("error");
            if (!err.isMissingNode()) {
                log.warn("和风天气 API 拒绝: status={} detail={}",
                        err.path("status").asText(), err.path("detail").asText());
            }
            JsonNode now = root.path("now");
            w.setText(now.path("text").asText("多云"));
            w.setIcon(now.path("icon").asText("101"));
            w.setTemp(now.path("temp").asDouble());
            w.setFeelsLike(now.path("feelsLike").asDouble());
            w.setHumidity(now.path("humidity").asDouble());
            w.setWindDir(now.path("windDir").asText());
            w.setWindScale(now.path("windScale").asInt());
            w.setPrecip(now.path("precip").asDouble());
            w.setPressure(now.path("pressure").asDouble());
            try {
                // v7/air/now 已弃用；新 airquality v1 只收经纬度，先按 location_id 查经纬度再取 AQI
                String latLon = coordCache.computeIfAbsent(cityCode, c -> lookupCoord(c, key));
                if (latLon != null) {
                    JsonNode air = getJson("https://m87jpk3h4e.re.qweatherapi.com/airquality/v1/current/"
                            + latLon.replace(',', '/') + "?key=" + key);
                    w.setAqi(air.path("indexes").get(0).path("aqi").asInt(50));
                    for (JsonNode p : air.path("pollutants")) {
                        if ("pm2p5".equals(p.path("code").asText())) {
                            w.setPm25((int) Math.round(p.path("concentration").path("value").asDouble(30)));
                        }
                    }
                } else {
                    w.setAqi(50);
                    w.setPm25(30);
                }
            } catch (Exception ignored) {
                w.setAqi(50);
                w.setPm25(30);
            }
            w.setUv(3);
            w.setUpdateTime(LocalDateTime.now());
        } catch (Exception e) {
            log.warn("和风天气获取失败，返回空数据: {}", e.getMessage());
        }
        return w;
    }

    @Override
    public List<ForecastDayVO> forecast(String cityCode, String cityName) {
        String key = getKey();
        List<ForecastDayVO> result = new ArrayList<>();
        try {
            JsonNode root = getJson("https://m87jpk3h4e.re.qweatherapi.com/v7/weather/15d?location=" + cityCode + "&key=" + key);
            JsonNode daily = root.path("daily");
            for (JsonNode d : daily) {
                ForecastDayVO vo = new ForecastDayVO();
                vo.setDate(LocalDate.parse(d.path("fxDate").asText()));
                vo.setTempMax(d.path("tempMax").asInt());
                vo.setTempMin(d.path("tempMin").asInt());
                vo.setText(d.path("textDay").asText());
                result.add(vo);
            }
        } catch (Exception e) {
            log.warn("和风天气预报获取失败: {}", e.getMessage());
        }
        return result;
    }

    /** location_id → "lat,lon"，失败返回 null */
    private String lookupCoord(String locationId, String key) {
        try {
            JsonNode geo = getJson("https://m87jpk3h4e.re.qweatherapi.com/geo/v2/city/lookup?location=" + locationId + "&key=" + key);
            JsonNode loc = geo.path("location").get(0);
            if (loc.isMissingNode()) return null;
            return loc.path("lat").asText() + "," + loc.path("lon").asText();
        } catch (Exception e) {
            log.warn("和风经纬度查询失败: {}", e.getMessage());
            return null;
        }
    }

    private JsonNode getJson(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("Accept-Encoding", "gzip")
                .timeout(Duration.ofSeconds(5)).GET().build();
        HttpResponse<byte[]> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofByteArray());
        byte[] body = resp.body();
        if (isGzip(resp.headers().firstValue("content-encoding").orElse(""))) {
            body = gunzip(body);
        }
        return objectMapper.readTree(body);
    }

    private boolean isGzip(String encoding) {
        return encoding != null && encoding.toLowerCase().contains("gzip");
    }

    private byte[] gunzip(byte[] data) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(data));
             java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = gis.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }
}
