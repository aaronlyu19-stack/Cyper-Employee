package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;

/**
 * @description: 拆扣款单前置
 * @author: wuqingwu
 * @create: 2024/04/09 11:06
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170010)
public class RepayApplyBizFlowPE170010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170010;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyReq.PayTool payToolItem = repayApplyContext.getReq().getPayToolList().stream().filter(item -> item.getPayType() == PayType.ALIPAY_SDK || item.getPayType() == PayType.WECHAT_PAY).findAny().orElse(repayApplyContext.getReq().getPayToolList().get(0));
        processContext.getFacts().put(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE,payToolItem.getPayType().name());
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();

    }
}
