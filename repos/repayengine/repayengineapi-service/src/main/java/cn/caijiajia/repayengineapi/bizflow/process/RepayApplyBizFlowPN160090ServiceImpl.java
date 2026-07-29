package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @description: 保存扣款单
 * @author: wuqingwu
 * @create: 2024/09/23 11:05
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN160090)
public class RepayApplyBizFlowPN160090ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillService deductBillService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN160090;
    }



    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        deductBillService.batchSave(repayContext.getDeductBillList());
        return createSuccessProcessResult();
    }

}
