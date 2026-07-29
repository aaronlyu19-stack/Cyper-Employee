package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayApplyBizTask;
import cn.caijiajia.repayengine.service.repay.task.RepayNewBizFlowTask;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

/**
 * 任务使用线程池执行，异步任务执行抛出异常时，此节点无法感知并进行重试，有极低的概率导致无法调起异步流程
 *
 * @author liMingLiang
 * @date 2020/12/09
 */
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowP025004S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private ThreadPoolTaskExecutor repayApplyProcessExecutor;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004S3;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //新流程
        repayContext.getBo().setGrayVersion(Constant.REPAYENGINE_APPLY_SUBMIT_HEAVYASSET_V3_1_0);
        try {
            RepayNewBizFlowTask repayTask = RepayNewBizFlowTask.builder()
                    .bizKey(configFunctions.getBizFlowBizkey(BizFlowConstants.BIZFLOW_HEAVY_V3_1_0_HANDLE))
                    .bizSerial(repayContext.getBizSerial())
                    .repayTaskContext(repayContext)
                    .bizSystemTriggerService(bizSystemTriggerService)
                    .build();
            repayApplyProcessExecutor.execute(repayTask);
        } catch (CjjServerException e) {
            RE_LOG.warn(e, "启动异步还款流程「P025005S3」发生异常");
            repayContext.setMessage(e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }
}
