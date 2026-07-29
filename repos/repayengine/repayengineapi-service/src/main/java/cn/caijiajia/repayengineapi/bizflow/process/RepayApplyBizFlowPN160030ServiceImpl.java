package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.service.split.DeductBillSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @description: 拆扣款单
 * @author: wuqingwu
 * @create: 2024/09/23 10:00
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN160030)
public class RepayApplyBizFlowPN160030ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillSplitService deductBillSplitService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN160030;
    }

    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        List<DeductBill> deductBillList = deductBillSplitService.createDeductBill(repayContext.getRepayApply(),repayContext.getDeductInfoBo(),repayContext.getRepaymentBillList(),repayContext.getRepayOrderBoList());
        repayContext.setDeductBillList(deductBillList);
        return createSuccessProcessResult();
    }


}
