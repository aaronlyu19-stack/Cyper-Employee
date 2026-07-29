package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.integration.LoanCoreClientService;
import cn.caijiajia.repayengineapi.integration.bo.IncomeOrderDetail;
import cn.caijiajia.repayengineapi.integration.bo.RepayIncomeDetail;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 获取客账入账明细
 * @description: 获取客账入账明细
 * @author: wuqingwu
 * @create: 2024/09/23 11:19
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170050)
public class RepayApplyBizFlowPN170050ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private LoanCoreClientService loanCoreClientService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170050;
    }

    
    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        RepayApply repayApply = repayContext.getRepayApply();
        //还款状态
        if(!repayApply.getRepayStatus().isSuccess() && !repayApply.getRepayStatus().isPartSuccess()){
            return createSuccessProcessResult();
        }
        //灰度内
        if(Boolean.TRUE.equals(repayContext.getDeductGrayTag())){
            List<IncomeOrderDetail> incomeDetailList = loanCoreClientService.getIncomeDetail(repayApply.getUid(),repayApply.getRepayApplyNo(),repayContext.getRepayOrderBoList());
            repayContext.setIncomeDetailList(incomeDetailList);
            return createSuccessProcessResult();
        }
        //灰度外
        List<RepayIncomeDetail> incomeDetailList = loanCoreClientService.getIncomeDetail(repayApply.getUid(),repayApply.getRepayApplyNo());
        repayContext.setRepayIncomeDetailList(incomeDetailList);
        return createSuccessProcessResult();
    }

}
