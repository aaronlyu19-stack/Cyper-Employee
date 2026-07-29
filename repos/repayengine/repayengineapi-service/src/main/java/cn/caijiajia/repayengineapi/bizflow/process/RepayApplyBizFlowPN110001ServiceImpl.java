package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repay.RepayCheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description: 参数校验
 * @author: wuqingwu
 * @create: 2024/09/11 18:35
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN110001)
public class RepayApplyBizFlowPN110001ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayCheckService repayCheckService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN110001;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        repayCheckService.repayAmountCheck(repayContext.getRepayApply());
        repayCheckService.repayDeductInfoCheck(repayContext.getDeductInfoBo());
        return createSuccessProcessResult();
    }

}
