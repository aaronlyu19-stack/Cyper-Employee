package cn.caijiajia.repayengine.service.deduct;

import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;

/**
 * @author liMingLiang
 * @date 2018/12/17
 */
public interface DeductService {
    /**
     * 执行扣款任务
     *
     * @param deductBill
     */
    void doDeducting(BaseDeductBill deductBill);

    /**
     * 查询扣款结果
     *
     * @param deductBill
     */
    void doQueryDeductResult(BaseDeductBill deductBill);

    void doMutilOrderDeduct(BaseDeductBill currentDeductBill, RepaymentBillHandleForDcp repaymentBillHandleForDcp);
}
