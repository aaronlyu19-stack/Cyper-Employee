package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * @description: 启动异步流程
 * @author: wuqingwu
 * @create: 2024/04/02 17:30
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE161010)
public class RepayApplyBizFlowPE161010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE161010;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        try {
            RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                    .bizKey(BizFlowConstants.BIZFLOW_BIZ_KEY_ENJOYPAY_V4_0_0_HANDLE)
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
