package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.util.RELog;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 还享花支付工具初始化
 * @author: wuqingwu
 * @create: 2021/08/16 11:31
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE030080ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030080;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            for (RepaymentBillHandleForDcp repaymentBillHandleForDcp : repayContext.getBo().getRepaymentBillHandleForDcpList()) {
                repaymentBillHandleForDcp.getRepayTrialPlanListComponent().setPaymentTypeList(payToolsHandler.refreshPayTools(repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getPaymentTypeList()));
            }
        } catch (Exception ce) {
            RE_LOG.warn(ce, "初始化支付工具「PE030080」异常");
            repayContext.setMessage(ce.getMessage());
            return createErrorProcessResult(ce.getMessage());
        }
        return createSuccessProcessResult();
    }
}
