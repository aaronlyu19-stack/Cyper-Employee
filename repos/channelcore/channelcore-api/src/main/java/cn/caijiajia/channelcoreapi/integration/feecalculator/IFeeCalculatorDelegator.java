package cn.caijiajia.channelcoreapi.integration.feecalculator;

import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.FeeCalculatorLoanTrialResultBO;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

/**
 * 调用feecalculator应用相关接口委托类
 *
 * @author liuchenglong
 * @date 2025-06-25 15:53
 */
public interface IFeeCalculatorDelegator extends IDelegator {

    /**
     * 调用feecalculator，重资产借款试算
     *
     * @param feeCalculatorLoanTrialBO 试算参数
     * @return 试算结果
     */
    FeeCalculatorLoanTrialResultBO getLoanTrial(FeeCalculatorLoanTrialBO feeCalculatorLoanTrialBO);
}
