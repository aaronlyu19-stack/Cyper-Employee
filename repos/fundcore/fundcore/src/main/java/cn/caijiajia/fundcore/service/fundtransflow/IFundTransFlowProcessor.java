package cn.caijiajia.fundcore.service.fundtransflow;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;

/**
 * @desc ：对资交易流程状态 处理器
 * @auth ：majc
 * @date ：2024/2/29
 **/
public interface IFundTransFlowProcessor {

    /**
     * 流程处理前
     * @param context
     * @return
     */
    ProcessResult processBefore(FundTransFlowContext context);

    /**
     * 流程处理后
     * @param context
     */
    void processAfter(FundTransFlowContext context);

    FundTransFLowStatusEnum fundTransFlowStatus();

}
