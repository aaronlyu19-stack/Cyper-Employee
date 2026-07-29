package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.task.RepayApplyBizTask;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @description: 启动异步流程
 * @author: wuqingwu
 * @create: 2022/06/02 17:01
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR025004)
public class RepayApplyBizFlowPR025004ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;
    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }


    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR025004;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //新流程
            try {
                RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                        .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_ORDER_V3_0_0_HANDLE))
                        .bizSerial(repayContext.getBizSerial())
                        .repayTaskContext(repayContext)
                        .bizSystemTriggerService(bizSystemTriggerService)
                        .build();
                repayApplyProcessExecutor.execute(repayTask);
            } catch (CjjServerException e) {
                log.error(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(),
                        ToStringBuilder.reflectionToString(repayApplyProcessExecutor), ToStringBuilder.reflectionToString(repayContext));
                return createPausedProcessResult(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg());
            }
            return createSuccessProcessResult();

    }
}
