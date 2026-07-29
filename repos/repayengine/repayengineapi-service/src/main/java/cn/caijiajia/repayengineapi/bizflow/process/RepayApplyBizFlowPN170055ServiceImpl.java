package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 入账后更新订单信息
 * @description: 入账后更新订单信息
 * @author: wuqingwu
 * @create: 2024/09/23 11:19
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170055)
public class RepayApplyBizFlowPN170055ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private LoanCoreClientService loanCoreClientService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170055;
    }

    
    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        List<RepayOrderBo> repayOrderBoList = loanCoreClientService.getStageOrderAndCheck(repayContext.getRepayApply());
        repayContext.setRepayOrderBoList(repayOrderBoList);
        return createSuccessProcessResult();
    }


}
