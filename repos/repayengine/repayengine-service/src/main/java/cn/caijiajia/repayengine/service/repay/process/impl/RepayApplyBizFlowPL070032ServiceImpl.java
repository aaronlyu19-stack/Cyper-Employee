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
 * 扣款后置处理
 *
 * @author: wuqingwu
 * @create: 2024/11/06 15:07
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070032)
public class RepayApplyBizFlowPL070032ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private RepayDeductFailMsgService repayDeductFailMsgService;

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PL070032;
    }



    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    /**
     * 初始化流程控制参数
     * @param processContext 流程参数对象
     */
    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        repayDeductFailMsgService.checkGrayHengine(processContext);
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
