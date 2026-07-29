package cn.caijiajia.fundcore.service.standard.notify.batch.service;

import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.bo.repay.BenefitDuePlanChangeBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.standard.notify.batch.AbstractBenefitUpdateItemsClass;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;


@Service
@Slf4j
public class BenefitUpdateDueItemsService extends AbstractBenefitUpdateItemsClass {
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;

    public void changeDueItems(BenefitDuePlanChangeBo bo, StageOrder stageOrder) {

        // 原始还款计划
        RepayPlanItemBo origRepayPlan = checkAndSyncPlan(stageOrder, bo.getStageNo());
        RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(origRepayPlan, changeItemBo);

        //组装repayplan参数
        buildRepayPlan(changeItemBo, bo);
        // 检测未变更的还款计划剔除
        if (!checkUnChangeRepayPlan(changeItemBo, origRepayPlan)) {
            log.info("未发生变更:changeItemBo={},origRepayPlan={}", JSON.toJSONString(changeItemBo), JSON.toJSONString(origRepayPlan));
            return;
        }

        //更新stageplan
        updateStagePlan(changeItemBo, stageOrder.getStageOrderNo());
        //更新repayeplan
        updateRepayPlan(changeItemBo, origRepayPlan);
    }

    private void updateStagePlan(RepayPlanItemBo changeItemBo, String stageOrderNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, changeItemBo.getStageNo());
        stagePlan.setPrincipal(changeItemBo.getDuePrincipal());
        stagePlan.setInterest(changeItemBo.getDueInterest());
        stagePlan.setDamageFee(changeItemBo.getDuePenalty());
        stagePlan.setTotalAmount(IntegerMathUtil.add(stagePlan.getPrincipal(), stagePlan.getInterest(), stagePlan.getDamageFee()));
        stagePlanService.updateByPrimaryKey(stagePlan);
    }

    private void buildRepayPlan(RepayPlanItemBo changeItemBo, BenefitDuePlanChangeBo bo) {

        if (bo.getFundRepaidTime() != null && changeItemBo.getFundRepaidTime() == null) {
            changeItemBo.setFundRepaidTime(bo.getFundRepaidTime());
            changeItemBo.setLastActualRepaidDate(DateUtils.dateToString(changeItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
        }

        RepayPlanAmountItemBo dueAmountItemBo = bo.getDueAmountItem();


        // 应还
        buildDueAmount(changeItemBo, dueAmountItemBo);
        // 未还信息
        buildUnpaidAmount(changeItemBo);

        changeItemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(changeItemBo.getExtraComponent());
        if (StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
            clearingExtraComponentBo.setDeductChannel(changeItemBo.getFund());
            changeItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
        }
    }

    private void buildDueAmount(RepayPlanItemBo changeItemBo, RepayPlanAmountItemBo dueAmountItemBo) {
        changeItemBo.setDuePrincipal(checkOrDefault(dueAmountItemBo.getPrincipal()));
        changeItemBo.setDueInterest(checkOrDefault(dueAmountItemBo.getInterest()));
        changeItemBo.setDuePenalty(checkOrDefault(dueAmountItemBo.getPenalty()));
        changeItemBo.setDueBreachOverdue(checkOrDefault(dueAmountItemBo.getBreachOverdue()));
        changeItemBo.setDueBreachEarlySettle(checkOrDefault(dueAmountItemBo.getBreachEarlySettle()));
        changeItemBo.setDueFee(checkOrDefault(dueAmountItemBo.getFee()));
        changeItemBo.setDueCharge(checkOrDefault(dueAmountItemBo.getCharge()));
        changeItemBo.setDueReduAmount(checkOrDefault(dueAmountItemBo.getReduAmount()));
        int dueTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(changeItemBo.getDuePrincipal(),
                changeItemBo.getDueBreachOverdue(), changeItemBo.getDueBreachEarlySettle(),
                changeItemBo.getDueFee(), changeItemBo.getDueCharge(), changeItemBo.getDuePenalty(),
                changeItemBo.getDueInterest()), changeItemBo.getDueReduAmount());
        changeItemBo.setDueTotalAmount(dueTotalAmount);
    }


    private void buildUnpaidAmount(RepayPlanItemBo changeItemBo) {
        changeItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(changeItemBo.getDuePrincipal(), changeItemBo.getActualRepaidPrincipal()));
        changeItemBo.setUnpaidInterest(IntegerMathUtil.minus(changeItemBo.getDueInterest(), changeItemBo.getActualRepaidInterest()));
        changeItemBo.setUnpaidPenalty(IntegerMathUtil.minus(changeItemBo.getDuePenalty(), changeItemBo.getActualRepaidPenalty()));
        changeItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(changeItemBo.getDueBreachOverdue(), changeItemBo.getActualRepaidBreachOverdue()));
        changeItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(changeItemBo.getDueBreachEarlySettle(), changeItemBo.getActualRepaidBreachEarlySettle()));
        changeItemBo.setUnpaidFee(IntegerMathUtil.minus(changeItemBo.getDueFee(), changeItemBo.getActualRepaidFee()));
        changeItemBo.setUnpaidCharge(IntegerMathUtil.minus(changeItemBo.getDueCharge(), changeItemBo.getActualRepaidCharge()));
        changeItemBo.setUnpaidReduAmount(changeItemBo.getDueReduAmount());
        int unpaidTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(changeItemBo.getUnpaidPrincipal(),
                changeItemBo.getUnpaidPenalty(), changeItemBo.getUnpaidInterest(),
                changeItemBo.getUnpaidBreachOverdue(), changeItemBo.getUnpaidBreachEarlySettle(),
                changeItemBo.getUnpaidFee(), changeItemBo.getUnpaidCharge()), changeItemBo.getDueReduAmount());
        changeItemBo.setUnpaidTotalAmount(unpaidTotalAmount);
    }


}
