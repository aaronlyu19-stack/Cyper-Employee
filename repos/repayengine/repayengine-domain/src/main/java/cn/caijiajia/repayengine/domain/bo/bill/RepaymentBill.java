package cn.caijiajia.repayengine.domain.bo.bill;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import com.google.common.collect.Lists;
import lombok.Data;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2018/12/13
 */
@Data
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
     * 还款单金额
     */
    private int amount;

    /**
     * 当前还款单剩余应扣款金额
     */
    private int leftAmount;

    /**
     * 当前还款单待拆分扣款金额
     */
    private int payableAmount;

    /**
     * 支付项集合
     */
    private List<PayToolItem> payToolList;

    private List<DeductBill> deductBillList;

    private DeductBillExtInfo deductBillExtInfo;

    public DeductBillExtInfo fetchExtInfo() {
        if (deductBillExtInfo == null) {
            deductBillExtInfo = DeductBillExtInfo.deepClone(null);
        }
        return deductBillExtInfo;
    }

    public List<DeductBill> fetchDeductBillList() {
        if (deductBillList == null) {
            deductBillList = Lists.newArrayList();
        }
        return deductBillList;
    }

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

    /**
     * bill类型:代偿，本息担保费，正常的
     */
    private RepaymentBillType repaymentBillType;

    /**
     * 支付项集合
     */
    private List<PayToolItem> payItemList;

    /**
     * 还款项集合
     */
    private List<StagePlanItem> stagePlanItemList;
}
