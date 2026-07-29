package cn.sunline.cls.own.service.tfc.repay.account;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import cn.sunline.cls.base.facility.manager.TermManager;
import cn.sunline.cls.base.facility.query.LoanInquirer;
import cn.sunline.cls.base.facility.query.OrderInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsOrder;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayDetail;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayDetailPlan;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeReq;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.RepayIncomeResp;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.SettleTerm;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.common.service.SystemStatusService;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * @Author: Qin Ling
 * @Description: 还款入账幂等、order锁判断
 * @Date:Create：in 2020/4/26 11:18
 */
public class TFCRepayIdeFilter extends AbstractProcessFilter<ClsTxnContext<RepayIncomeReq, RepayIncomeResp>> {
    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanInquirer loanInquirer;
    
    @Autowired
    private OrderInquirer orderInquirer;

    @Autowired
    private TermManager termManger;

    @Autowired
    private SystemStatusService globalManagementService;

    @Override
    public ExecuteStatus process(ClsTxnContext<RepayIncomeReq, RepayIncomeResp> context) {
        Date bizDateTime = globalManagementService.getSystemStatus().getBizDateTime();
        context.setProcessDate(bizDateTime);
        context.getLoanInfo().setProcessDate(bizDateTime);
        RepayIncomeReq reqInfo = context.getReqInfo();
        List<String> billNoList = reqInfo.getBillNoList();
        String stmtNo = reqInfo.getStmtNo();
        String origExtBizOrderId = reqInfo.getOrigExtBizOrderId();
        List<IncomeBo> repayIncomeBos = reqInfo.getRepayIncomeBos();
        if (CollectionUtils.isEmpty(repayIncomeBos)) {
        	throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc() + "入账明细为空");
		}
        if ((Objects.isNull(billNoList) && Objects.isNull(stmtNo)) || (!Objects.isNull(billNoList) && !Objects.isNull(stmtNo))) {
            RespCode.E_001.exception("账期和借据号不能同时为空或同时不为空");
        }
        if (!Objects.isNull(billNoList) && billNoList.isEmpty()) {
            RespCode.E_001.exception("借据号集合billNoList数据不能为空");
        }
        if (!Objects.isNull(stmtNo) && "".equals(stmtNo)) {
            RespCode.E_001.exception("账期stmtNo数据不能为空字符串");
        }
        //加载被锁父订单
//        List<ClsOrder> clsOrders = loadService.retrieveOrderByOrigOrderId(context, origExtBizOrderId, true);
//        for (ClsOrder clsOrder : clsOrders) {
//            if (clsOrder.getOrderStatus() != OrderStatus.J) {
//                logger.warn("还款入账幂等，还款流水号[{}]的父账单状态为[{}]，不执行还款入账 ", origExtBizOrderId, clsOrder.getOrderStatus());
//                RespCode.E_001.exception("还款入账幂等，还款流水号[{" + origExtBizOrderId + "}]的父账单状态为[{" + clsOrder.getOrderStatus() + "}]，没有上锁不执行还款入账");
//            }
//        }
        List<ClsOrder> clsOrders = orderInquirer.findOrderByOrigOrderIdList(origExtBizOrderId);
        if (CollectionUtils.isEmpty(clsOrders)) {
        	RespCode.E_001.exception("根据还款流水号[{" + origExtBizOrderId + "}]未找到对应的订单");
		}
        int isParent = 0;
        Map<String, ClsOrder> orderMap = new HashMap<>();// 下面幂等判断使用
        Map<String, ClsOrder> billNoOrderMap = new HashMap<>();// 后面代码取值使用
        for (ClsOrder clsOrder : clsOrders) {
        	// 父订单处理
        	if (StringUtils.isBlank(clsOrder.getBillNo())){
        		isParent++;
        		if (clsOrder.getOrderStatus() != OrderStatus.J) {
        			logger.warn("还款入账幂等，还款流水号[{}]的父账单状态为[{}]，不执行还款入账 ", origExtBizOrderId, clsOrder.getOrderStatus());
        			RespCode.E_001.exception("还款入账幂等，还款流水号[{" + origExtBizOrderId + "}]的父账单状态为[{" + clsOrder.getOrderStatus() + "}]，没有上锁不执行还款入账");
        		}
        	}else {
        		billNoOrderMap.put(clsOrder.getBillNo(), clsOrder);
			}
			
			if (StringUtils.isNotBlank(clsOrder.getExtBizOrderId())) orderMap.put(clsOrder.getExtBizOrderId(), clsOrder);
		}
        if (isParent == 0) RespCode.E_001.exception("加载支付订单失败，找不到还款流水号为["+ origExtBizOrderId +"]的父订单");
        context.setClsOrderList(clsOrders);
        context.getLoanInfo().setOrderMap(billNoOrderMap);
        
