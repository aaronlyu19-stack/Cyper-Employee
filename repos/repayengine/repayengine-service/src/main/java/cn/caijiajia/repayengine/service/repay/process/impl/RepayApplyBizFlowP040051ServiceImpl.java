package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040051ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private Configs configs;

    @Autowired
    private ConfigFunctions functions;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040051;
    }

    @Override
    public void destroy() {

    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayContext repayContext = processContext.getRequestParam();
        if (repayContext instanceof RepayApplyContext) {
            List<BaseRepaymentBill> repaymentBillList = ((RepayApplyContext) repayContext).getBo().getRepaymentBillList();
            List<BaseRepaymentBill> billList = repaymentBillList.stream()
                    .filter(repaymentBill -> BooleanUtils.isFalse(repaymentBill.getSplitDeduct()))
                    .collect(Collectors.toList());
            BaseRepaymentBill repaymentBill = billList.isEmpty() ? null : billList.get(0);
            if (repaymentBill == null) {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAYMENT_FINISHED, Boolean.TRUE);
            } else {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAYMENT_FINISHED, Boolean.FALSE);
                ((RepayApplyContext) repayContext).getBo().setCurrentRepayemntBill(repaymentBill);
                BankEnum bank = repaymentBill.getAssetBank();

                // 支付方式无银行卡 payment一笔扣
                List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(((RepayApplyContext) repayContext).getBo().getPayToolItemList(), PayType.DEBIT_CARD);
                if (CollectionUtils.isEmpty(reservedPayToolList)) {
                    processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_CHANNEL, CommonConst.PAYMENT_ALL_DEDUCT); // payment 一笔扣
                }

                // payment 一笔扣 提前结清两笔扣
                if (repaymentBill.fetchExtInfo().getRepayChannel() != null && CommonConst.PAYMENT.equals(repaymentBill.fetchExtInfo().getRepayChannel())) {
                    boolean earlySettle = repaymentBill.fetchExtInfo().getOrderRepayTrialList().stream().anyMatch(item -> BooleanUtils.isTrue(item.getEarlySettle()));
                    if (functions.earlySettlePaymentSplitRepay(bank, configs) && BooleanUtils.isTrue(earlySettle)) {
                        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_CHANNEL, CommonConst.PAYMENT_SPLIT_DEDUCT); // payment 提前结清两笔扣
                    } else {
                        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_CHANNEL, CommonConst.PAYMENT_ALL_DEDUCT); // payment 一笔扣
                    }
                }

                // docking 一笔扣
                if (repaymentBill.fetchExtInfo().getRepayChannel() != null && CommonConst.DOCKING.equals(convertToPayChannel(repaymentBill.fetchExtInfo().getRepayChannel()).name())) {
                    if (functions.deductByDocking(bank, repaymentBill.fetchExtInfo().getAssetId()) || BooleanUtils.isTrue(repaymentBill.fetchExtInfo().getLightAsset())) {
                        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_CHANNEL, CommonConst.DOCKING_ALL_DEDUCT); // docking 一笔扣
                    } else if (functions.earlySettleDockingDeduct(bank)) {
                        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_CHANNEL, CommonConst.DOCKING_DEDUCT_PRINCIPAL_FEE_EARLYSETTLE); // docking payment 两笔扣，提前结清手续费docking扣
                    } else {
                        processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_CHANNEL, CommonConst.DOCKING_DEDUCT_PRINCIPAL_FEE); // docking payment 两笔扣，提前结清手续费payment扣
                    }
                }
            }
        }
    }

    private PayChannel convertToPayChannel(String repayChannel) {
        if (CommonConst.PAYMENT.equals(repayChannel)) {
            return PayChannel.PAYMENT;
        }
        return PayChannel.DOCKING;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
