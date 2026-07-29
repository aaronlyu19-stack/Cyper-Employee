package cn.caijiajia.fundcore.service.standard.benefit;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.standard.benefit.handler.FundStandardBenefitIncomeHandler;
import cn.caijiajia.fundcore.service.standard.benefit.handler.FundStandardBenefitIncomeHandlerFactory;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FundStandardBenefitRepayRecordHandler {

    @Autowired
    private FundStandardBenefitIncomeHandlerFactory fundStandardBenefitIncomeHandlerFactory;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    /**
     * 最初设想：为解决分润类还款业务，其中部分资方，还款查询接口不返回 本次交易明细，需要单独处理
     *
     * @param repayTransBo
     */
    public void repaySuccessAfter(RepayTransBo repayTransBo) {
        try {
            if (!clearingCheckHelper.ifStandardBenefitBanks(repayTransBo.getBank())) {
                return;
            }
            FundStandardBenefitIncomeHandler handler = fundStandardBenefitIncomeHandlerFactory.findHandler(repayTransBo.getBank());
            handler.recordRepayDetail(repayTransBo);

        } catch (Exception e) {
            log.warn("FundStandardRepaySuccessAfterHandler,处理异常", JSONObject.toJSONString(repayTransBo), e);
        }
    }


    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        FundStandardBenefitIncomeHandler handler = fundStandardBenefitIncomeHandlerFactory.findHandler(commonRepayTrialReq.getBank());
        TransLog transLog = handler.checkStandRepayIncome(commonRepayTrialReq);
        if (transLog == null) {
            return null;
        }
        CommonRepayTrialResp commonRepayTrialResp = handler.buildRepayIncome(commonRepayTrialReq, transLog);
        if (commonRepayTrialResp == null) {
            throw new RuntimeException("获取资方交易明细结果异常");
        }
        return commonRepayTrialResp;
    }
}
