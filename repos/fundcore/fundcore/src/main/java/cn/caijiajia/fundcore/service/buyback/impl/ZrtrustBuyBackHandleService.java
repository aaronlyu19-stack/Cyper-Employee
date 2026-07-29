package cn.caijiajia.fundcore.service.buyback.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.repay.TrustBuybackBo;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.constant.recon.MarginReconConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractBuyBackHandleService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.standingbook.common.constants.assetlabel.AssetLabelEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 回购文件处理实现子类
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.ZRTRUST)
public class ZrtrustBuyBackHandleService extends AbstractBuyBackHandleService {


    @Autowired
    private RepayPlanService repayPlanService;

    @Override
    public void handleBuyBackByLabel(LabelOrderInfoReq labelOrderInfoReq) {
        List<LabelOrderInfoReq.LabelPlan> labelPlanList = labelOrderInfoReq.getLabelPlanList();
        AtomicInteger seqNo = new AtomicInteger(0);
        for (LabelOrderInfoReq.LabelPlan labelPlan : labelPlanList) {
            if (AssetLabelEnum.BUYBACK.equals(labelPlan.getLabelType())) {
                RepayPlanItemBo repayPlanByOrderNo = repayPlanService.getRepayPlanByOrderNo(labelPlan.getStageOrderNo(), labelPlan.getStageNo());
                Integer labelAmount = labelPlan.getLabelAmount();
                // 总额减去本金后的值
                Integer subtrahendUnpaidPrincipal = IntegerMathUtil.minus(labelAmount, repayPlanByOrderNo.getUnpaidPrincipal());
                Integer currActualPrincipal = subtrahendUnpaidPrincipal > 0 ? repayPlanByOrderNo.getUnpaidPrincipal() : labelAmount;
                if (repayPlanByOrderNo.getUnpaidPrincipal() == 0) {
                    currActualPrincipal = 0;
                    subtrahendUnpaidPrincipal = labelAmount;
                }
                // 减去本金 再减利息 后的值
                Integer subtrahendUnpaidInterest = IntegerMathUtil.minus(subtrahendUnpaidPrincipal, repayPlanByOrderNo.getUnpaidInterest());
                Integer currActualInterest = subtrahendUnpaidInterest > 0 ? repayPlanByOrderNo.getUnpaidInterest() : subtrahendUnpaidPrincipal;
                if (repayPlanByOrderNo.getUnpaidInterest() == 0) {
                    currActualInterest = 0;
                    subtrahendUnpaidInterest = labelAmount;
                }
                if (currActualInterest < 0) {
                    currActualInterest = 0;
                }
                Integer currActualPenalty = subtrahendUnpaidInterest > 0 ? subtrahendUnpaidInterest : 0;
                if (currActualPenalty < 0) {
                    currActualPenalty = 0;
                }

                TrustBuybackBo trustBuybackBo = TrustBuybackBo.builder()
                        .currActualPrincipal(currActualPrincipal)
                        .currActualInterest(currActualInterest)
                        .currActualPenalty(currActualPenalty)
                        .totalActualPrincipal(IntegerMathUtil.add(repayPlanByOrderNo.getActualRepaidPrincipal(), currActualPrincipal))
                        .totalActualInterest(IntegerMathUtil.add(repayPlanByOrderNo.getActualRepaidInterest(), currActualInterest))
                        .totalActualPenalty(IntegerMathUtil.add(repayPlanByOrderNo.getActualRepaidPenalty(), currActualPenalty))
                        .build();
                insertBuyBackTransLog(labelPlan, seqNo.getAndIncrement(), labelOrderInfoReq, trustBuybackBo);
                updateBuyBackByLabel(labelPlan);
                updateRepayPlanByMargin(labelPlan, repayPlanByOrderNo, trustBuybackBo);

            }
        }

    }

    /**
     * 记录translog
     *
     * @param labelPlan
     * @param count
     * @param labelOrderInfoReq
     * @return
     */
    protected void insertBuyBackTransLog(LabelOrderInfoReq.LabelPlan labelPlan, int count, LabelOrderInfoReq labelOrderInfoReq, TrustBuybackBo trustBuybackBo) {
        TransLog transLog = new TransLog();
        String serial = String.join("_", labelOrderInfoReq.getBatchNo(), String.valueOf(count));
        transLog.setTransSerial(serial);
        transLog.setBizSerial(serial);
        transLog.setStageOrderNo(labelPlan.getStageOrderNo());
        transLog.setBeginStage(labelPlan.getStageNo());
        transLog.setEndStage(labelPlan.getStageNo());
        transLog.setBatchNo(labelOrderInfoReq.getBatchNo());
        transLog.setResult(StatusEnum.SUCCESS.name());
        transLog.setAmount(labelPlan.getLabelAmount());
        transLog.setBank(labelOrderInfoReq.getBank());
        transLog.setAssetId(labelOrderInfoReq.getAssetId());
        transLog.setTransType(labelPlan.getLabelType().name());
        transLog.setSubTransType(String.join("_", labelOrderInfoReq.getBank(), labelPlan.getLabelType().name()));
        transLog.setUid(labelPlan.getUid());
        transLog.setMerchDate(labelPlan.getLabelDate());
        transLog.setRespInfo(JSONObject.toJSONString(trustBuybackBo));
        transLogService.insertSelective(transLog);
    }

    /**
     * 回购打标
     *
     * @param
     */
    public void updateBuyBackByLabel(LabelOrderInfoReq.LabelPlan plan) {
        StagePlan stagePlan = stagePlanService.getStagePlan(plan.getStageOrderNo(), plan.getStageNo());
        if (stagePlan != null) {
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(stagePlan.getId());
            updatePlan.setIsMargin(true);
            updatePlan.setActualAmount(IntegerMathUtil.add(plan.getLabelAmount(), stagePlan.getActualAmount()));
            updatePlan.setFundPreStatus(BuybackTagEnum.BUYBACK.name());
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(plan.getLabelDate());
            stagePlanService.updateByPrimaryKeySelective(updatePlan);

            if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                StageOrder recordStage = new StageOrder();
                recordStage.setFundStatus(StageOrderStatus.PAY_OFF.name());
                recordStage.setFundRepayTime(plan.getLabelDate());
                stageOrderService.updateOrderByOrderNoAndFundStatus(recordStage, plan.getStageOrderNo(), StageOrderStatus.LENDING.name());
            }
        }
    }

    /**
     * 模拟对账回购
     *
     * @param plan
     * @param repayPlanByOrderNo
     * @param trustBuybackBo
     */
    protected void updateRepayPlanByMargin(LabelOrderInfoReq.LabelPlan plan, RepayPlanItemBo repayPlanByOrderNo, TrustBuybackBo trustBuybackBo) {

        JSONObject marginFile = new JSONObject();
        marginFile.put(MarginReconConstant.STAGE_NO, plan.getStageNo());
        marginFile.put(MarginReconConstant.MARGIN_DATE, DateUtils.dateToString(plan.getLabelDate(), DateStyle.YYYYMMDD));
        marginFile.put(MarginReconConstant.LOAN_NO, repayPlanByOrderNo.getLoanReceiptNo());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PRINCIPAL, trustBuybackBo.getTotalActualPrincipal());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_INTEREST, trustBuybackBo.getTotalActualInterest());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_PENALTY, trustBuybackBo.getTotalActualPenalty());
        marginFile.put(ClearingReconConstant.ACTUAL_REPAID_FEE, 0);

        clearingRepayReconAgentAdapter.handleMargin(marginFile, ClearingRepayLabelEnum.BUYBACK);
    }

}
