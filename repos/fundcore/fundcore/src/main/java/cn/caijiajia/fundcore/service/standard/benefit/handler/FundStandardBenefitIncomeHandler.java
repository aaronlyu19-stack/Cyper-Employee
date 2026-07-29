package cn.caijiajia.fundcore.service.standard.benefit.handler;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;

public interface FundStandardBenefitIncomeHandler {


    void recordRepayDetail(RepayTransBo repayTransBo);


    CommonRepayTrialResp buildRepayIncome(CommonRepayTrialReq commonRepayTrialReq,TransLog transLog);

    TransLog checkStandRepayIncome(CommonRepayTrialReq commonRepayTrialReq);

    boolean support(String bank);
}
