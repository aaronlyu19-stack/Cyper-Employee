package cn.caijiajia.repayengine.service.repay.bo.bill.base;

import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.repaytool.IPayTool;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;


/**
 * @author liMingLiang
 * @date 2018/12/13
 */
@Deprecated
@Data
public class BaseRepaymentBill {

    /**
     * uid
     */
    private String uid;

    /**
     * repayApplyNo
     */
    private String repayApplyNo;

    /**
     * repaymentBillNo
     */
    private String repaymentBillNo;

    /**
     * 金额
     */
    private int amount;

    /**
     * 支付项集合
     */
    private List<IPayTool> payToolList;


    private List<BaseDeductBill> deductBillList;

    private DeductBillExtInfo deductBillExtInfo;

    public DeductBillExtInfo fetchExtInfo() {
        if (deductBillExtInfo == null) {
            deductBillExtInfo = DeductBillExtInfo.deepClone(null);
        }
        return deductBillExtInfo;
    }

    public List<BaseDeductBill> fetchDeductBillList() {
        if (deductBillList == null) {
            deductBillList = Lists.newArrayList();
        }
        return deductBillList;
    }
}
