package cn.caijiajia.feecalculator.service.v4;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/25 5:11 PM
 */
@Component
public abstract class BaseRepayTrialBizFlowProcess<RequestParamT> extends BaseBizFlowProcess<RequestParamT> {
    @Autowired
    private LogMonitorService logMonitorService;

    /**
     * process真实执行封装类，可在真实执行前后进行扩展
     *
     * @param context      上下文
     * @param requestParam 原始业务流程请求参数
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RequestParamT> context, RequestParamT requestParam) {
        long stTim = System.currentTimeMillis();
        ProcessResult processResult = process(context, requestParam);
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, getName(), stTim);
        return processResult;
    }

    /**
     * process真实执行类，所有process均需实现本方法
     * @param context      上下文
     * @param requestParam 原始业务流程请求参数
     * @return
     */
    protected abstract ProcessResult process(ProcessContext<RequestParamT> context, RequestParamT requestParam) ;

}
