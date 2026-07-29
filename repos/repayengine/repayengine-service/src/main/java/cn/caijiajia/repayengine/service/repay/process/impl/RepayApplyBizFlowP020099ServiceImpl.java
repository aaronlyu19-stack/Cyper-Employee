package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */
@Builder
@Getter
@Setter
@Slf4j
@Deprecated
public class RepayApplyBizFlowP020099ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P020099;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
