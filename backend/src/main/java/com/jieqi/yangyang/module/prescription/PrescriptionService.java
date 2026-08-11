package com.jieqi.yangyang.module.prescription;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jieqi.yangyang.common.BizException;
import com.jieqi.yangyang.common.PageResult;
import com.jieqi.yangyang.common.enums.ConsultationStatus;
import com.jieqi.yangyang.common.enums.Role;
import com.jieqi.yangyang.module.consultation.entity.ConsultationOrder;
import com.jieqi.yangyang.module.consultation.mapper.ConsultationOrderMapper;
import com.jieqi.yangyang.module.knowledge.KnowledgeService;
import com.jieqi.yangyang.module.knowledge.entity.TcmDietRecipe;
import com.jieqi.yangyang.module.knowledge.entity.TcmHerb;
import com.jieqi.yangyang.module.knowledge.mapper.TcmDietRecipeMapper;
import com.jieqi.yangyang.module.knowledge.mapper.TcmHerbMapper;
import com.jieqi.yangyang.module.knowledge.vo.ConflictWarningVO;
import com.jieqi.yangyang.module.prescription.dto.CreatePrescriptionRequest;
import com.jieqi.yangyang.module.prescription.entity.Prescription;
import com.jieqi.yangyang.module.prescription.entity.PrescriptionItem;
import com.jieqi.yangyang.module.prescription.entity.RelPrescriptionRecipe;
import com.jieqi.yangyang.module.prescription.mapper.PrescriptionItemMapper;
import com.jieqi.yangyang.module.prescription.mapper.PrescriptionMapper;
import com.jieqi.yangyang.module.prescription.mapper.RelPrescriptionRecipeMapper;
import com.jieqi.yangyang.module.prescription.vo.PrescriptionDetailVO;
import com.jieqi.yangyang.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** 电子处方 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionMapper prescriptionMapper;
    private final PrescriptionItemMapper itemMapper;
    private final RelPrescriptionRecipeMapper relRecipeMapper;
    private final ConsultationOrderMapper orderMapper;
    private final TcmHerbMapper herbMapper;
    private final TcmDietRecipeMapper recipeMapper;
    private final KnowledgeService knowledgeService;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter ORDER_NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /** 医生开方 */
    @Transactional
    public Prescription create(CreatePrescriptionRequest req) {
        Long doctorId = SecurityUtils.currentUserId();
        if (doctorId == null || !SecurityUtils.hasRole(Role.DOCTOR.name())) {
            throw new BizException(403, "仅认证医生可开方");
        }
        ConsultationOrder order = orderMapper.selectById(req.getOrderId());
        if (order == null) {
            throw new BizException(404, "问诊订单不存在");
        }
        if (!doctorId.equals(order.getDoctorId())) {
            throw new BizException(403, "该订单不属于您");
        }
        if (!ConsultationStatus.IN_PROGRESS.name().equals(order.getStatus())
                && !ConsultationStatus.ACCEPTED.name().equals(order.getStatus())) {
            throw new BizException(400, "订单状态不允许开方，当前状态: " + order.getStatus());
        }

        // ① 收集药材 → 校验禁忌
        List<Long> herbIds = req.getItems().stream().map(CreatePrescriptionRequest.Item::getHerbId).toList();
        List<ConflictWarningVO> conflicts = knowledgeService.checkConflict(herbIds);

        // ③ 存在未确认冲突 → 返回 400 + 明细（前端确认后再带 confirmConflictIds 提交）
        if (!conflicts.isEmpty()) {
            List<Long> confirmed = req.getConfirmConflictIds() == null ? List.of() : req.getConfirmConflictIds();
            List<Integer> unconfirmed = new ArrayList<>();
            for (int i = 0; i < conflicts.size(); i++) {
                if (!confirmed.contains((long) i)) {
                    unconfirmed.add(i);
                }
            }
            if (!unconfirmed.isEmpty()) {
                throw new ConflictCheckException(conflicts);
            }
        }

        // ⑤ 保存处方 + items
        Prescription p = new Prescription();
        p.setOrderNo(genOrderNo());
        p.setOrderId(order.getId());
        p.setDoctorId(doctorId);
        p.setPatientId(order.getPatientId());
        p.setType(req.getType());
        p.setTitle(req.getTitle());
        p.setDiagnosis(req.getDiagnosis());
        p.setGuidance(req.getGuidance());
        p.setDecoctionMethod(req.getDecoctionMethod());
        p.setStatus("ISSUED");
        p.setConflictWarnings(writeJson(conflicts));
        prescriptionMapper.insert(p);

        for (CreatePrescriptionRequest.Item item : req.getItems()) {
            TcmHerb herb = herbMapper.selectById(item.getHerbId());
            if (herb == null) {
                throw new BizException(400, "药材不存在: " + item.getHerbId());
            }
            PrescriptionItem pi = new PrescriptionItem();
            pi.setPrescriptionId(p.getId());
            pi.setHerbId(herb.getId());
            pi.setHerbName(herb.getName());
            pi.setDosage(item.getDosage());
            pi.setUnit(item.getUnit() == null ? "g" : item.getUnit());
            pi.setNote(item.getNote());
            itemMapper.insert(pi);
        }

        // ⑥ 引用药膳 + 递增引用计数
        if (req.getRecipeIds() != null) {
            for (Long recipeId : req.getRecipeIds()) {
                if (recipeMapper.selectById(recipeId) == null) {
                    throw new BizException(400, "药膳不存在: " + recipeId);
                }
                RelPrescriptionRecipe rel = new RelPrescriptionRecipe();
                rel.setPrescriptionId(p.getId());
                rel.setRecipeId(recipeId);
                relRecipeMapper.insert(rel);
                recipeMapper.update(null, new LambdaUpdateWrapper<TcmDietRecipe>()
                        .eq(TcmDietRecipe::getId, recipeId)
                        .setSql("ref_count = ref_count + 1"));
            }
        }

        // ⑦ 订单置 COMPLETED
        order.setStatus(ConsultationStatus.COMPLETED.name());
        order.setEndTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return p;
    }

    /** 处方详情（含 items + 引用药膳 + 已确认禁忌） */
    public PrescriptionDetailVO detail(Long id) {
        Prescription p = requireAccessible(id);
        PrescriptionDetailVO vo = new PrescriptionDetailVO();
        vo.setPrescription(p);
        vo.setItems(itemMapper.selectList(new LambdaQueryWrapper<PrescriptionItem>()
                .eq(PrescriptionItem::getPrescriptionId, id)
                .orderByAsc(PrescriptionItem::getId)));
        List<Long> recipeIds = relRecipeMapper.selectList(new LambdaQueryWrapper<RelPrescriptionRecipe>()
                        .eq(RelPrescriptionRecipe::getPrescriptionId, id))
                .stream().map(RelPrescriptionRecipe::getRecipeId).toList();
        vo.setRecipes(recipeIds.isEmpty() ? List.of() : recipeMapper.selectBatchIds(recipeIds));
        vo.setConflictWarnings(readWarnings(p.getConflictWarnings()));
        return vo;
    }

    /** 我的处方（患者） */
    public PageResult<Prescription> mine(Long page, Long size) {
        Long userId = SecurityUtils.currentUserId();
        return PageResult.of(prescriptionMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<Prescription>()
                        .eq(Prescription::getPatientId, userId)
                        .orderByDesc(Prescription::getId)));
    }

    /** 某订单的处方（医生/患者可查） */
    public PrescriptionDetailVO byOrder(Long orderId) {
        Prescription p = prescriptionMapper.selectOne(new LambdaQueryWrapper<Prescription>()
                .eq(Prescription::getOrderId, orderId)
                .orderByDesc(Prescription::getId)
                .last("LIMIT 1"));
        if (p == null) {
            throw new BizException(404, "该订单暂无处方");
        }
        // 归属校验：当前用户必须是该订单的患者或医生
        Long userId = SecurityUtils.currentUserId();
        if (userId == null) {
            throw new BizException(401, "未登录");
        }
        ConsultationOrder order = orderMapper.selectById(p.getOrderId());
        if (order == null || (!userId.equals(order.getPatientId()) && !userId.equals(order.getDoctorId()))) {
            throw new BizException(403, "无权查看该处方");
        }
        PrescriptionDetailVO vo = new PrescriptionDetailVO();
        vo.setPrescription(p);
        vo.setItems(itemMapper.selectList(new LambdaQueryWrapper<PrescriptionItem>()
                .eq(PrescriptionItem::getPrescriptionId, p.getId())
                .orderByAsc(PrescriptionItem::getId)));
        List<Long> recipeIds = relRecipeMapper.selectList(new LambdaQueryWrapper<RelPrescriptionRecipe>()
                        .eq(RelPrescriptionRecipe::getPrescriptionId, p.getId()))
                .stream().map(RelPrescriptionRecipe::getRecipeId).toList();
        vo.setRecipes(recipeIds.isEmpty() ? List.of() : recipeMapper.selectBatchIds(recipeIds));
        vo.setConflictWarnings(readWarnings(p.getConflictWarnings()));
        return vo;
    }

    // ---------- 私有 ----------

    /** 详情归属校验：患者或开具医生可看 */
    private Prescription requireAccessible(Long id) {
        Long userId = SecurityUtils.currentUserId();
        if (userId == null) {
            throw new BizException(401, "未登录");
        }
        Prescription p = prescriptionMapper.selectById(id);
        if (p == null) {
            throw new BizException(404, "处方不存在");
        }
        if (!userId.equals(p.getPatientId()) && !userId.equals(p.getDoctorId())) {
            throw new BizException(403, "无权查看该处方");
        }
        return p;
    }

    private String writeJson(List<ConflictWarningVO> conflicts) {
        try {
            return objectMapper.writeValueAsString(conflicts);
        } catch (Exception e) {
            return "[]";
        }
    }

    private List<ConflictWarningVO> readWarnings(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<List<ConflictWarningVO>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    /** 生成唯一处方单号 P+yyyyMMddHHmmss+4位随机 */
    private String genOrderNo() {
        for (int i = 0; i < 5; i++) {
            String no = "P" + LocalDateTime.now().format(ORDER_NO_FMT)
                    + String.format("%04d", ThreadLocalRandom.current().nextInt(10000));
            if (prescriptionMapper.selectCount(new LambdaQueryWrapper<Prescription>()
                    .eq(Prescription::getOrderNo, no)) == 0) {
                return no;
            }
        }
        throw new BizException(500, "处方单号生成失败，请重试");
    }
}
