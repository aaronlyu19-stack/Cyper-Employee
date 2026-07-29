package cn.caijiajia.repayengine.service.deduct.util;

import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;

import java.util.Comparator;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/12/30
 */
public class DeductBillUtils {

    private DeductBillUtils() {
    }

    /**
     * 为保证扣款单顺序一致性，对扣款单重排序。使扣款顺序、入账试算顺序、入账顺序一致
     */
    public static void arrangeDeductSeqNo(List<? extends BaseDeductBill> deductBillList) {
        int adder = 1;
        deductBillList.sort(Comparator.comparingInt(BaseDeductBill::getDeductSeqNo).thenComparing(BaseDeductBill::getDeductBillNo));
        for (BaseDeductBill deductBill : deductBillList) {
            deductBill.setDeductSeqNo(adder++);
        }
    }
}
