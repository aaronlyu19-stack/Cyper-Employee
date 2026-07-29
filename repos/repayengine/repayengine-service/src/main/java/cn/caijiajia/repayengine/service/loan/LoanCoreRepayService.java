package cn.caijiajia.repayengine.service.loan;

import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.LockPlanResp;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.sunline.cls.param.enums.DeductType;
import cn.sunline.cls.param.enums.ProductGroupType;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2RespFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayLoanInfo;

import java.util.List;
import java.util.Map;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2020/6/13 15:18
 **/
public interface LoanCoreRepayService {

    /**
     * 还款锁分期接口
     *
     * @param uid
     * @param contractNo
     * @param billCycle
     * @param stageOrderNoList
     * @param repayApplyNo
     * @param lockAmount
     * @param productGroupType
     * @param deductType
     * @return
     **/
    List<LockPlanResp> tryRepayPlans(String uid, String contractNo, String billCycle, List<String> stageOrderNoList,
        String repayApplyNo, Integer lockAmount, ProductGroupType productGroupType, DeductType deductType);

    List<LockPlanResp> tryRepayPlansV2(String uid, String contractNo, String billCycle, List<String> stageOrderNoList, String repayApplyNo,
                                       Integer lockAmount, ProductGroupType productGroupType, DeductType deductType);

    void tryRepayPlansForStage(String uid, String lockSerial, List<String> stageOrderNoList, List<String> stagePlanNoList,
                               DeductType deductType, String extRepayType);

    /**
     * 还款入账接口
     *  @param repayIncomeReq
     *            repayIncomeReq
     * @param stageOrderWrapperList
     * @param deductBillByIncomeSerialNo
     **/
    RepayIncomeResp repayIncome(RepayIncomeReq repayIncomeReq, List<StageOrderWrapper> stageOrderWrapperList, Map<String, BaseDeductBill> deductBillByIncomeSerialNo);

    RepayIncomeResp repayIncomeV2(RepayIncomeReqFeign repayIncomeRequest, List<StageOrderWrapper> stageOrderWrapperList);

    /**
     * 还款解锁分期接口
     *
     * @param lockSerial
     *            lockSerial
     **/
    void cancelRepayPlans(String lockSerial);

    /**
     * 还款返现接口
     *
     * @param incomeReq
     *            incomeReq
     **/
    void orderRefundIncome(RefundIncomeReq incomeReq);

    /**
     * 还款优惠券返现接口
     *
     * @param rebateIncomeReq
     *            incomeReq
     **/
    void orderRebateIncome(RefundIncomeReq rebateIncomeReq);

    List<LockPlanResp> tryRepayPlansV3(String uid, List<String> billNoList, Map<String,List<String>> stagePlanNoByOrderNoMap, String repayApplyNo,
                                              Integer lockAmount, DeductType deductType,String extRepayType);

    RepayIncomeV2RespFeign repayIncomeV3(RepayApplyBo repayApplyBo, List<DeductBill> deductBillList, List<String> billNoList, List<RepayLoanInfo> repayLoanInfoList, String repaymentBillNo);

    RepayIncomeV2RespFeign packageRepayIncome(RepayApplyBo repayApplyBo, Map<String,List<DeductBill>> successDeductBillListByRepaymentBillNoMap,
                                                     Map<String,List<String>> billNoListByRepaymentBillNoMap,Map<String,List<RepayLoanInfo>> repayLoanInfoListByRepaymentBillNoMap, String trialBillNo);

    RepayIncomeV2RespFeign packageRepayIncome(RepayApply repayApply, List<DeductBill> successDeductBillList,List<String> billNoList,
                                              List<RepayLoanInfo> repayLoanInfoList, String trialBillNo);

}
