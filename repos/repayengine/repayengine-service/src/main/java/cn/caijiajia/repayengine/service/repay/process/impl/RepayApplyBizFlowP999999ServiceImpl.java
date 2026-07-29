package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * 统一收尾节点
 *
 * @author lujie
 * 2019-08-02 15:35
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP999999ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P999999;
    }

    @Override
    public void destroy() {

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
