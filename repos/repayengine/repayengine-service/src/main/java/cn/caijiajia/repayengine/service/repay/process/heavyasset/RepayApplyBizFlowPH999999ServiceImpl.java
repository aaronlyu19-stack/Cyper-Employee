package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 结束收尾节点
 * @author: wuqingwu
 * @create: 2023/09/08 14:00
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH999999)
public class RepayApplyBizFlowPH999999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH999999;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
    @Override
    public void refreshProcessContext(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext !=null && repayContext instanceof RepayApplyContext) {
            ((RepayApplyContext)processContext.getRequestParam()).setBo(null);
            ((RepayApplyContext)processContext.getRequestParam()).setReq(null);
            ((RepayApplyContext)processContext.getRequestParam()).setResp(null);
            ((RepayApplyContext)processContext.getRequestParam()).setStageOrderContextMap(null);
            ((RepayApplyContext)processContext.getRequestParam()).setStageOrderWrapperList(null);
        }
    }
}