        OrderType orderType = clsOrders.get(0).getOrderType();
        //通过还款流水号和入账流水号判断是否重复还款入账，
        for (IncomeBo incomeBo : repayIncomeBos) {
            String extBizOrderId = incomeBo.getExtBizOrderId();
//            Boolean aBoolean = loadService.retrieveOrdersByOrigAndBizOrderId(origExtBizOrderId, extBizOrderId);
//            if (aBoolean) {
//                logger.info("还款入账幂等，还款流水号[{" + origExtBizOrderId + "}]入账流水号[{" + extBizOrderId + "}]已存在库中,不做重复入账");
//                RepayIncomeResp repayIncomeResp = this.returnMoreRepayIncomeResp(reqInfo, orderType,context);
//                repayIncomeResp.setRespCode(RespCode.S_000.name());
//                repayIncomeResp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
//                context.setRespInfo(repayIncomeResp);
//                return ExecuteStatus.STOP;
//            }
            if (orderMap.containsKey(extBizOrderId)) {
            	logger.info("还款入账幂等，还款流水号[{" + origExtBizOrderId + "}]入账流水号[{" + extBizOrderId + "}]已存在库中,不做重复入账");
                RepayIncomeResp repayIncomeResp = this.returnMoreRepayIncomeResp(reqInfo, orderType,context);
                repayIncomeResp.setRespCode(RespCode.S_000.name());
                repayIncomeResp.setRespDesc(RespCode.S_000.getDesc() + "[幂等交易]");
                context.setRespInfo(repayIncomeResp);
                return ExecuteStatus.STOP;
			}
            
        }
        return ExecuteStatus.CONTINUE;
    }

    /**
     * 幂等返回响应体组装
     */
    private RepayIncomeResp returnMoreRepayIncomeResp(RepayIncomeReq reqInfo,OrderType orderType,ClsTxnContext<? extends ReqInfo, ? extends RespInfo> context){
        RepayIncomeResp respInfo = new RepayIncomeResp();
        List<IncomeBo> repayIncomeBos = reqInfo.getRepayIncomeBos();
        //遍历请求体里的借据
        Map<String, ClsLoan> loanMap = new HashMap<>();
        //遍历请求体里的期供
        Map<String, ClsTerm> termMap = new HashMap<>();
        //结清的借据号集合
        Set<String> settleBillNos = new HashSet<>();

        //加载数据
        for (IncomeBo income : repayIncomeBos) {
            List<IncomeOrderTrial> incomeOrderTrialList = income.getIncomeOrderTrialList();
            // 遍历借据
            for (IncomeOrderTrial order : incomeOrderTrialList) {
                ClsLoan loan = new ClsLoan();
                loan.fillValueFromBO(loanInquirer.findLoanByBillNo(order.getBillNo()).toBO());
                loanMap.put(order.getBillNo(), loan);
                LoanStatus loanStatus = loan.getLoanStatus();
                if (LoanStatus.S == loanStatus) {
                    settleBillNos.add(loan.getBillNo());
                }
                List<IncomePlanTrial> incomePlanTrialList = order.getIncomePlanTrialList();
                // 遍历分期
                for (IncomePlanTrial plan : incomePlanTrialList) {
                    ClsTerm term = new ClsTerm();
                    term.fillValueFromBO(termManger.findClsTermByBillNoAndTermId(order.getBillNo(), plan.getTermId()).toBO());
                    termMap.put(plan.getTermId(), term);
                }
            }
        }


        List<SettleTerm> settleTerms = new ArrayList<>();
        respInfo.setTotalAmount(reqInfo.getTotalAmount());
        respInfo.setRepayStatus("成功");
        respInfo.setActualAmount(reqInfo.getTotalAmount());
        respInfo.setUid(reqInfo.getUid());
        respInfo.setIncomeDate(context.getProcessDate());
        List<RepayDetail> repayDetails = new ArrayList<>();
        for (IncomeBo incomeBo : repayIncomeBos) {
            String extBizOrderId = incomeBo.getExtBizOrderId();
            List<IncomeOrderTrial> incomeOrderTrialList = incomeBo.getIncomeOrderTrialList();
            //不同的借据
            RepayDetail repayDetail = new RepayDetail();
            List<RepayDetailPlan> repayDetailPlans = new ArrayList<>();
            for (IncomeOrderTrial incomeOrderTrial : incomeOrderTrialList) {
                repayDetail.setExtBizOrderId(extBizOrderId);
                /*BigDecimal earlySettleAmount = incomeOrderTrial.getEarlySettleAmount();
                if(!Objects.isNull(earlySettleAmount)){
                    earlySettleAmountTotal.add(earlySettleAmount);
                }*/
                List<IncomePlanTrial> incomePlanTrialList = incomeOrderTrial.getIncomePlanTrialList();
                for (IncomePlanTrial incomePlanTrial : incomePlanTrialList) {
                    List<String> stringList = new ArrayList<>();
                    Set<String> strings = incomePlanTrial.getAdjustAmountInfoMap().keySet();
                    for (String s : strings) {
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

                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.PRINCIPAL))) {
                        repayDetailPlan.setPrinciple(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.PRINCIPAL).getRepayValue());
                    } else {
                        repayDetailPlan.setPrinciple(BigDecimal.ZERO);
                    }
                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.FEE))) {
                        repayDetailPlan.setFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.FEE).getRepayValue());
                    } else {
                        repayDetailPlan.setFee(BigDecimal.ZERO);
                    }
                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.LATE_FEE))) {
                        repayDetailPlan.setLateFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.LATE_FEE).getRepayValue());
                    } else {
                        repayDetailPlan.setLateFee(BigDecimal.ZERO);
                    }
                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.WARRANTY_FEE))) {
                        repayDetailPlan.setWarrantyFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.WARRANTY_FEE).getRepayValue());
                    } else {
                        repayDetailPlan.setWarrantyFee(BigDecimal.ZERO);
                    }
                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.INTEREST))) {
                        repayDetailPlan.setInterest(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.INTEREST).getRepayValue());
                    } else {
                        repayDetailPlan.setInterest(BigDecimal.ZERO);
                    }
                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.MERCHANT_FEE))) {
                        repayDetailPlan.setMerchantFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.MERCHANT_FEE).getRepayValue());
                    } else {
                        repayDetailPlan.setMerchantFee(BigDecimal.ZERO);
                    }
                    if (!Objects.isNull(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.EARLY_SETTLE_FEE))) {
                        repayDetailPlan.setPrepaymentFee(incomePlanTrial.getAdjustAmountInfoMap().get(ShuHeBucketConstants.EARLY_SETTLE_FEE).getRepayValue());
                    } else {
                        repayDetailPlan.setPrepaymentFee(BigDecimal.ZERO);
                    }
                    repayDetailPlans.add(repayDetailPlan);
                }
                repayDetail.setRepayDetailPlanList(repayDetailPlans);
            }
            repayDetails.add(repayDetail);
        }
        respInfo.setRepayDetailList(repayDetails);
        List<String> settleBillList = new ArrayList<>(settleBillNos);
        respInfo.setSettleBillList(settleBillList);
        for (ClsTerm clsTerm : termMap.values()) {
            TermStatus termStatus = clsTerm.getTermStatus();
            if (TermStatus.S == termStatus) {
                String termId = clsTerm.getTermId();
                Integer termNo = clsTerm.getTermNo();
                SettleTerm settleTerm = new SettleTerm();
                settleTerm.setTermId(termId);
                settleTerm.setTermNo(termNo);
                settleTerms.add(settleTerm);
            }
        }
        respInfo.setDeductType(orderType);
        respInfo.setSettleTermList(settleTerms);
        return respInfo;
    }

}
