package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.service.repay.RepayIncomeService;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * PN170136 - 模拟客账入账节点
 * 【小贷无担保迁移改造】新增流程节点
 * 无担保场景下，数禾侧已完成扣款，此节点模拟客账入账过程：
 * 1. 查询该还款申请下的所有扣款单
 * 2. 过滤出扣款已完成的扣款单（扣款状态为DEDUCT_SUCCESS）
 * 3. 批量更新这些扣款单的记账状态为RECORD_SUCCESS
 *
 * 注意：与有担保场景的PN170036不同，此节点不执行实际的客账入账操作，
 * 只是将数禾侧已完成的扣款标记为记账成功
 *
 * @author: wqw
 * @date: 2025/12/17 17:13
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170136)
public class RepayApplyBizFlowPN170136ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillService deductBillService;
    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170136;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        // 查询该还款申请下的所有扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getRepayApply().getRepayApplyNo());
        // 过滤出扣款已完成的扣款单（扣款状态为DEDUCT_SUCCESS）
        List<DeductBill> deductFinishedList = deductBillList.stream().filter(item -> item.getDeductStatus().isDeductFinished()).collect(Collectors.toList());
        // 如果没有已完成的扣款单，直接返回成功
        if(CollectionUtils.isEmpty(deductFinishedList)){
            return createSuccessProcessResult();
        }
        // 批量更新扣款单的记账状态为RECORD_SUCCESS
        // 注意：这里只是标记记账成功，不执行实际的客账入账操作，因为数禾侧已经完成扣款
        deductBillService.batchUpdateRecordStatus(deductFinishedList,DeductStatus.RECORD_SUCCESS);
        return createSuccessProcessResult();
    }

}
