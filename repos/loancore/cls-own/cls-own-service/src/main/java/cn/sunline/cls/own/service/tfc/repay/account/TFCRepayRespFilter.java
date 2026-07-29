package cn.sunline.cls.own.service.tfc.repay.account;

import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.*;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.OrderType;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: Qin Ling
 * @Description: 封装返回体方法
 * @Date:Create：in 2020/5/6 17:55
 */
public class TFCRepayRespFilter extends AbstractProcessFilter<ClsTxnContext<RepayIncomeReq, RepayIncomeResp>> {
    @Override
    public ExecuteStatus process(ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context) {
        RepayIncomeReq reqInfo = context.getReqInfo();
        RepayIncomeResp respInfo = context.getRespInfo();
        //所有的借据
        Map<String, ClsLoan> loanMap = context.getLoanMap();
        //所有的期供
        Map<String, ClsTerm> termMap = context.getLoanInfo().getTermIdMap();
        //结清的借据号集合
        List<String> settleBillNos = context.getLoanInfo().getSettleBillNos();
        //结清的期供集合
        List<ClsTerm> clsTerms = context.getLoanInfo().getSettleTerms();
        //获取还款方式
        OrderType orderType = context.getClsOrderList().get(0).getOrderType();

        List<SettleTerm> settleTerms = new ArrayList<>();
        respInfo.setTotalAmount(reqInfo.getTotalAmount());
        respInfo.setRepayStatus("成功");
        respInfo.setActualAmount(reqInfo.getTotalAmount());
        respInfo.setUid(reqInfo.getUid());
        respInfo.setIncomeDate(context.getLoanInfo().getProcessDate());


        List<RepayDetail> repayDetails = new ArrayList<>();

        List<IncomeBo> repayIncomeBos = reqInfo.getRepayIncomeBos();
        for (IncomeBo incomeBo:repayIncomeBos) {
            String extBizOrderId = incomeBo.getExtBizOrderId();
            List<IncomeOrderTrial> incomeOrderTrialList = incomeBo.getIncomeOrderTrialList();
            //不同的借据
            RepayDetail repayDetail = new RepayDetail();
            List<RepayDetailPlan> repayDetailPlans = new ArrayList<>();
//            BigDecimal earlySettleAmountTotal = BigDecimal.ZERO;
            for (IncomeOrderTrial incomeOrderTrial:incomeOrderTrialList) {
                repayDetail.setExtBizOrderId(extBizOrderId);
               /* BigDecimal earlySettleAmount = incomeOrderTrial.getEarlySettleAmount();
                if(!Objects.isNull(earlySettleAmount)){
                    earlySettleAmountTotal.add(earlySettleAmount);
                }*/
                List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
                for (IncomePlanTrial incomePlanTrial:incomePlanTrialList) {
                    List<String> stringList = new ArrayList<>();
                    Set<String> strings = incomePlanTrial.getAdjustAmountInfoMap().keySet();
                    for (String s:strings) {
                        stringList.add(s);
                    }
                    //不同的期供
                    RepayDetailPlan repayDetailPlan = new RepayDetailPlan();
                    repayDetailPlan.setBillNo(incomeOrderTrial.getBillNo());
                    ClsLoan clsLoan = loanMap.get(incomeOrderTrial.getBillNo());
                    repayDetailPlan.setStageTotal(clsLoan.getLoanTerm());

                    ClsTerm clsTerm = termMap.get(incomePlanTrial.getTermId());
                    repayDetailPlan.setStmtNo(incomeOrderTrial.getStmtNo());
                    repayDetailPlan.setTermId(clsTerm.getTermId());
                    repayDetailPlan.setStageNo(clsTerm.getTermNo());
                    repayDetailPlan.setRepayComponents(stringList);
                    repayDetailPlan.setLeftAmount(clsTerm.getSchdAmt());
                    repayDetailPlan.setRepayAmount(incomePlanTrial.getRepayAmount());
                    repayDetailPlan.setRealRepayAmount(incomePlanTrial.getRepayAmount());

                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.PRINCIPAL))){
                        repayDetailPlan.setPrinciple(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.PRINCIPAL).getRepayValue());
                    }else {
                        repayDetailPlan.setPrinciple(BigDecimal.ZERO);
                    }
                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.FEE))){
                        repayDetailPlan.setFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.FEE).getRepayValue());
                    }else {
                        repayDetailPlan.setFee(BigDecimal.ZERO);
                    }
                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.LATE_FEE))){
                        repayDetailPlan.setLateFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.LATE_FEE).getRepayValue());
                    }else {
                        repayDetailPlan.setLateFee(BigDecimal.ZERO);
                    }
                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.WARRANTY_FEE))){
                        repayDetailPlan.setWarrantyFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.WARRANTY_FEE).getRepayValue());
                    }else {
                        repayDetailPlan.setWarrantyFee(BigDecimal.ZERO);
                    }
                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.INTEREST))){
                        repayDetailPlan.setInterest(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.INTEREST).getRepayValue());
                    }else {
                        repayDetailPlan.setInterest(BigDecimal.ZERO);
                    }
                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.MERCHANT_FEE))){
                        repayDetailPlan.setMerchantFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.MERCHANT_FEE).getRepayValue());
                    }else {
                        repayDetailPlan.setMerchantFee(BigDecimal.ZERO);
                    }
                    if(!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.EARLY_SETTLE_FEE))){
                        repayDetailPlan.setPrepaymentFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.EARLY_SETTLE_FEE).getRepayValue());
                    }else {
                        repayDetailPlan.setPrepaymentFee(BigDecimal.ZERO);
                    }
                    repayDetailPlans.add(repayDetailPlan);
                }
                repayDetail.setRepayDetailPlanList(repayDetailPlans);
            }
//            repayDetail.setEarlySettleAmount(earlySettleAmountTotal);
            repayDetails.add(repayDetail);
        }
        respInfo.setRepayDetailList(repayDetails);
        //对settleBillNos进行去重处理
        List<String> collect = settleBillNos.stream().distinct().collect(Collectors.toList());
        respInfo.setSettleBillList(collect);
        for (ClsTerm clsTerm:clsTerms) {
            String termId = clsTerm.getTermId();
            Integer termNo = clsTerm.getTermNo();
            SettleTerm settleTerm = new SettleTerm();
            settleTerm.setTermId(termId);
            settleTerm.setTermNo(termNo);
            settleTerms.add(settleTerm);
        }
        respInfo.setDeductType(orderType);
        respInfo.setSettleTermList(settleTerms);
        return ExecuteStatus.CONTINUE;
    }
}
