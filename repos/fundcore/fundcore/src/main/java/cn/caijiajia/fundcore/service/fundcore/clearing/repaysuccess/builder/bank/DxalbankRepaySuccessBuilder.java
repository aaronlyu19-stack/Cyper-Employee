package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 大兴安岭还款成功后，更新实分润标
 * Created by huangshimin on 2022-03-24.
 */
@Slf4j
@Service
public class DxalbankRepaySuccessBuilder extends CommonRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return BankEnum.DXALBANK.name().equals(stageOrder.getFund());
    }

    @Override
    protected RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        RepayPlanItemBo repayPlanItemBo = super.buildItem(assetPlan, buildItemBo);
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        Map<String, Integer> resultMap = repayTransBo.getResultMap();

        boolean notLending = ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() != repayPlanItemBo.getFundStatus();
        boolean notActualLabel = StringUtils.isEmpty(repayPlanItemBo.getActualLabel()) || !Objects.equals(repayPlanItemBo.getActualLabel(), ClearingRepayLabelEnum.COMPENSATORY.getCode());
        if (notLending && notActualLabel) {
            repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(repayPlanItemBo.getFundRepaidTime()).orElse(new Date()));
            repayPlanItemBo.setActualLabel(ClearingRepayLabelEnum.BENEFIT.getCode());
            repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
            // 这里去处理actual金额成分
            repayPlanItemBo.setActualRepaidPrincipal(assetPlan.getPrincipal());
            Integer actualInterest = 0;
            if (resultMap.containsKey(String.valueOf(assetPlan.getStageNo()))) {
                actualInterest = resultMap.get(String.valueOf(assetPlan.getStageNo()));
            }
            repayPlanItemBo.setActualRepaidInterest(actualInterest);
            repayPlanItemBo.setActualRepaidTotalAmount(assetPlan.getPrincipal() + actualInterest);
            repayPlanItemBo.setUnpaidPrincipal(0);
            repayPlanItemBo.setUnpaidInterest(0);
            repayPlanItemBo.setUnpaidTotalAmount(0);
            repayPlanItemBo.setUnpaidPenalty(0);
            repayPlanItemBo.setUnpaidFee(0);

            repayPlanItemBo.setDuePrincipal(assetPlan.getPrincipal());
            repayPlanItemBo.setDueInterest(actualInterest);
            repayPlanItemBo.setDueTotalAmount(assetPlan.getPrincipal() + actualInterest);
            repayPlanItemBo.setDuePenalty(0);
            repayPlanItemBo.setDueFee(0);

        }
        return repayPlanItemBo;
    }

    @Override
    public boolean supportInterfaceSettlement(StageOrder stageOrder) {
        return BankEnum.DXALBANK.name().equals(stageOrder.getFund());
    }
}
