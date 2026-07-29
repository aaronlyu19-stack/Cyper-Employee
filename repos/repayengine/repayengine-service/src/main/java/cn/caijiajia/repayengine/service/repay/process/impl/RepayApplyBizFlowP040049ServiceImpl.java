package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.*;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * 重资产还款预拆单
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040049ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040049;
    }

    @Override
    public void destroy() {

    }

    /**
     * 根据还款方式生成扣款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
        try {
            repaymentBillList.forEach(repaymentBill -> {
                repaymentBill.setSplitDeduct(Boolean.FALSE);
                repaymentBill.setUnSplitAmount(repaymentBill.getRepayAmount());
                splitDeductBillByPayTools(repaymentBill, payToolItemList);
                repaymentBill.getDeductBillList().forEach(deductBill -> {
                            DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
                            deductBill.setDeductBillExtInfo(deductBillExtInfo);
                            deductBill.fetchExtInfo().setRepayWay(repayContext.getBo().getRepayWay());
                            deductBill.fetchExtInfo().setRequestSource(repayContext.getBo().getRequestSource());
                            deductBill.setUid(repaymentBill.getUid());
                            deductBill.setDeductStatus(DeductStatus.INIT);
                            deductBill.setAssetBank(repaymentBill.getAssetBank());
                            deductBill.setRealDeductAmount(0);
                            deductBill.setRepayApplyNo(repaymentBill.getRepayApplyNo());
                            deductBill.setPayType(deductBill.getPayToolItem().getPayType());
                            deductBill.setRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                            deductBill.setDeductBillNo(getDeductBillNoByPayType(deductBill));
                            deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
                            deductBill.setPayChannel(getPayChannelByPayType(deductBill.getPayToolItem().getPayType(), deductBillExtInfo));
                        }
                );
            });
        } catch (Exception e) {
            return createPausedProcessResult(e.getMessage());
        }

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

    private PayChannel getPayChannelByPayType(PayType payType, DeductBillExtInfo deductBillExtInfo) {
        switch (payType) {
            case WECHAT_PAY:
            case ALIPAY_API:
            case ALIPAY_SDK:
            case AO_OFFLINE_PAY:
                return PayChannel.PAYMENT;
            case OVER_PAY:
                return PayChannel.ACCOUNT_BALANCE;
            case COUPON_PAY:
            case DEDUCT_PAY:
                return PayChannel.COUPON;
            case DEBIT_CARD:
            case FUND_OFFLINE_PAY:
                return convertToPayChannel(deductBillExtInfo.getRepayChannel());
            case TOUTIAO_PAY:
                return PayChannel.TOUTIAO;
            case SYSTEM_PAY:
                return PayChannel.SYSTEM;
            default:
                return PayChannel.SYSTEM;
        }
    }

    private PayChannel convertToPayChannel(String repayChannel) {
        if ("PAYMENT".equals(repayChannel)) {
            return PayChannel.PAYMENT;
        }
        return PayChannel.DOCKING;
    }

    /**
     * 通过非兜底支付工具拆分扣款单
     *
     * @param repaymentBill 还款单
     * @param payToolList   支持的支付工具列表
     * @
     */
    private void splitDeductBillByPayTools(BaseRepaymentBill repaymentBill,
                                           List<PayToolItem> payToolList) {
        for (PayToolItem payToolItem : payToolList) {
            //当前支付工具可支付金额为 0，或者还款单剩余应扣款金额为 0
            if (payToolItem.getLimitedAmount() == 0 || repaymentBill.getUnSplitAmount() == 0) {
                continue;
            }
            //支付工具可支付金额充足,可一次性支付全部应支付金额
            if (payToolItem.getLimitedAmount() >= repaymentBill.getUnSplitAmount()) {
                repaymentBill.fetchExtInfos().add(buildByPayTool(Objects.requireNonNull(getPayTool(payToolItem, repaymentBill.getUnSplitAmount()))));
                repaymentBill.setSplitAmount(repaymentBill.getSplitAmount() + repaymentBill.getUnSplitAmount());
                repaymentBill.setUnSplitAmount(0);
            } else {
                repaymentBill.fetchExtInfos().add(buildByPayTool(Objects.requireNonNull(getPayTool(payToolItem, repaymentBill.getUnSplitAmount()))));
                repaymentBill.setSplitAmount(repaymentBill.getSplitAmount() + payToolItem.getLimitedAmount());
                repaymentBill.setUnSplitAmount(repaymentBill.getUnSplitAmount() - payToolItem.getLimitedAmount());
            }
        }
    }

    private PayToolItem getPayTool(PayToolItem payToolItem, int amount) {
        PayType payType = payToolItem.getPayType();
        switch (payType) {
            case DEBIT_CARD:
                return DebitCardPayTool.builder()
                        .bankName(payToolItem.getBankName())
                        .payType(payType)
                        .cardNo(payToolItem.getPayToolNo())
                        .payInstrumentNo(payToolItem.getPayToolNo())
                        .limitedAmount(amount)
                        .payableAmount(amount)
                        .payedAmount(0)
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build();
            case COUPON_PAY:
                return CouponPayTool.builder()
                        .payType(payType)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .limitedAmount(amount)
                        .payableAmount(amount)
                        .payedAmount(0)
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build();
            case DEDUCT_PAY:
                return DeductPayTool.builder()
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build().buildPayTool(amount);
            case WECHAT_PAY:
                return WeChatPayTool
                        .builder()
                        .payType(payToolItem.getPayType())
                        .limitedAmount(amount)
                        .payedAmount(0)
                        .payableAmount(amount)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build();
            case ALIPAY_SDK:
                return AliPaySDKTool
                        .builder()
                        .uid(payToolItem.getUid())
                        .payType(payType)
                        .limitedAmount(amount)
                        .payedAmount(0)
                        .payableAmount(amount)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .build();
            case ALIPAY_API:
                return AliPayAPITool
                        .builder()
                        .uid(payToolItem.getUid())
                        .payType(payType)
                        .limitedAmount(amount)
                        .payedAmount(0)
                        .payableAmount(amount)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .build();
            case AO_OFFLINE_PAY:
                return AoOfflinePayTool
                        .builder()
                        .payType(payType)
                        .limitedAmount(amount)
                        .payedAmount(0)
                        .payableAmount(amount)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build();
            case FUND_OFFLINE_PAY:
                return FundOfflinePayTool
                        .builder()
                        .payType(payType)
                        .limitedAmount(amount)
                        .payedAmount(0)
                        .payableAmount(amount)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build();
            case OVER_PAY:
            case BALANCE_PAY:
                return OverPayTool.builder()
                        .payType(payType)
                        .payableAmount(amount)
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .limitedAmount(amount)
                        .payedAmount(0)
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build();
            case TOUTIAO_PAY:
                return OuterPayTool.builder().payInstrumentNo(payToolItem.getPayInstrumentNo()).build().buildPayTool(amount);
            default:
                return null;
        }
    }

    /**
     * 根据支付工具构造扣款单,涉及支付工具中payInstrumentNo的转换(如 cardId->cardNo,
     * accountId->accountNo,bizSerial->bizSerial)
     **/
    private BaseDeductBill buildByPayTool(PayToolItem payToolItem) {
        return BaseDeductBill.builder()
                .deductBillType(DeductBillType.NORMAL)
                .deductAmount(payToolItem.getLimitedAmount())
                .deductSeqNo(payToolsHandler.getPayToolPriority(payToolItem.getPayType()))
                .operator(CommonConst.REPAY_ENGINE)
                .payToolItem(PayToolItem.builder()
                        .payType(payToolItem.getPayType())
                        .payInstrumentNo(payToolItem.getPayInstrumentNo())
                        .bankName(payToolItem.getBankName())
                        .payedAmount(payToolItem.getPayedAmount())
                        .payableAmount(payToolItem.getPayableAmount())
                        .limitedAmount(payToolItem.getLimitedAmount())
                        .extInfoMap(payToolItem.getExtInfoMap())
                        .build())
                .build();
    }

}
