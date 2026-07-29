package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 还款扣款前置事件
 * @author: wuqingwu
 * @create: 2021/08/16 17:56
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowPE070011ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE070011;
    }

    @Override
    public void destroy() {
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBo().getRepayApplyNo());
        List<DeductBill> unDeductBillList = Lists.newArrayList();
        unDeductBillList.addAll(deductBillList.stream()
                .filter(deductBill -> DeductStatus.INIT == deductBill.getDeductStatus())
                .sorted(Comparator.comparingInt(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList()));

        if (CollectionUtils.isNotEmpty(unDeductBillList)) {
            DeductBill selectedDeductBill = unDeductBillList.get(0);
            String currentDeductBillNo = selectedDeductBill.getDeductBillNo();

            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, false);
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE, selectedDeductBill.getDeductBillType().name());
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_THREE_PARTY_SPLIT_ACCOUNT, selectedDeductBill.fetchExtInfo().getMultiShare());
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_PAYMENT_DEDUCT_FOR_FAILED, selectedDeductBill.fetchExtInfo().getPaymentDeductForFailed());
            repayContext.getBo().setCurrentDeductBillNo(currentDeductBillNo);

            deductBillService.updateStatus(currentDeductBillNo, DeductStatus.PRE_DEDUCT, DeductStatus.PRE_DEDUCT.getCaption(), CommonConst.REPAY_ENGINE);

        } else {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, true);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_THREE_PARTY_SPLIT_ACCOUNT);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_PAYMENT_DEDUCT_FOR_FAILED);
            repayContext.getBo().setCurrentDeductBillNo(null);
            //DCP提前还当前添加灰度流程参数
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN, repayContext.getDcpEarlyRepayCurrPlanFlag());
        }
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
