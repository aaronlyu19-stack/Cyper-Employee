package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillSplitter;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @description: 限额拆单
 * @author: wuqingwu
 * @create: 2024/05/16 10:37
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160050V1)
public class RepayApplyBizFlowPH160050V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private DeductBillSplitter deductBillSplitter;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {
    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160050V1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        Optional<PayToolItem> payToolItemOpt = calcDebitCardItem(repayApplyBo.getPayToolItemList());
        if (!payToolItemOpt.isPresent()) {
            adjustDeductBillSeqNo(repayApplyBo.getCurrentDeductBillList());
            return createSuccessProcessResult();
        }
        try {
            dealProcess(repayApplyBo, payToolItemOpt.get());
        } catch (Exception e) {
            RE_LOG.warn(e, "payment限额拆单「PH160050」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyBo repayApplyBo, PayToolItem payToolItem) {
        List<DeductBill> originDeductBillList = repayApplyBo.getCurrentDeductBillList();
        List<DeductBill> resolvedDeductBillList = Lists.newArrayList();
        for (DeductBill deductBill : originDeductBillList) {
            if(deductBill.getPayChannel().isPayment()){
                resolvedDeductBillList.addAll(deductBillSplitter.splitAmountForPaymentLimit(deductBill, payToolItem));
            } else {
                resolvedDeductBillList.add(deductBill);
            }
        }
        adjustDeductBillSeqNo(resolvedDeductBillList);
        repayApplyBo.setCurrentDeductBillList(resolvedDeductBillList);
    }

    private Optional<PayToolItem> calcDebitCardItem(List<PayToolItem> payToolItemList) {
        return payToolItemList.stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
    }

    private void adjustDeductBillSeqNo(List<DeductBill> deductBillList) {
        int num = 1;
        deductBillList.sort(Comparator.comparingInt(DeductBill::getDeductSeqNo));
        for (DeductBill deductBill : deductBillList) {
            deductBill.setDeductSeqNo(num++);
        }
    }
}
