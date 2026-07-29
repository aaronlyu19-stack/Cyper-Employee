package cn.caijiajia.repayengine.domain.bill.repayment;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author shehong
 * @date 2018/11/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentBill {
    /**
     * uid
     */
    private String uid;

    /**
     * 申请编号
     */
    private String repayApplyNo;

    /**
     * 还款单编号
     */
    private String repaymentBillNo;

    /**
     * 还款单类型:byStagePlan,byAmount
     */
    private RepayType repayType;

    /**
     * 还款金额
     */
    private Integer repayAmount;

    /**
     * 剩余扣款金额，初始等于repay_amount
     */
    private Integer leftDeductAmount;

    /**
     * 是否要按顺序执行，保费要顺序执⾏
     */
    private Boolean repayBySeq;

    /**
     * 处理理状态:init，全部成功，失败，处理中，部分成功
     */
    private RepayStatus repayStatus;

    /**
     * 处理描述，如失败原因
     */
    private String statusDesc;

    private String operator;

    /**
     * bill类型:代偿，本息担保费，正常的
     */
    private RepaymentBillType repaymentBillType;

    /**
     * 支付项集合
     */
    private List<RepaymentPayItem> payItemList;

    /**
     * 还款项集合
     */
    private List<RepaymentStagePlanItem> stagePlanItemList;

}
