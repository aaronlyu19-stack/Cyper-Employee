package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.BaseDeductBillHandler;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030900ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private BaseDeductBillHandler baseDeductBillHandler;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030900;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //根据还款单拆分扣款单，拆分结果与还款单挂钩
        baseDeductBillHandler.createByPayTools(repayContext.getBo().getRepaymentBillList(), null, repayContext.getBo().getPayToolItemList());

        repayContext.getBo().getRepaymentBillList().forEach(repaymentBill -> {
            repaymentBill.getDeductBillList().forEach(deductBill -> {
                        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
                        deductBill.setDeductBillExtInfo(deductBillExtInfo);
                        deductBill.fetchExtInfo().setRepayWay(repayContext.getBo().getRepayWay());
                        deductBill.fetchExtInfo().setRequestSource(repayContext.getBo().getRequestSource());
                        deductBill.setUid(repaymentBill.getUid());
                        deductBill.setDeductStatus(DeductStatus.INIT);
                        deductBill.setRealDeductAmount(0);
                        deductBill.setRepayApplyNo(repaymentBill.getRepayApplyNo());
                        deductBill.setPayType(deductBill.getPayToolItem().getPayType());
                        deductBill.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                        deductBill.setDeductBillNo(getDeductBillNoByPayType(deductBill));
                        deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
                        deductBill.setPayChannel(getPayChannelByPayType(deductBill.getPayToolItem().getPayType()));
                        deductBill.setDeductBillExtInfo(deductBill.fetchExtInfo());
                    }
            );
        });
        return createSuccessProcessResult();
    }


    private String getDeductBillNoByPayType(BaseDeductBill deductBill) {
        if (deductBill.getPayType() == PayType.WECHAT_PAY) {
            return deductBill.getPayToolItem().getPayInstrumentNo();
        } else if (deductBill.getPayType() == PayType.AO_OFFLINE_PAY) {
            return deductBill.getPayToolItem().getPayInstrumentNo();
        } else {
            return UUID.randomUUID().toString();
        }
    }

    public PayChannel getPayChannelByPayType(PayType payType) {
        switch (payType) {
            case DEBIT_CARD:
            case WECHAT_PAY:
                return PayChannel.PAYMENT;
            case OVER_PAY:
                return PayChannel.ACCOUNT_BALANCE;
            case COUPON_PAY:
            case DEDUCT_PAY:
                return PayChannel.COUPON;
            case TOUTIAO_PAY:
                return PayChannel.TOUTIAO;
            default:
                return PayChannel.SYSTEM;
        }
    }
}
