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
 * PN160130 - 拆扣款单节点
 * 【小贷无担保迁移改造】新增流程节点
 * 根据请求中携带的扣款单信息(DeductBillReq)生成系统内部扣款单(DeductBill)
 * 处理逻辑：
 * 1. 调用DeductBillSplitService.createDeductBill方法
 * 2. 传入还款申请、请求中的扣款单列表、还款单列表
 * 3. 生成完整的内部扣款单对象，包含还款申请、还款单等关联信息
 * 4. 将生成的扣款单列表设置回上下文，供后续节点使用
 *
 * @author: wqw
 * @date: 2025/12/17 15:45
 */

@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN160130)
public class RepayApplyBizFlowPN160130ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillSplitService deductBillSplitService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN160130;
    }

    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        // 根据请求中的扣款单信息创建完整的内部扣款单对象
        // 关联还款申请、还款单等信息
        List<DeductBill> deductBillList = deductBillSplitService.createDeductBill(repayContext.getRepayApply(),repayContext.getDeductBillList(),repayContext.getRepaymentBillList());
        // 将生成的扣款单列表设置回上下文，供后续节点使用
        repayContext.setDeductBillList(deductBillList);
        return createSuccessProcessResult();
    }
}
