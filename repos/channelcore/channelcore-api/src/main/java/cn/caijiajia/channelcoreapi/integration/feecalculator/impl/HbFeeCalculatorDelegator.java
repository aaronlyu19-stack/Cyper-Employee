package cn.caijiajia.channelcoreapi.integration.feecalculator.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.FeeCalculatorMapping;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialResultBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.feecalculator.IFeeCalculatorDelegator;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.rpc.feign.LoanTrialFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 调用算费应用相关接口委托类
 *
 * @author liuchenglong
 * @date 2025-06-25 16:39
 */
@Component
public class HbFeeCalculatorDelegator extends BaseHbDelegator implements IFeeCalculatorDelegator {

    @Autowired
    private LoanTrialFeignClient loanTrialFeignClient;

    @Override
    protected String callError() {
        return CallError.CALL_FEE_CALCULATOR_ERROR.getMsg();
    }

    @Override
    public FeeCalculatorLoanTrialResultBO getLoanTrial(FeeCalculatorLoanTrialBO feeCalculatorLoanTrialBO) {
        return super.apply(() -> {
            LoanTrialReq loanTrialReq = FeeCalculatorMapping.INSTANCE.convertToLoanTrialReq(feeCalculatorLoanTrialBO);
            LoanTrialResp loanTrialResp = loanTrialFeignClient.getLoanTrial(loanTrialReq);
            return FeeCalculatorMapping.INSTANCE.convertToLoanTrialResultBO(loanTrialResp);
        });
    }
}
