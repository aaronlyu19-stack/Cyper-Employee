package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.repay.impl.RepayDeductFailMsgService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 扣款失败话术策略入参
 *
 * @author: wuqingwu
 * @create: 2024/11/06 16:52
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PC170201)
public class RepayApplyBizFlowPC170201ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayDeductFailMsgService repayDeductFailMsgService;

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PC170201;
    }



    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    /**
     * 扣款失败话术策略入参
     * @param processContext 流程参数对象
     */
    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        repayDeductFailMsgService.deductFailMsgInput(processContext);
    }


    /**
     * 流程处理
     * @param repayContext 上下文参数
     * @return 处理结果
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
