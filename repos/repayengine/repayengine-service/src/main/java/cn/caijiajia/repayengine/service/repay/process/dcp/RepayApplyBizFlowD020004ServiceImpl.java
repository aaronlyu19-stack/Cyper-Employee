package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2021/1/7 18:52
 **/
@Builder
@Getter
@Setter
@Slf4j
public class RepayApplyBizFlowD020004ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D020004;
    }

    @Override
    public void destroy() {

    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
