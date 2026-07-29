package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.service.deduct.DeductCommonService;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 查询扣款结果
 *
 * @author: wuqingwu
 * @create: 2025/05/29 11:29
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170025)
public class RepayApplyBizFlowPN170025ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private DeductCommonService deductCommonService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170025;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        //查询扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBizSerial());
        if(CollectionUtils.isEmpty(deductBillList) || deductBillList.stream().noneMatch(item -> item.getDeductStatus().isDeductUnFinished())){
            return createSuccessProcessResult();
        }
        List<DeductBill> deductingBills = deductBillList.stream().filter(item -> item.getDeductStatus().isDeductUnFinished()).collect(Collectors.toList());

        //查询扣款结果
        deductingBills.forEach(deductBill -> {
            deductCommonService.doQueryDeductResult(deductBill);
        });

        if(deductingBills.stream().anyMatch(item -> item.getDeductStatus().isDeductUnFinished())){
            return createPausedProcessResult("等待下次查询扣款结果");
        }
        return createSuccessProcessResult();
    }
}
