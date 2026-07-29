package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070010ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private DeductService deductService;
    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070010;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayApplyContext) {

            List<BaseDeductBill> deductBillList = deductBillService.getDeductBillList(((RepayApplyContext) repayContext).getBo().getRepayApplyNo(), null);
            List<BaseDeductBill> unDeductBillList = Lists.newArrayList();
            if (RepayCategory.isBill(((RepayApplyContext) repayContext).getBo().getRepayCategory())) {
                unDeductBillList.addAll(deductBillList.stream()
                        .filter(deductBill -> DeductStatus.INIT.equals(deductBill.getDeductStatus()))
                        .filter(deductBill -> !PayType.COUPON_PAY.equals(deductBill.getPayType()))
                        .filter(deductBill -> !PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                        .sorted(Comparator.comparingInt(BaseDeductBill::getDeductSeqNo))
                        .collect(Collectors.toList()));
            } else {
                unDeductBillList.addAll(deductBillList.stream()
                        .filter(deductBill -> DeductStatus.PRE_DEDUCT.equals(deductBill.getDeductStatus()))
                        .filter(deductBill -> !PayType.COUPON_PAY.equals(deductBill.getPayType()))
                        .filter(deductBill -> !PayType.DEDUCT_PAY.equals(deductBill.getPayType()))
                        .sorted(Comparator.comparingInt(BaseDeductBill::getDeductSeqNo))
                        .collect(Collectors.toList()));
            }

            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, unDeductBillList.isEmpty());
            String currentDeductBillNo = unDeductBillList.isEmpty() ? null : unDeductBillList.get(0).getDeductBillNo();
            ((RepayApplyContext) repayContext).getBo().setCurrentDeductBillNo(currentDeductBillNo);
            if (StringUtils.isNotEmpty(currentDeductBillNo)) {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE, unDeductBillList.get(0).getDeductBillType().name());
            } else {
                processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_CURRENT_DEDUCT_BILL_TYPE);
            }

        }

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
