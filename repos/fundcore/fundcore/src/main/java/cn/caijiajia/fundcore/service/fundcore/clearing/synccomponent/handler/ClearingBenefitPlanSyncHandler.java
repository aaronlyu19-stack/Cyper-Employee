package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer.ClearingBenefitFxFileAnalyzer;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Slf4j
@Service
public class ClearingBenefitPlanSyncHandler extends AbstractClearingPlanSyncHandler {

    @Autowired
    private ClearingBenefitFxFileAnalyzer clearingBenefitFxFileAnalyzer;
    @Autowired
    protected StagePlanService stagePlanService;

    @Override
    public void handle(ClearingSyncComponentBo clearingSyncComponentBo) {
//  解析分润资方还款计划文件获取对应应还成分数据
        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBos = clearingBenefitFxFileAnalyzer.readFileAndAnalyze(clearingSyncComponentBo);
        if (clearingFileComponentChangeBos != null && clearingFileComponentChangeBos.size() > 0) {
            clearingFileComponentChangeBos.stream().forEach(handleBenefitChangePlan(clearingSyncComponentBo));
        }
    }

    private Consumer<ClearingFileComponentChangeBo> handleBenefitChangePlan(ClearingSyncComponentBo clearingSyncComponentBo) {
        return (bo -> {
            String lockKey = "";
            try {
                // 还款计划文件拿到的是loan_no
                StageOrder stageOrder = stageOrderService.getStageOrderByLoanReceiptNo(bo.getLoanNo());
                stageOrder = stageOrder != null ? stageOrder : stageOrderService.getStageOrderByTransSerial(bo.getLoanNo());
                if (stageOrder == null) {
                    log.warn("二清计划更新，未发现次订单,{}", JSON.toJSONString(bo));
                    return;
                }
                log.info("二清计划更新，{}", JSON.toJSONString(bo));
                lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
                distributedLock.lock(lockKey);

                // 原始还款计划
                RepayPlanItemBo origRepayPlan = checkAndSyncPlan(stageOrder, Integer.parseInt(bo.getStageNo()));

                RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(origRepayPlan, changeItemBo);

                //组装repayplan参数
                buildRepayPlan(changeItemBo, bo, clearingSyncComponentBo);

                if (BankEnum.FMFR.name().equals(stageOrder.getFund())) {
                    // 检测成分是否发生变更
                    if (!ClearingCompareHelper.checkIfChangeRepayPlan(changeItemBo, origRepayPlan, ClearingCompareHelper.COMPARE_REPAY_SUCCESS)) {
                        log.info("未发生变更:changeItemBo={},origRepayPlan={}", JSON.toJSONString(changeItemBo), JSON.toJSONString(origRepayPlan));
                        return;
                    }
                } else {
                    // 检测成分是否发生变更
                    if (!ClearingCompareHelper.ifChangeComponent(changeItemBo, origRepayPlan, ClearingCompareHelper.COMPARE_REPAY_SUCCESS)) {
                        log.info("未发生变更:changeItemBo={},origRepayPlan={}", JSON.toJSONString(changeItemBo), JSON.toJSONString(origRepayPlan));
                        return;
                    }
                }

                //更新stageplan
                updateStagePlan(changeItemBo, stageOrder.getStageOrderNo());

                updateRepayPlan(changeItemBo, origRepayPlan);

                clearingRepayPlanAfter(stageOrder, changeItemBo, origRepayPlan);
            } catch (Exception e) {
                log.warn("二清同步器异常,{}", JSON.toJSONString(bo), e);
            } finally {
                if (StringUtils.isNotEmpty(lockKey)) {
                    distributedLock.unlock(lockKey);
                }
            }
        });

    }


    private void clearingRepayPlanAfter(StageOrder stageOrder, RepayPlanItemBo changeItemBo, RepayPlanItemBo origRepayPlan) {
        try {
            repaySparklingRepayPlanService.sendSettlementNotify(stageOrder, origRepayPlan, changeItemBo);
        } catch (Exception e) {
            log.warn("还款成功，发送消息异常");
        }
    }


