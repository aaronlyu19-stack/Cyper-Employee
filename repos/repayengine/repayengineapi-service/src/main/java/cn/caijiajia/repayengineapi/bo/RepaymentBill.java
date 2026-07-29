package cn.caijiajia.repayengineapi.bo;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import lombok.*;

import java.util.List;

/**
 * 还款单
 * @description: 还款单
 * @author: wuqingwu
 * @create: 2024/09/19 11:45
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepaymentBill {

    /**
     * 用户 ID
     */
    private String uid;

    /**
     * 还款申请号
     */
    private String repayApplyNo;

    /**
     * 还款单号
     */
    private String repaymentBillNo;

    /**
     * 还款单类型:byStagePlan,byAmount
     */
    private RepayType repayType;

    /**
     * bill类型:代偿，本息担保费，正常的
     */
    private RepaymentBillType repaymentBillType;

    /**
     * 还款金额
     */
    private Integer repayAmount;

    /**
     * 剩余扣款金额，初始等于repay_amount
     */
    private Integer leftDeductAmount;

    /**
     * 处理理状态:init，全部成功，失败，处理中，部分成功
     */
    private RepayStatus repayStatus;

    /**
     * 处理描述，如失败原因
     */
    private String statusDesc;

    /**
     * 资方
     */
    public String assetBank;

    /**
     * 资产包
     */
    public String assetId;
    /**
     * 还款单顺序号，默认1，按照还款模式拆单后递增
     */
    private Integer repaymentBillSeqNo;

    /**
     * 分期项集合
     */
    private List<RepayApplyStagePlanItem> repayStagePlanList;


    /**
     * 扩展信息
     */
    private DeductBillExtend deductBillExtend;

    /**
     * 扩展信息
     * @return 扩展信息
     */
    public DeductBillExtend fetchExtInfo() {
        if (deductBillExtend == null) {
            deductBillExtend = DeductBillExtend.deepClone(null);
        }
        return deductBillExtend;
    }

}
