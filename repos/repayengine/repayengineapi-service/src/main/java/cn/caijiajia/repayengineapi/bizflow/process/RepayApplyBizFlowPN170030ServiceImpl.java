package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.service.split.IncomeBillSplitService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 生成入账单
 * @description: 生成入账单
 * @author: wuqingwu
 * @create: 2024/09/23 11:19
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170030)
public class RepayApplyBizFlowPN170030ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private IncomeBillSplitService incomeBillSplitService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170030;
    }

    
    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBizSerial());

        if(deductBillList.stream().noneMatch(deductBill -> DeductStatus.DEDUCT_SUCCESS == deductBill.getDeductStatus())){
            return createSuccessProcessResult();
        }
        incomeBillSplitService.createIncomeBillAndSave(repayContext.getRepaymentBillList().get(0),repayContext.getRepayTrialRespBoList());

        return createSuccessProcessResult();
    }


}
