package cn.caijiajia.loancore.function.fee.split;

import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.function.fee.split.impl.*;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import com.google.common.collect.Maps;

import java.util.Map;

/**
 * 金额拆分工厂类
 *
 * @author zfl
 * @date 2025/6/15 09:50
 */
public class AmountSplitFactory {

    public static final Map<AmountSplitType, IAmountSplit> AMOUNT_SPLIT_MAP = Maps.newHashMap();

    static {
        OrigAmountSplitImpl origAmountSplit = new OrigAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(origAmountSplit.getAmountType(), origAmountSplit);
        CouponAmountSplitImpl couponAmountSplit = new CouponAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(couponAmountSplit.getAmountType(), couponAmountSplit);
        AdjustAmountSplitImpl adjustAmountSplit = new AdjustAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(adjustAmountSplit.getAmountType(), adjustAmountSplit);
        SchdtAmountSplitImpl schdtAmountSplit = new SchdtAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(schdtAmountSplit.getAmountType(), schdtAmountSplit);
        PaidAmountSplitImpl paidAmountSplit = new PaidAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(paidAmountSplit.getAmountType(), paidAmountSplit);
        UnPaidAmountSplitImpl unPaidAmountSplit = new UnPaidAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(unPaidAmountSplit.getAmountType(), unPaidAmountSplit);
        RefundAmountSplitImpl refundAmountSplit = new RefundAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(refundAmountSplit.getAmountType(), refundAmountSplit);
        RefundedAmountSplitImpl refundedAmountSplit = new RefundedAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(refundedAmountSplit.getAmountType(), refundedAmountSplit);
        CompensateRefundAmountSplitImpl compensateRefundAmountSplit = new CompensateRefundAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(compensateRefundAmountSplit.getAmountType(), compensateRefundAmountSplit);
        SchdRebateAmountSplitImpl schdRebateAmountSplit = new SchdRebateAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(schdRebateAmountSplit.getAmountType(), schdRebateAmountSplit);
        RebateAmountSplitImpl rebateAmountSplit = new RebateAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(rebateAmountSplit.getAmountType(), rebateAmountSplit);
        OriRebateAmountSplitImpl oriRebateAmountSplit = new OriRebateAmountSplitImpl();
        AMOUNT_SPLIT_MAP.put(oriRebateAmountSplit.getAmountType(), oriRebateAmountSplit);
    }

    /**
     * 获取金额拆分器
     *
     * @param componentAmountType 金额类型
     * @return IAmountSplit
     */
    public static IAmountSplit getAmountSplit(AmountSplitType componentAmountType) {
        IAmountSplit amountSplit = AMOUNT_SPLIT_MAP.get(componentAmountType);
        ExceptionUtils.checkArgument(amountSplit != null, "amountSplit is null");
        return amountSplit;
    }
}
