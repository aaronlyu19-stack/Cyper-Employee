package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.client.FacadeBankGateWayClient;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @description: 支付工具初始化
 * @author: wuqingwu
 * @create: 2024/04/01 18:13
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130080)
public class RepayApplyBizFlowPE130080ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130080;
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
