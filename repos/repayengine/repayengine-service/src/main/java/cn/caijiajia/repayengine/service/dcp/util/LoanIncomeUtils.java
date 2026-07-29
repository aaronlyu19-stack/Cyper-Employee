package cn.caijiajia.repayengine.service.dcp.util;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/10/27
 */
public class LoanIncomeUtils {

    private LoanIncomeUtils() {
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     */
    public static List<DeductBill> fetchDeductSuccessBill(List<DeductBill> deductBillList) {
        return deductBillList.stream().filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                //.filter(item -> !PayType.isCouponPay(item.getPayType()))
                //.filter(item -> !PayType.isDeductPay(item.getPayType()))
                // 扣款顺序，重要
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo)).collect(Collectors.toList());
    }

    /**
     * 从扣款单列表中当前需要入账的扣款单（非优惠券/折扣券类型）
     *
     * @param deductBillList 扣款单列表
     */
    public static List<BaseDeductBill> fetchBaseDeductSuccessBill(List<BaseDeductBill> deductBillList) {
        return deductBillList.stream().filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .filter(item -> !PayType.isCouponPay(item.getPayType()))
                .filter(item -> !PayType.isDeductPay(item.getPayType()))
                // 扣款顺序，重要
                .sorted(Comparator.comparing(BaseDeductBill::getDeductSeqNo)).collect(Collectors.toList());
    }

}
