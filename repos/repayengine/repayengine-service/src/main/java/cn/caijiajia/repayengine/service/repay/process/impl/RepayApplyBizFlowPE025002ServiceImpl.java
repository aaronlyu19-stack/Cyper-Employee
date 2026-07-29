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
import cn.caijiajia.repayengine.service.repay.task.RepayApplyBizTask;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @description: 异步处理还款流程
 * @author: wuqingwu
 * @create: 2021/08/16 14:58
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowPE025002ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);


    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE025002;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_ENJOYPAY_V3_3_0_HANDLE))
                    .bizSerial(repayContext.getBizSerial())
                    .repayTaskContext(repayContext)
                    .bizSystemTriggerService(bizSystemTriggerService)
                    .build();
            repayApplyProcessExecutor.execute(repayTask);
        } catch (Exception e) {
            RE_LOG.error(e, LogPayLoad.of(ErrorCode.COMMON_TASK_SUBMIT_ERROR.getMsg(), repayContext.getBo()));
            throw e;
        }
        return createSuccessProcessResult();

    }
}
