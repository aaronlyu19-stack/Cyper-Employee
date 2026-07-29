package cn.caijiajia.repayengine.service.repay.persistence;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;

import java.util.List;


/**
 * @author liMingLiang
 * @date 2018/12/3
 */
public interface IRepayDataService {

    /**
     * deductBill还款成功，更新数据库
     *
     * @param deductBill
     * @return
     */
    RepayStatus repayDeductBillSuccessful(DeductBill deductBill);

    /**
     * 更新扣款结果，扣款进行中
     */
    RepayStatus updateForDeductPrecessing(DeductBill deductBill, int successAmount);

    /**
     * 更新扣款结果，扣款结束
     */
    RepayStatus updateForDeductTerminal(DeductBill deductBill);

    /**
     * deductBill还款成功，更新数据库
     *
     * @param deductBill
     * @return
     */
    RepayStatus repayDeductBillFailure(DeductBill deductBill);

    /**
     * 激活第一批DeductBill
     *
     * @param repayApplyNo
     */
    void updateForProcessing(String repayApplyNo);

    /**
     * 调用loan失败之后 置失败 DeductBill repayApply
     *
     * @param repayApplyNo
     */
    void updateForFailed(String repayApplyNo, String errorMsg);


    /**
     * repayApply是否拆分为多个DeductBill
     *
     * @param repayApplyNo
     * @return
     */
    boolean repayApplySplitMultiDeductBill(String repayApplyNo);

    /**
     * 判断 DeductBill 是否被拆分
     *
     * @param deductBillList
     * @return
     */
    boolean repayApplySplitMultiDeductBill(List<DeductBill> deductBillList);


    RepayStatus repayDeductBillAborted(DeductBill deductBill);

    void batchSaveNew(List<RepaymentBill> repaymentBills);
}
