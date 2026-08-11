-- ============================================================
-- 节气韵养 · 三维养生推荐规则库
-- term_id: 节气(空=通用) | constitution: 体质(空=通用)
-- weather_condition: {"temp_min":..,"temp_max":..,"humidity":..,"wind_level":..,"aqi":..,"uv":..} null=不限
-- priority: 50=节气×体质 40=天气 35=体质 30=节气 10=通用
-- ============================================================

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":null,"temp_max":5,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','CLOTHING',40,'{"title":"严寒穿衣","items":["羽绒服/厚呢大衣 + 围巾帽子手套","洋葱式分层穿搭，内薄外厚便于调节","护住头颈、腰腹、脚踝三个散热口"],"tip":"外出戴帽护阳，避免头部受风。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":5,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','DIET',40,'{"title":"严寒食养","items":["当归生姜羊肉汤、红枣桂圆茶驱寒暖身","晨起一杯生姜红糖水温通阳气","忌生冷瓜果、冰饮"],"tip":"辛温之品可助阳气生发，但阴虚内热者适量。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":5,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ACUPOINT',40,'{"title":"严寒穴位","items":["艾灸关元、命门温阳散寒","按揉足三里健脾胃、补中气","睡前搓热涌泉穴引火归元"],"tip":"每日1次，每次每穴3-5分钟。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":5,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ROUTINE',40,'{"title":"严寒起居","items":["早睡晚起，待日光充足再起床","午后1-3点晒太阳补阳气","睡前热水泡脚20分钟"],"tip":"顺应冬藏，减少夜间活动。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":5,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"严寒运动","items":["室内八段锦、瑜伽、原地慢跑","避免清晨户外剧烈运动","运动前充分热身10分钟"],"tip":"微汗即止，出汗后及时擦干防风寒。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":5,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"严寒出行","items":["晨练改为午后阳光时段","注意路面湿滑防摔倒","长者减少外出，谨防心脑血管意外"],"tip":"低温易诱发呼吸道疾病，建议佩戴围巾护颈。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":6,"temp_max":14,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','CLOTHING',40,'{"title":"凉穿衣","items":["薄风衣/针织开衫 + 长袖打底","早晚加薄外套，护好颈肩","洋葱式叠穿，午后易减衣"],"tip":"凉意渐生，早晚勿急于减衣。"}',1),
(NULL,NULL,'{"temp_min":6,"temp_max":14,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','DIET',40,'{"title":"凉食养","items":["山药、小米、南瓜健脾暖胃","时令根茎蔬果温养中焦","忌生冷瓜果、冰饮"],"tip":"脾胃喜温，此温时饮食宜温和。"}',1),
(NULL,NULL,'{"temp_min":6,"temp_max":14,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ACUPOINT',40,'{"title":"凉穴位","items":["按揉足三里健脾胃","搓热大椎穴防寒邪侵"],"tip":"早晚各1次，每穴3分钟。"}',1),
(NULL,NULL,'{"temp_min":6,"temp_max":14,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ROUTINE',40,'{"title":"凉起居","items":["作息规律，保证充足睡眠","早晚添衣防凉，护好脚踝","睡前温水泡脚助暖"],"tip":"人体阳气渐收，宜早睡顺之。"}',1),
(NULL,NULL,'{"temp_min":6,"temp_max":14,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"凉运动","items":["户外快走、慢跑、登山皆宜","运动前热身5-10分钟","汗出后及时添衣防凉"],"tip":"微汗即止，勿大汗当风。"}',1),
(NULL,NULL,'{"temp_min":6,"temp_max":14,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"凉出行","items":["适宜郊游、登山赏景","早晚温差大，随身带外套","防秋凉感冒，护好后颈"],"tip":"凉天出行，护好大椎穴。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":15,"temp_max":25,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','CLOTHING',40,'{"title":"温和穿衣","items":["长袖T恤/薄衬衫 + 薄外套","昼夜温差大，随身备一件外衣","透气棉麻质地更宜"],"tip":"春捂秋冻，缓慢减衣。"}',1),
(NULL,NULL,'{"temp_min":15,"temp_max":25,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','DIET',40,'{"title":"温和食养","items":["山药粥、莲子百合汤平补脾胃","时令蔬果，五行均衡","忌暴饮暴食"],"tip":"此时是调理脾胃的好时节。"}',1),
(NULL,NULL,'{"temp_min":15,"temp_max":25,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ACUPOINT',40,'{"title":"温和穴位","items":["每日按揉足三里健脾胃","迎香穴防感冒通鼻窍"],"tip":"早晚各1次，每次2分钟。"}',1),
(NULL,NULL,'{"temp_min":15,"temp_max":25,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ROUTINE',40,'{"title":"温和起居","items":["作息规律，早睡早起","适当开窗通风","保持情志舒畅"],"tip":"顺应节气，不过度贪凉也不捂汗。"}',1),
(NULL,NULL,'{"temp_min":15,"temp_max":25,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"温和运动","items":["户外散步、慢跑、骑行","放风筝、踏青舒展身心"],"tip":"每周3-5次，每次30-45分钟。"}',1),
(NULL,NULL,'{"temp_min":15,"temp_max":25,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"温和出行","items":["适宜户外踏青郊游","午后紫外线较强仍需防晒"],"tip":"注意防花粉过敏。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":26,"temp_max":31,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','CLOTHING',40,'{"title":"舒适穿衣","items":["短袖T恤/衬衫 + 轻薄长裤","浅色透气棉麻面料更清爽","空调房备薄外搭防着凉"],"tip":"出汗后勿贪凉直吹，护好颈肩。"}',1),
(NULL,NULL,'{"temp_min":26,"temp_max":31,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','DIET',40,'{"title":"舒适食养","items":["时令蔬果、绿豆汤、酸梅汤清润","冬瓜、丝瓜、番茄清热生津","忌油腻辛辣、冷饮过量"],"tip":"此温宜调理脾胃，饮食清淡为佳。"}',1),
(NULL,NULL,'{"temp_min":26,"temp_max":31,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ACUPOINT',40,'{"title":"舒适穴位","items":["按揉足三里健脾胃","按揉合谷、曲池清热防暑"],"tip":"每日早晚各1次，每穴2分钟。"}',1),
(NULL,NULL,'{"temp_min":26,"temp_max":31,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ROUTINE',40,'{"title":"舒适起居","items":["作息规律，早睡早起","保持室内通风，空调26℃为宜","午后小憩15-30分钟"],"tip":"顺应长夏，勿过贪凉。"}',1),
(NULL,NULL,'{"temp_min":26,"temp_max":31,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"舒适运动","items":["晨间或傍晚慢跑、快走、骑行","游泳、太极等中低强度皆宜","微微出汗即可，量力而行"],"tip":"气温适宜，是全年锻炼的好时节。"}',1),
(NULL,NULL,'{"temp_min":26,"temp_max":31,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"舒适出行","items":["适宜郊游、户外活动","午后紫外线仍强，备防晒用品","随身补水，谨防暑热"],"tip":"早晚微凉，户外活动注意添减衣物。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":32,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','CLOTHING',40,'{"title":"酷热穿衣","items":["浅色透气棉麻衣物","宽檐帽、太阳镜防晒","贴身衣物勤换防汗湿"],"tip":"防晒衣选择UPF50+。"}',1),
(NULL,NULL,'{"temp_min":32,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','DIET',40,'{"title":"酷热食养","items":["荷叶绿豆汤、酸梅汤清暑生津","冬瓜、苦瓜、西瓜适量","忌辛辣油腻、冷饮过量"],"tip":"冷饮伤脾胃，常温为宜。"}',1),
(NULL,NULL,'{"temp_min":32,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ACUPOINT',40,'{"title":"酷热穴位","items":["按揉曲池、内关清心泻火","掐按人中防中暑先兆"],"tip":"头晕恶心时立即阴凉处休息。"}',1),
(NULL,NULL,'{"temp_min":32,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','ROUTINE',40,'{"title":"酷热起居","items":["午间11-15时避暑休息","午后小憩15-30分钟","及时补充水分淡盐水"],"tip":"出汗多注意电解质补充。"}',1),
(NULL,NULL,'{"temp_min":32,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"酷热运动","items":["清晨5-7点或傍晚运动","游泳、慢走等中低强度","避免烈日下剧烈运动"],"tip":"运动量减半，以微微出汗为度。"}',1),
(NULL,NULL,'{"temp_min":32,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"酷热出行","items":["避开正午暴晒时段出行","备遮阳伞、藿香正气等防暑","老人儿童防中暑监护"],"tip":"车内勿留儿童宠物。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":85,"wind_level":null,"aqi":null,"uv":null}','DIET',40,'{"title":"潮湿食养","items":["薏米赤小豆粥健脾祛湿","冬瓜汤、茯苓饼利水","少食肥甘厚腻助湿"],"tip":"湿气重者坚持食疗2-4周见效。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":85,"wind_level":null,"aqi":null,"uv":null}','ACUPOINT',40,'{"title":"潮湿穴位","items":["按揉阴陵泉健脾利湿","按揉足三里补中气"],"tip":"湿重可配合艾灸祛湿。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":85,"wind_level":null,"aqi":null,"uv":null}','ROUTINE',40,'{"title":"潮湿起居","items":["室内除湿通风","衣物彻底晾干防霉菌","被褥定期晾晒"],"tip":"回南天/梅雨期尤其注意。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":85,"wind_level":null,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"潮湿运动","items":["八段锦、太极等微微汗出","避免大汗后吹风"],"tip":"汗出湿衣及时更换。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":85,"wind_level":null,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"潮湿出行","items":["携带雨具防阵雨","路面湿滑注意防滑"],"tip":"雨雾天能见度低，出行注意安全。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":5,"aqi":null,"uv":null}','CLOTHING',40,'{"title":"大风穿衣","items":["防风外套/冲锋衣","护颈围巾防风邪","帽子固定防吹落"],"tip":"风为百病之长，护好风池风府穴。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":5,"aqi":null,"uv":null}','TRAVEL',40,'{"title":"大风出行","items":["减少户外长时间停留","远离临时搭建物广告牌","骑行注意安全"],"tip":"大风天易诱发偏头痛，注意护头。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":5,"aqi":null,"uv":null}','EXERCISE',40,'{"title":"大风运动","items":["改室内运动","如需户外选择背风处"],"tip":"风大运动易受凉，改期为宜。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":null,"aqi":150,"uv":null}','TRAVEL',40,'{"title":"雾霾出行","items":["外出佩戴N95/KN95口罩","减少户外活动时间","驾车开启内循环"],"tip":"霾天呼吸道敏感人群减少外出。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":null,"aqi":150,"uv":null}','EXERCISE',40,'{"title":"雾霾运动","items":["改为室内瑜伽、拉伸","空气净化器改善室内环境"],"tip":"霾天剧烈运动吸入颗粒物更多。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":null,"aqi":150,"uv":null}','ROUTINE',40,'{"title":"雾霾起居","items":["关窗防霾，开启空气净化器","多饮水、饮食清淡润肺","雪梨银耳羹养肺"],"tip":"回家及时清洗口鼻面部。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":7}','CLOTHING',40,'{"title":"强晒穿衣","items":["防晒衣/长袖轻薄衣物","宽檐帽遮阳","SPF30+防晒霜提前涂抹"],"tip":"10-16时紫外线最强，减少暴晒。"}',1),
(NULL,NULL,'{"temp_min":null,"temp_max":null,"humidity":null,"wind_level":null,"aqi":null,"uv":7}','TRAVEL',40,'{"title":"强晒出行","items":["避开正午长时间户外","户外活动及时补涂防晒","晒后芦荟胶/凉水舒缓"],"tip":"紫外线过敏者更需防护。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(1,NULL,NULL,'CLOTHING',30,'{"title":"立春春捂","items":["春捂重点捂背、腹、足","乍暖还寒勿急减衣","早晚温差大备薄外套"],"tip":"春捂到惊蛰，护住阳气生发。"}',1),
(1,NULL,NULL,'DIET',30,'{"title":"立春食养","items":["吃芽菜春饼助生发","韭菜、豆芽、香椿等辛甘之品","少酸多甘养脾气"],"tip":"春季肝木当令，宜疏肝理气。"}',1),
(1,NULL,NULL,'ACUPOINT',30,'{"title":"立春穴位","items":["按揉太冲穴疏肝理气","按揉足三里健脾胃"],"tip":"每日2次，每穴3分钟。"}',1),
(7,NULL,NULL,'DIET',30,'{"title":"立夏食养","items":["莲子百合绿豆粥养心","多吃红色食物养心血","少食油腻辛辣"],"tip":"夏养心，宜清补。"}',1),
(7,NULL,NULL,'ROUTINE',30,'{"title":"立夏起居","items":["午睡养心（15-30分钟）","心情平静，忌急躁暴怒"],"tip":"夏气通心，静则养心。"}',1),
(13,NULL,NULL,'DIET',30,'{"title":"立秋食养","items":["银耳莲子羹润肺防燥","梨、百合、蜂蜜滋阴润燥","贴秋膘宜适度，先清后补"],"tip":"秋季燥金当令，养肺为先。"}',1),
(13,NULL,NULL,'ACUPOINT',30,'{"title":"立秋穴位","items":["按揉太渊、尺泽补肺气","按揉迎香穴防鼻炎"],"tip":"秋燥伤肺，坚持按揉。"}',1),
(19,NULL,NULL,'DIET',30,'{"title":"立冬食养","items":["羊肉萝卜汤温补肾阳","黑色食物（黑豆黑芝麻）入肾","进补宜温润，忌峻补"],"tip":"冬主收藏，补肾固本。"}',1),
(19,NULL,NULL,'ROUTINE',30,'{"title":"立冬起居","items":["早睡晚起，养精蓄锐","保证充足睡眠以藏阳","晨练待日出后进行"],"tip":"顺应冬藏之道。"}',1),
(22,NULL,NULL,'DIET',30,'{"title":"冬至进补","items":["当归生姜羊肉汤温中补血","饺子汤圆应节而食","坚果适量益肾"],"tip":"冬至一阳生，进补正当时。"}',1),
(22,NULL,NULL,'ROUTINE',30,'{"title":"冬至起居","items":["早睡晚起防寒保暖","睡前温水泡脚促进循环","数九寒天宜静养"],"tip":"冬至前后是调理身体好时机。"}',1),
(12,NULL,NULL,'DIET',30,'{"title":"大暑清暑","items":["乌梅酸梅汤生津止渴","荷叶冬瓜汤清热祛湿","绿豆汤适量防暑"],"tip":"大暑湿热交蒸，清暑利湿并重。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(NULL,'PINGHE',NULL,'DIET',35,'{"title":"平和质食养","items":["饮食有节，荤素均衡","五味调和，不偏食","时令食材当季而食"],"tip":"平和质重在维持，无需过度进补。"}',1),
(NULL,'PINGHE',NULL,'ROUTINE',35,'{"title":"平和质起居","items":["作息规律，劳逸结合","保持乐观平和心态","适度运动增强体质"],"tip":"保持良好习惯即是最佳养生。"}',1),
(NULL,'QIXU',NULL,'DIET',35,'{"title":"气虚质食养","items":["黄芪党参炖鸡汤补中益气","山药、大枣、小米健脾","少食萝卜等耗气之品"],"tip":"少食多餐，细嚼慢咽。"}',1),
(NULL,'QIXU',NULL,'ACUPOINT',35,'{"title":"气虚质穴位","items":["按揉足三里补气要穴","按揉气海穴益气"],"tip":"每日按揉2次，每穴3分钟。"}',1),
(NULL,'QIXU',NULL,'EXERCISE',35,'{"title":"气虚质运动","items":["散步、八段锦等温和运动","避免剧烈、大汗运动","循序渐进，以不疲乏为度"],"tip":"气虚者运动过度更耗气。"}',1),
(NULL,'YANGXU',NULL,'DIET',35,'{"title":"阳虚质食养","items":["羊肉、韭菜、生姜温阳","桂圆、核桃补肾温阳","忌生冷瓜果冰饮"],"tip":"晨起一杯生姜红糖水温阳。"}',1),
(NULL,'YANGXU',NULL,'ACUPOINT',35,'{"title":"阳虚质穴位","items":["艾灸关元、命门壮阳","艾灸神阙暖脾胃"],"tip":"艾灸每周3次，注意防烫伤。"}',1),
(NULL,'YANGXU',NULL,'ROUTINE',35,'{"title":"阳虚质起居","items":["早睡养阳，避免熬夜","午后晒太阳温补阳气","泡脚时按揉涌泉穴"],"tip":"阳虚者更应避寒就温。"}',1),
(NULL,'YINXU',NULL,'DIET',35,'{"title":"阴虚质食养","items":["银耳百合莲子羹滋阴润燥","枸杞、桑葚养肝血","忌辛辣煎炸上火之品"],"tip":"阴虚者多吃汤羹，少食干炒。"}',1),
(NULL,'YINXU',NULL,'ACUPOINT',35,'{"title":"阴虚质穴位","items":["按揉三阴交滋阴","按揉太溪补肾阴"],"tip":"阴虚体质宜轻按轻揉。"}',1),
(NULL,'YINXU',NULL,'ROUTINE',35,'{"title":"阴虚质起居","items":["保证充足睡眠养阴","避免熬夜耗伤阴液","控制情绪防阴虚火旺"],"tip":"睡眠是最好滋阴药。"}',1),
(NULL,'TANSHI',NULL,'DIET',35,'{"title":"痰湿质食养","items":["薏米赤小豆陈皮粥健脾祛湿","冬瓜、白萝卜利水化痰","忌肥甘厚味、甜腻、酒"],"tip":"痰湿质贵在坚持清淡饮食。"}',1),
(NULL,'TANSHI',NULL,'ACUPOINT',35,'{"title":"痰湿质穴位","items":["按揉丰隆穴化痰要穴","按揉阴陵泉健脾祛湿"],"tip":"每日按揉2次，每穴3分钟。"}',1),
(NULL,'TANSHI',NULL,'EXERCISE',35,'{"title":"痰湿质运动","items":["坚持有氧运动，微微汗出","快走、慢跑、游泳皆宜","避免久坐伤脾"],"tip":"运动出汗有助于祛湿化痰。"}',1),
(NULL,'SHIRE',NULL,'DIET',35,'{"title":"湿热质食养","items":["绿豆、冬瓜、苦瓜清热利湿","薏米粥祛湿","忌辛辣烧烤、饮酒、油腻"],"tip":"湿热体质宜清淡、多蔬果。"}',1),
(NULL,'SHIRE',NULL,'ACUPOINT',35,'{"title":"湿热质穴位","items":["按揉曲池清热","按揉阴陵泉利湿"],"tip":"配合清淡饮食效果更佳。"}',1),
(NULL,'SHIRE',NULL,'ROUTINE',35,'{"title":"湿热质起居","items":["避免熬夜、戒烟限酒","居住环境保持干燥通风","情绪平稳防肝郁化热"],"tip":"湿热者忌熬夜伤阴助火。"}',1),
(NULL,'XUEYU',NULL,'DIET',35,'{"title":"血瘀质食养","items":["山楂、黑木耳、玫瑰花活血","适量洋葱、大蒜","少食寒凉凝滞之品"],"tip":"血瘀者宜温通，忌冰镇。"}',1),
(NULL,'XUEYU',NULL,'ACUPOINT',35,'{"title":"血瘀质穴位","items":["按揉血海穴活血化瘀","按揉合谷、太冲行气活血"],"tip":"每日按揉，力度适中。"}',1),
(NULL,'XUEYU',NULL,'EXERCISE',35,'{"title":"血瘀质运动","items":["坚持规律运动促血液循环","太极拳、瑜伽、舞蹈皆宜","避免久坐不动"],"tip":"动则血行，血瘀者宜常动。"}',1),
(NULL,'QIYU',NULL,'DIET',35,'{"title":"气郁质食养","items":["玫瑰花茶、陈皮理气解郁","佛手、柑橘疏肝","常食绿叶蔬菜"],"tip":"气郁者宜多与人交流、多笑。"}',1),
(NULL,'QIYU',NULL,'ACUPOINT',35,'{"title":"气郁质穴位","items":["按揉太冲穴疏肝解郁","按揉膻中穴宽胸理气"],"tip":"生气郁闷时重点按揉太冲。"}',1),
(NULL,'QIYU',NULL,'ROUTINE',35,'{"title":"气郁质起居","items":["多参加户外活动、登高","听舒缓音乐调畅情志","避免独处生闷气"],"tip":"气郁贵在疏解，运动是最好的解郁。"}',1),
(NULL,'TEBING',NULL,'DIET',35,'{"title":"特禀质食养","items":["黄芪白术防风固表防过敏","饮食清淡，避免已知过敏原","常食新鲜蔬果补充维C"],"tip":"特禀质以避让过敏原为第一要务。"}',1),
(NULL,'TEBING',NULL,'ACUPOINT',35,'{"title":"特禀质穴位","items":["按揉迎香穴缓解鼻过敏","按揉肺俞固护卫气"],"tip":"过敏季节提前1-2周按揉。"}',1),
(NULL,'TEBING',NULL,'ROUTINE',35,'{"title":"特禀质起居","items":["保持居室清洁防尘螨","花粉季关窗、外出戴口罩","衣物被褥勤洗晒"],"tip":"记录过敏日记，找出诱因。"}',1);

INSERT INTO tcm_recommend_rule (term_id, constitution, weather_condition, advice_type, priority, content, enabled) VALUES
(1,'YANGXU',NULL,'CLOTHING',50,'{"title":"立春·阳虚春捂","items":["重点捂腰腹、后背、脚踝","搭配围巾保护大椎穴","晚春前不要过早换春装"],"tip":"阳虚者春捂时间比常人更长。"}',1),
(1,'YANGXU',NULL,'DIET',50,'{"title":"立春·阳虚温阳","items":["生姜红枣茶晨起一杯","韭菜、洋葱助阳生发","少食寒凉伤阳之品"],"tip":"借春阳生发之际温补阳气。"}',1),
(12,'SHIRE',NULL,'DIET',50,'{"title":"大暑·湿热清暑","items":["酸梅汤+荷叶冬瓜汤双管齐下","绿豆、苦瓜清热利湿","忌辛辣油腻火上浇油"],"tip":"湿热质暑天最易困重，重在清利。"}',1),
(13,'YINXU',NULL,'DIET',50,'{"title":"立秋·阴虚润燥","items":["银耳百合莲子羹滋阴","秋梨、蜂蜜润肺","忌辛辣煎炸加重燥气"],"tip":"阴虚遇秋燥，润字当先。"}',1),
(15,'QIYU',NULL,'ROUTINE',50,'{"title":"白露·气郁防秋悲","items":["登高望远舒展胸怀","多晒太阳振奋情绪","玫瑰花茶疏肝解郁"],"tip":"秋主肃杀，气郁者易悲，重在调畅。"}',1),
(22,'YANGXU',NULL,'DIET',50,'{"title":"冬至·阳虚进补","items":["当归生姜羊肉汤温中补血","桂圆核桃补肾温阳","艾灸关元温养一冬"],"tip":"冬至一阳生，阳虚者此时进补事半功倍。"}',1),
(3,'TEBING',NULL,'TRAVEL',50,'{"title":"惊蛰·特禀防敏","items":["花粉季外出戴口罩","尽量避开清晨花粉高峰","外出后清洗面部鼻腔"],"tip":"惊蛰后昆虫花粉渐多，特禀质注意防护。"}',1),
(10,'SHIRE',NULL,'ROUTINE',50,'{"title":"夏至·湿热养心","items":["午睡养心，忌熬夜","情绪平稳防心火亢盛","莲子心茶清心安神"],"tip":"夏至阳极，湿热质更易心烦。"}',1);
