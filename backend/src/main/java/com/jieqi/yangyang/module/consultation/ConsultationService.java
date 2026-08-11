package com.jieqi.yangyang.module.consultation;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.enums.ConsultationStatus;
import com.jieqi.yangyang.common.enums.ReviewStatus;
import com.jieqi.yangyang.common.enums.Role;
import com.jieqi.yangyang.module.auth.entity.DoctorProfile;
import com.jieqi.yangyang.module.auth.entity.SysUser;
import com.jieqi.yangyang.module.auth.mapper.DoctorProfileMapper;
import com.jieqi.yangyang.module.auth.mapper.SysUserMapper;
import com.jieqi.yangyang.module.constitution.entity.UserConstitution;
import com.jieqi.yangyang.module.constitution.mapper.UserConstitutionMapper;
import com.jieqi.yangyang.module.consultation.dto.SendMessageRequest;
import com.jieqi.yangyang.module.consultation.dto.StartConsultationRequest;
import com.jieqi.yangyang.module.consultation.entity.ConsultationMessage;
import com.jieqi.yangyang.module.consultation.entity.ConsultationOrder;
import com.jieqi.yangyang.module.consultation.mapper.ConsultationMessageMapper;
import com.jieqi.yangyang.module.consultation.mapper.ConsultationOrderMapper;
import com.jieqi.yangyang.module.consultation.vo.OrderListVO;
import com.jieqi.yangyang.module.solarterm.SolarTermService;
import com.jieqi.yangyang.module.solarterm.vo.SolarTermDetailVO;
import com.jieqi.yangyang.module.weather.WeatherService;
import com.jieqi.yangyang.module.weather.vo.WeatherVO;
import com.jieqi.yangyang.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/** 在线问诊 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationOrderMapper orderMapper;
    private final ConsultationMessageMapper messageMapper;
    private final SysUserMapper userMapper;
    private final DoctorProfileMapper doctorProfileMapper;
    private final UserConstitutionMapper constitutionMapper;
    private final SolarTermService solarTermService;
    private final WeatherService weatherService;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;

    private static final DateTimeFormatter ORDER_NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /** 患者发起问诊 */
    @Transactional
    public ConsultationOrder start(StartConsultationRequest req) {
        Long patientId = SecurityUtils.currentUserId();
        if (patientId == null) {
            throw new BizException(401, "未登录");
        }
        if (patientId.equals(req.getDoctorId())) {
            throw new BizException(400, "不能给自己问诊");
        }
        // 医生必须是审核通过的 DOCTOR
        SysUser doctor = userMapper.selectById(req.getDoctorId());
        if (doctor == null || !Role.DOCTOR.equals(doctor.getRole())) {
            throw new BizException(400, "医生不存在");
        }
        DoctorProfile profile = doctorProfileMapper.selectOne(new LambdaQueryWrapper<DoctorProfile>()
                .eq(DoctorProfile::getUserId, req.getDoctorId()));
        if (profile == null || !ReviewStatus.APPROVED.equals(profile.getReviewStatus())) {
            throw new BizException(400, "该医生暂未通过资质审核");
        }

        ConsultationOrder order = new ConsultationOrder();
        order.setOrderNo(genOrderNo());
        order.setPatientId(patientId);
        order.setDoctorId(req.getDoctorId());
        order.setType(req.getType());
        order.setStatus(ConsultationStatus.PENDING.name());
        order.setSymptom(req.getSymptom());
        order.setPreConsult(buildPreConsult(patientId));
        orderMapper.insert(order);
        return order;
    }

    /** 当前用户参与的问诊列表（患者或医生） */
    public PageResult<OrderListVO> myOrders(String status, Long page, Long size) {
        Long userId = SecurityUtils.currentUserId();
        LambdaQueryWrapper<ConsultationOrder> qw = new LambdaQueryWrapper<>();
        qw.and(w -> w.eq(ConsultationOrder::getPatientId, userId).or().eq(ConsultationOrder::getDoctorId, userId));
        if (status != null && !status.isBlank()) {
            qw.eq(ConsultationOrder::getStatus, status);
        }
        qw.orderByDesc(ConsultationOrder::getId);
        return toOrderVOPage(orderMapper.selectPage(new Page<>(page, size), qw), userId);
    }

    /** 医生工作台列表（待接诊/进行中） */
    public PageResult<OrderListVO> doctorOrders(Long page, Long size) {
        Long doctorId = SecurityUtils.currentUserId();
        if (doctorId == null || !SecurityUtils.hasRole(Role.DOCTOR.name())) {
            throw new BizException(403, "仅医生可查看工作台");
        }
        LambdaQueryWrapper<ConsultationOrder> qw = new LambdaQueryWrapper<ConsultationOrder>()
                .eq(ConsultationOrder::getDoctorId, doctorId)
                .in(ConsultationOrder::getStatus,
                        ConsultationStatus.PENDING.name(), ConsultationStatus.IN_PROGRESS.name())
                .orderByDesc(ConsultationOrder::getId);
        return toOrderVOPage(orderMapper.selectPage(new Page<>(page, size), qw), doctorId);
    }

    /** 医生接诊 */
    public ConsultationOrder accept(Long orderId) {
        ConsultationOrder order = getOwnedOrder(orderId, Role.DOCTOR);
        checkStatus(order, ConsultationStatus.PENDING);
        order.setStatus(ConsultationStatus.ACCEPTED.name());
        orderMapper.updateById(order);
        return order;
    }

    /** 医生开始问诊 */
    public ConsultationOrder startSession(Long orderId) {
        ConsultationOrder order = getOwnedOrder(orderId, Role.DOCTOR);
        checkStatus(order, ConsultationStatus.ACCEPTED);
        order.setStatus(ConsultationStatus.IN_PROGRESS.name());
        order.setStartTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    /** 完成问诊 */
    public ConsultationOrder complete(Long orderId) {
        ConsultationOrder order = getOwnedOrder(orderId, Role.DOCTOR);
        checkStatus(order, ConsultationStatus.IN_PROGRESS);
        order.setStatus(ConsultationStatus.COMPLETED.name());
        order.setEndTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return order;
    }

    /** 患者取消问诊 */
    public ConsultationOrder cancel(Long orderId) {
        ConsultationOrder order = getOwnedOrder(orderId, Role.USER);
        checkStatus(order, ConsultationStatus.PENDING);
        order.setStatus(ConsultationStatus.CANCELLED.name());
        orderMapper.updateById(order);
        return order;
    }

    /** 消息列表（分页，倒序查最后一页） */
    public PageResult<ConsultationMessage> messages(Long orderId, Long page, Long size) {
        getOwnedOrder(orderId, null);
        LambdaQueryWrapper<ConsultationMessage> qw = new LambdaQueryWrapper<ConsultationMessage>()
                .eq(ConsultationMessage::getOrderId, orderId)
                .orderByDesc(ConsultationMessage::getId);
        Page<ConsultationMessage> p = messageMapper.selectPage(new Page<>(page, size), qw);
        List<ConsultationMessage> list = p.getRecords();
        list.sort((a, b) -> a.getId().compareTo(b.getId()));
        p.setRecords(list);
        return PageResult.of(p);
    }

    /** 发送消息并推送 WebSocket */
    @Transactional
    public ConsultationMessage sendMessage(Long orderId, SendMessageRequest req) {
        ConsultationOrder order = getOwnedOrder(orderId, null);
        if (ConsultationStatus.COMPLETED.name().equals(order.getStatus())
                || ConsultationStatus.CANCELLED.name().equals(order.getStatus())) {
            throw new BizException(400, "问诊已结束，无法发送消息");
        }
        ConsultationMessage msg = new ConsultationMessage();
        msg.setOrderId(orderId);
        msg.setSenderId(SecurityUtils.currentUserId());
        msg.setMsgType(req.getMsgType());
        msg.setContent(req.getContent());
        messageMapper.insert(msg);
        messagingTemplate.convertAndSend("/topic/consultation/" + orderId, msg);
        return msg;
    }

    /** 查看预诊快照 */
    public Map<String, Object> preConsult(Long orderId) {
        ConsultationOrder order = getOwnedOrder(orderId, null);
        if (order.getPreConsult() == null || order.getPreConsult().isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(order.getPreConsult(), new TypeReference<>() {});
        } catch (Exception e) {
            return Map.of();
        }
    }

    // ---------- 私有 ----------

    /** 校验订单存在且归属当前用户（role 非空时还需角色匹配） */
    private ConsultationOrder getOwnedOrder(Long orderId, Role requiredRole) {
        Long userId = SecurityUtils.currentUserId();
        if (userId == null) {
            throw new BizException(401, "未登录");
        }
        if (requiredRole != null && !SecurityUtils.hasRole(requiredRole.name())) {
            throw new BizException(403, "无权限操作该订单");
        }
        ConsultationOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BizException(404, "问诊订单不存在");
        }
        if (!userId.equals(order.getPatientId()) && !userId.equals(order.getDoctorId())) {
            throw new BizException(403, "无权操作该订单");
        }
        return order;
    }

    private void checkStatus(ConsultationOrder order, ConsultationStatus expected) {
        if (!expected.name().equals(order.getStatus())) {
            throw new BizException(400, "订单状态不正确，当前状态: " + order.getStatus());
        }
    }

    /** 组装订单列表 VO：对方信息 + 最新消息摘要 */
    private PageResult<OrderListVO> toOrderVOPage(Page<ConsultationOrder> p, Long userId) {
        List<OrderListVO> vos = p.getRecords().stream().map(order -> {
            OrderListVO vo = new OrderListVO();
            vo.setOrder(order);
            boolean asPatient = userId.equals(order.getPatientId());
            Long peerId = asPatient ? order.getDoctorId() : order.getPatientId();
            SysUser peer = userMapper.selectById(peerId);
            if (peer != null) {
                vo.setPeerName(peer.getNickname());
                vo.setPeerAvatar(peer.getAvatar());
            }
            vo.setPeerRole(asPatient ? "DOCTOR" : "PATIENT");
            ConsultationMessage last = messageMapper.selectOne(
                    new LambdaQueryWrapper<ConsultationMessage>()
                            .eq(ConsultationMessage::getOrderId, order.getId())
                            .orderByDesc(ConsultationMessage::getId)
                            .last("LIMIT 1"));
            if (last != null) {
                String c = last.getContent();
                vo.setLastMsg("IMAGE".equals(last.getMsgType()) ? "[图片]" : (c == null ? "" : c));
            }
            return vo;
        }).toList();
        return new PageResult<>(p.getTotal(), p.getCurrent(), p.getSize(), vos);
    }

    /** 生成唯一订单号 C+yyyyMMddHHmmss+4位随机 */
    private String genOrderNo() {
        for (int i = 0; i < 5; i++) {
            String no = "C" + LocalDateTime.now().format(ORDER_NO_FMT)
                    + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
            if (orderMapper.selectCount(new LambdaQueryWrapper<ConsultationOrder>()
                    .eq(ConsultationOrder::getOrderNo, no)) == 0) {
                return no;
            }
        }
        throw new BizException(500, "订单号生成失败，请重试");
    }

    /** 组装预诊快照 {term, weather, constitution} */
    private String buildPreConsult(Long patientId) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        try {
            SolarTermDetailVO term = solarTermService.current();
            snapshot.put("term", Map.of(
                    "id", term.getTerm().getId(),
                    "name", term.getTerm().getName(),
                    "season", term.getTerm().getSeason()));
        } catch (Exception e) {
            log.warn("预诊快照：节气获取失败", e);
        }
        try {
            WeatherVO weather = weatherService.getWeather("101010100");
            snapshot.put("weather", Map.of(
                    "city", weather.getCityName(),
                    "text", weather.getText(),
                    "temp", weather.getTemp(),
                    "humidity", weather.getHumidity()));
        } catch (Exception e) {
            log.warn("预诊快照：天气获取失败", e);
        }
        UserConstitution latest = constitutionMapper.selectOne(
                new LambdaQueryWrapper<UserConstitution>()
                        .eq(UserConstitution::getUserId, patientId)
                        .orderByDesc(UserConstitution::getTestDate)
                        .last("LIMIT 1"));
        if (latest != null) {
            snapshot.put("constitution", Map.of(
                    "type", latest.getConstitutionType(),
                    "summary", latest.getSummary()));
        }
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (Exception e) {
            return "{}";
        }
    }
}
