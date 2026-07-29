package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CommonRepayReconBuilder extends AbstractRepayReconBuilder {

    @Override
    public RepayPlanItemBo buildPlan(ClearingRepayReconBo clearingRepayReconBo, BuildItemBo buildItemBo) {

        RepayPlanItemBo origRepayPlan = buildItemBo.getOrigRepayPlan();
        StageOrder stageOrder = buildItemBo.stageOrder;
        StagePlan stagePlan = buildItemBo.getStagePlan();
        RepayPlanItemBo repayPlanItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, repayPlanItemBo);
        repayPlanItemBo.setLastReconDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        repayPlanItemBo.setOrderId(stageOrder.getId().longValue());
        repayPlanItemBo.setStageOrderNo(stageOrder.getStageOrderNo());
        repayPlanItemBo.setStageNo(Integer.parseInt(clearingRepayReconBo.getStage()));
        repayPlanItemBo.setHbStatus(Optional.ofNullable(repayPlanItemBo.getHbStatus()).orElse(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode()));
        repayPlanItemBo.setHbRepaidTime(Optional.ofNullable(repayPlanItemBo.getHbRepaidTime()).orElse(stagePlan.getHbRepaidTime()));
        repayPlanItemBo.setFundStatus(setFundStatus(clearingRepayReconBo, buildItemBo));
        repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(clearingRepayReconBo.getTransDate()).orElse(stagePlan.getFundRepaidTime()));
        repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(Optional.ofNullable(clearingRepayReconBo.getTransDate()).orElse(new Date()), DateStyle.YYYY_MM_DD));
        repayPlanItemBo.setStagePlanNo(origRepayPlan.getStagePlanNo());

        RepayPlanAmountItemBo repayPlanAmountItem = clearingRepayReconBo.getRepayPlanAmountItem();

        if (StringUtils.isEmpty(repayPlanItemBo.getActualLabel()) || ClearingRepayLabelEnum.BENEFIT.getCode().equals(repayPlanItemBo.getActualLabel())) {
            ClearingExtraComponentBo extraComponent = getExtraComponent(repayPlanItemBo);
            String actualLabel = Optional.ofNullable(clearingRepayReconBo.getActualLabel()).orElse(extraComponent.getPreActualLabel());
            repayPlanItemBo.setActualLabel(Optional.ofNullable(actualLabel).orElse(ClearingRepayLabelEnum.BENEFIT.getCode()));
        }

        // 实结
        buildActualAmount(repayPlanItemBo, repayPlanAmountItem);

        // 资方无还款计划实时查询接口，用实结项替换应还
        if (checkIfFillDue(clearingRepayReconBo, stageOrder)) {
            // 覆盖应还
            buildDueAmount(repayPlanItemBo);
        } else {

            // 应还 减免金额
            repayPlanItemBo.setDueReduAmount(Optional.ofNullable(repayPlanAmountItem.getReduAmount()).orElse(origRepayPlan.getDueReduAmount()));
            repayPlanItemBo.setDueTotalAmount(IntegerMathUtil.minus(IntegerMathUtil.add(origRepayPlan.getDuePrincipal(), origRepayPlan.getDueInterest(), origRepayPlan.getDueCharge(),
                    origRepayPlan.getDuePenalty(), origRepayPlan.getDueBreachEarlySettle(), origRepayPlan.getDueBreachOverdue(), origRepayPlan.getDueFee())
                    , repayPlanItemBo.getDueReduAmount()));
        }

        // 更新对应未还信息
        buildUnpaidAmount(repayPlanItemBo);

        repayPlanItemBo.setReconState(repayPlanItemBo.getActualRepaidTotalAmount().intValue() == repayPlanItemBo.getDueTotalAmount().intValue() ? ReconResultStatus.SUCCESS.name() : ReconResultStatus.FAIL.name());

        buildExtraComponent(repayPlanItemBo, origRepayPlan);
        return repayPlanItemBo;

    }

    protected void buildExtraComponent(RepayPlanItemBo repayPlanItemBo, RepayPlanItemBo origRepayPlan) {
        ClearingExtraComponentBo clearingExtraComponentBo = getExtraComponent(origRepayPlan);
        if (StringUtils.isNotBlank(clearingExtraComponentBo.getDeductChannel())) {
            return;
        }
        List<TransLog> transLogs = transLogService.listTransLogByStageRange(origRepayPlan.getStageOrderNo(), origRepayPlan.getFund(), origRepayPlan.getStageNo());
        if (CollectionUtils.isEmpty(transLogs)) {
            clearingExtraComponentBo.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
            repayPlanItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
            return;
        }
        Optional<TransLog> logOptional = transLogs.stream()
                .filter(transLog
                        -> StringUtils.isNotBlank(transLog.getDeductChannel()) && transLog.getDeductChannel().equals(origRepayPlan.getFund()))
                .findFirst();
        if (logOptional.isPresent()) {
            clearingExtraComponentBo.setDeductChannel(origRepayPlan.getFund());
        } else {
            clearingExtraComponentBo.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        }
        repayPlanItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
    }

    /**
     * 检测是否覆盖应还
     *
     * @param clearingRepayReconBo
     * @param stageOrder
     * @return
     */
    protected boolean checkIfFillDue(ClearingRepayReconBo clearingRepayReconBo, StageOrder stageOrder) {
        List<String> reconNotFillDueBanks = clearingConfigs.getReconNotFillDueBanks();
        if (reconNotFillDueBanks.contains(stageOrder.getFund())) {
            return false;
        }
        return clearingCheckHelper.ifHeavyAsset(stageOrder);
    }

    @Override
    public boolean supportBuild(BuildItemBo buildItemBo) {
        return false;
    }
}
