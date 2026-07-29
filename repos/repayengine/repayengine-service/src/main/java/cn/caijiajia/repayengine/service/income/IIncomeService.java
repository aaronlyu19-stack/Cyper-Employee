package cn.caijiajia.repayengine.service.income;

import cn.caijiajia.loan.common.req.repay.RepayIncomeReq;
import cn.caijiajia.loan.common.resp.repay.RepayIncomeResp;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.sunline.feignclient.model.tfc.RepayIncomeReqFeign;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
public interface IIncomeService {

    void insertFromIncomeTrial(RepayApplyBo repayApplyBo, Map<String, BaseDeductBill> deductBillMap, RepayIncomeReq incomeTrialReq, RepayIncomeResp incomeTrialResp);

    void insertFromIncomeTrialV3(RepayApplyBo repayApplyBo, Map<String, DeductBill> deductBillMap, RepayIncomeReqFeign repayIncomeReqFeign, RepayIncomeResp incomeTrialResp);
}
