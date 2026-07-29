package cn.caijiajia.repayengine.service.impl.repay.bill.bo;

import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import lombok.Data;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/12/14
 */
@Data
public class DbBatch {
    private List<RepaymentBill> repaymentBillList;
    private List<DeductBill> deductBillList;
    private RepayApply repayApply;
}
