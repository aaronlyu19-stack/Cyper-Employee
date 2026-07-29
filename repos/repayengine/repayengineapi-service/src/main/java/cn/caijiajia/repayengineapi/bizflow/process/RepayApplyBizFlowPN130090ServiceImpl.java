package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 保存请求信息
 * @description: 保存请求信息
 * @author: wuqingwu
 * @create: 2024/09/11 18:35
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN130090)
public class RepayApplyBizFlowPN130090ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayApplyService repayApplyService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN130090;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        repayApplyService.insertRepay(repayContext.getRepayApply());
        return createSuccessProcessResult();
    }


}
