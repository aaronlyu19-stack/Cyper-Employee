package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer.FundStandBenefitPlanFileAnalyzer;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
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
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Slf4j
@Service
public class FundStandBenefitPlanFileSyncHandler extends AbstractClearingPlanSyncHandler {

    @Autowired
    private FundStandBenefitPlanFileAnalyzer fundStandBenefitPlanFileAnalyzer;
    @Autowired
    protected StagePlanService stagePlanService;

    @Override
    public void handle(ClearingSyncComponentBo clearingSyncComponentBo) {
//  解析分润资方还款计划文件获取对应应还成分数据
        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBos = fundStandBenefitPlanFileAnalyzer.readFileAndAnalyze(clearingSyncComponentBo);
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

                // 本地表还款计划
                RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), Integer.parseInt(bo.getStageNo()));
                RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(origRepayPlan, changeItemBo);

                //组装repayplan参数
                buildRepayPlan(changeItemBo, bo, clearingSyncComponentBo);

                // 检测成分是否发生变更
                if (!ClearingCompareHelper.ifChangeComponent(changeItemBo, origRepayPlan, ClearingCompareHelper.COMPARE_REPAY_SUCCESS)) {
                    log.info("未发生变更:changeItemBo={},origRepayPlan={}", JSON.toJSONString(changeItemBo), JSON.toJSONString(origRepayPlan));
                    return;
                }

                //更新stageplan
                updateStagePlan(changeItemBo, stageOrder.getStageOrderNo());

                updateRepayPlan(changeItemBo, origRepayPlan);

                updateStageOrder(changeItemBo, stageOrder);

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

    private void updateStageOrder(RepayPlanItemBo changeItemBo, StageOrder stageOrder) {
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() != changeItemBo.getFundStatus()) {
            return;
        }
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        boolean present = repayPlanItemBos.stream().filter(v -> ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() != v.getFundStatus()).findFirst().isPresent();
        // 如果还款计划全部结清，则订单结清
        if (!present) {
            RepayPlanItemBo repayPlanItemBo = repayPlanItemBos.stream().filter(v -> v.getStageNo() == stageOrder.getTotalStage()).findFirst().orElseThrow(() -> new RuntimeException("分期状态获取异常"));
            StageOrder updateOrder = new StageOrder();
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(Optional.ofNullable(repayPlanItemBo.getHbRepaidTime()).orElse(new Date()));
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(Optional.ofNullable(repayPlanItemBo.getFundRepaidTime()).orElse(new Date()));
            stageOrderService.updateOrderByOrderNoAndFundStatus(updateOrder, stageOrder.getStageOrderNo(), StageOrderStatus.LENDING.name());
        }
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
        if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == changeItemBo.getHbStatus()) {
            stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
            stagePlan.setHbRepaidTime(changeItemBo.getHbRepaidTime());
        }
        stagePlanService.updateByPrimaryKey(stagePlan);
    }

    private void buildRepayPlan(RepayPlanItemBo changeItemBo, ClearingFileComponentChangeBo fileBo, ClearingSyncComponentBo clearingSyncComponentBo) {

        RepayPlanAmountItemBo dueAmountItemBo = fileBo.getDueAmountItem();
        RepayPlanActualAmountItemBo actualAmountItemBo = fileBo.getActualAmountItem();
        int actualRepaidTotalAmount = Optional.ofNullable(changeItemBo.getActualRepaidTotalAmount()).orElse(0);
        if (!clearingSyncComponentBo.getNotSyncActual()) {
            // 实结成分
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
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(changeItemBo.getExtraComponent());
            if (StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
                clearingExtraComponentBo.setDeductChannel(changeItemBo.getFund());
                changeItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
            }
        }
        // 应还
        buildDueAmount(changeItemBo, dueAmountItemBo);
        // 未还信息
        buildUnpaidAmount(changeItemBo);

        // 处理资方缩期分期
        checkShrinkStage(changeItemBo,clearingSyncComponentBo);

        changeItemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));

    }

    private void checkShrinkStage(RepayPlanItemBo changeItemBo, ClearingSyncComponentBo clearingSyncComponentBo) {
        // 如果资方应还金额变更为 0，资方状态已结清，则变更 hb 状态
        if (0 == changeItemBo.getDueTotalAmount() && ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == changeItemBo.getFundStatus()) {
            Date date = Optional.ofNullable(changeItemBo.getFundRepaidTime()).orElse(DateUtils.stringToDate(clearingSyncComponentBo.getSyncDate(), DateStyle.YYYYMMDD));
            changeItemBo.setActualLabel(ClearingRepayLabelEnum.BENEFIT.getCode());
            changeItemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
            changeItemBo.setHbRepaidTime(date);
            changeItemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
            changeItemBo.setFundRepaidTime(date);
            changeItemBo.setLastActualRepaidDate(DateUtils.dateToString(changeItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));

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
        return SyncFileComponentType.STAND_BENEFIT_PLAN;
    }
}
