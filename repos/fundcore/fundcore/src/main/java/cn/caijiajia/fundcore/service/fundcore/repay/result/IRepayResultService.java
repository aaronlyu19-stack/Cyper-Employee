package cn.caijiajia.fundcore.service.fundcore.repay.result;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;

/**
 * 还款结果处理接口
 *
 * @Author wangjingyuan
 * @Date 2019-06-05 17:30
 * @Version 1.0
 **/
public interface IRepayResultService {


    StatusEnum handleFundSuccess(RepayResult successResult, RepayTransBo repayTransBo);


    StatusEnum handleFundSuccessV3(RepayResult successResult, RepayTransBo repayTransBo);

    /**
     * 标准流程还款成功处理
     *
     * @param successResult 还款结果
     * @param repayTransBo  还款流程bo
     * @return 执行结果状态
     */
    StatusEnum fundStandardHandleFundSuccess(RepayResult successResult, RepayTransBo repayTransBo);

    /**
     * 纪录还款日志
     *
     * @param processContext 还款流程上下文
     * @param repayTransBo   还款流程bo
     */
    void recordRepayLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo);

    /**
     * 记录联合还款入账日志
     * @param processContext 进程上下文
     * @param repayTransBo  repayTransBo
     */
    void recordJointLoanFundIncomeLog(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo);

    /**
     * 记录多订单还款日志
     *
     * @param processContext 进程上下文
     * @param repayTransBo 偿还trans bo
     */
    void recordRepayListLog(ProcessContext<RepayListTransBo> processContext, RepayTransBo repayTransBo);

    default boolean support(RepayTransBo repayTransBo) {
        return false;
    }
}
