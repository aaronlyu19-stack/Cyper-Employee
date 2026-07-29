package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.integration.RiskActClientService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 恢复额度
 * @description: 恢复额度
 * @author: wuqingwu
 * @create: 2024/09/23 11:19
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170060)
public class RepayApplyBizFlowPN170060ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RiskActClientService riskActClientService;
    @Autowired
    private RepayApplyService repayApplyService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170060;
    }

    
    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        RepayApply repayApply = repayApplyService.getByBizSerial(repayContext.getBizSerial(),false);
        //还款状态
        if(!repayApply.getRepayStatus().isSuccess() && !repayApply.getRepayStatus().isPartSuccess()){
            return createSuccessProcessResult();
        }
        //灰度内
        if(Boolean.TRUE.equals(repayContext.getDeductGrayTag())){
            riskActClientService.adjustRiskLimit(repayContext.getRepayApply(),repayContext.getIncomeDetailList(),repayContext.getRepayOrderBoList());
            return createSuccessProcessResult();
        }
        //灰度外
        riskActClientService.adjustLimit(repayContext.getRepayApply(),repayContext.getRepayIncomeDetailList(),repayContext.getRepayOrderBoList());
        return createSuccessProcessResult();
    }


}
