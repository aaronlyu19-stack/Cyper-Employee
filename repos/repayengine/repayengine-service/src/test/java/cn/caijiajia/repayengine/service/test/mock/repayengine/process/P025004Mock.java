package cn.caijiajia.repayengine.service.test.mock.repayengine.process;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.RepayApplyBizTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 重资产还款异步拉起
 */
@Slf4j
@Component
public class P025004Mock extends AbstractRepayBizFlowServiceImpl implements InitializingBean {

    @Autowired
    private BizFlowClient bizFlowClient;

    @Override
    public void afterPropertiesSet() {
        init();
    }

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P025004;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBizTask repayTask =
                RepayApplyBizTask.builder()
                        .bizType(Constant.REPAYENGINE_REPAYHANDLE_HEAVY_ASSET_VH3_0_1)
                        .bizSerial(repayContext.getBizSerial())
                        .repayTaskContext(repayContext)
                        .bizFlowClient(bizFlowClient)
                        .build();
        repayTask.run();
        return createSuccessProcessResult();
    }
}
