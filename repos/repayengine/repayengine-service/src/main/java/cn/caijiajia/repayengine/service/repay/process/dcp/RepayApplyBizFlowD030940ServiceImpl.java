package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillSplitterDeprecated;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;

/**
 * payment限额拆单
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowD030940ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private DeductBillSplitterDeprecated deductBillSplitter;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_D030940;
    }

    @Override
    public void destroy() {
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "扣款限额拆单「D030940」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        for (BaseRepaymentBill baseRepaymentBill : repayContext.getBo().getRepaymentBillList()) {
            ByAmountRepaymentBill repaymentBill = (ByAmountRepaymentBill) baseRepaymentBill;
            List<BaseDeductBill> resolvedDeductBillList = Lists.newArrayList();
            for (BaseDeductBill deductBill : repaymentBill.getDeductBillList()) {
                resolvedDeductBillList.addAll(splitAmountForPaymentLimit(deductBill));
            }
            adjustDeductBillSeqNo(resolvedDeductBillList);
            repaymentBill.setDeductBillList(resolvedDeductBillList);
        }
    }

    private List<BaseDeductBill> splitAmountForPaymentLimit(BaseDeductBill deductBill) {
        List<BaseDeductBill> splitDeductBillList = deductBillSplitter.splitAmountForPaymentLimit(deductBill, deductBill.getPayToolItem());
        if (deductBill.getPayToolItem().getPayType() == PayType.DEBIT_CARD) {
            adjustDeductBillSeqNo(splitDeductBillList);
        }
        return splitDeductBillList;
    }

    private void adjustDeductBillSeqNo(List<BaseDeductBill> deductBillList) {
        int num = 1;
        deductBillList.sort(Comparator.comparingInt(BaseDeductBill::getDeductSeqNo));
        for (BaseDeductBill deductBill : deductBillList) {
            deductBill.setDeductSeqNo(num++);
        }
    }
}