    private void updateStagePlan(RepayPlanItemBo changeItemBo, String stageOrderNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, changeItemBo.getStageNo());
        stagePlan.setPrincipal(changeItemBo.getDuePrincipal());
        stagePlan.setInterest(changeItemBo.getDueInterest());
        stagePlan.setDamageFee(changeItemBo.getDuePenalty());
        stagePlan.setTotalAmount(IntegerMathUtil.add(stagePlan.getPrincipal(), stagePlan.getInterest(), stagePlan.getDamageFee()));
        stagePlan.setActualAmount(changeItemBo.getActualRepaidTotalAmount());
        stagePlanService.updateByPrimaryKey(stagePlan);
    }

    private void buildRepayPlan(RepayPlanItemBo changeItemBo, ClearingFileComponentChangeBo fileBo, ClearingSyncComponentBo clearingSyncComponentBo) {

        RepayPlanAmountItemBo dueAmountItemBo = fileBo.getDueAmountItem();
        RepayPlanActualAmountItemBo actualAmountItemBo = fileBo.getActualAmountItem();

        //  此配置用户资方还款计划 未提供实还成分
        //  则通过标准对账更新  初始使用资方：FMFR
        if (!clearingConfigs.getFileSyncDueComponentBanks().contains(changeItemBo.getFund())) {
            // 实结成分
            int actualRepaidTotalAmount = Optional.ofNullable(changeItemBo.getActualRepaidTotalAmount()).orElse(0);
            buildActualAmount(changeItemBo, actualAmountItemBo);
            boolean actualChange = changeItemBo.getActualRepaidTotalAmount() >= 0 && changeItemBo.getActualRepaidTotalAmount() != actualRepaidTotalAmount;
            if (fileBo.getFundRepaidTime() != null || actualChange) {
                Date fileFundRepaidTime = DateUtils.stringToDate(fileBo.getFundRepaidTime());
                changeItemBo.setFundRepaidTime(Optional.ofNullable(fileFundRepaidTime).orElse(DateUtils.stringToDate(clearingSyncComponentBo.getSyncDate())));
                if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == changeItemBo.getFundStatus()) {
                    changeItemBo.setFundStatus(ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
                }
                changeItemBo.setActualLabel(Optional.ofNullable(changeItemBo.getActualLabel()).orElse(changeItemBo.getActualRepaidTotalAmount() > 0 ? ClearingRepayLabelEnum.BENEFIT.getCode() : null));
                changeItemBo.setLastActualRepaidDate(DateUtils.dateToString(changeItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
            }
        }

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

    private void buildActualAmount(RepayPlanItemBo changeItemBo, RepayPlanActualAmountItemBo actualAmountItemBo) {
        changeItemBo.setActualRepaidPrincipal(checkOrDefault(actualAmountItemBo.getActualRepaidPrincipal()));
        changeItemBo.setActualRepaidInterest(checkOrDefault(actualAmountItemBo.getActualRepaidInterest()));
        changeItemBo.setActualRepaidFee(checkOrDefault(actualAmountItemBo.getActualRepaidFee()));
        changeItemBo.setActualRepaidCharge(checkOrDefault(actualAmountItemBo.getActualRepaidCharge()));
        changeItemBo.setActualRepaidPenalty(checkOrDefault(actualAmountItemBo.getActualRepaidPenalty()));
        changeItemBo.setActualRepaidBreachOverdue(checkOrDefault(actualAmountItemBo.getActualRepaidBreachOverdue()));
        changeItemBo.setActualRepaidBreachEarlySettle(checkOrDefault(actualAmountItemBo.getActualRepaidBreachEarlySettle()));
        int actualRepaidTotalAmount = IntegerMathUtil.add(changeItemBo.getActualRepaidPrincipal(),
                changeItemBo.getActualRepaidInterest(), changeItemBo.getActualRepaidCharge(),
                changeItemBo.getActualRepaidFee(), changeItemBo.getActualRepaidPenalty(),
                changeItemBo.getActualRepaidBreachOverdue(), changeItemBo.getActualRepaidBreachEarlySettle());

        changeItemBo.setActualRepaidTotalAmount(actualRepaidTotalAmount);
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


    @Override
    public SyncFileComponentType getComponentType() {
        return SyncFileComponentType.BENEFIT_PLAN;
    }
}
