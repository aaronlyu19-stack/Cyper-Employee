package cn.caijiajia.repayengine.domain.context;

import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class SplitDeductBillContext extends RepayContext {

    /**
     * 基础还款单列表
     */
    private List<BaseRepaymentBill> baseRepaymentBillList;

    /**
     * 支付工具列表
     */
    private List<PayToolItem> payToolList;

    /**
     * 还款流水号
     */
    private String repayApplyNo;

    /**
     * 扩展信息
     */
    private Map<String, String> extInfoMap;

    /**
     * 还款类型 分期制 账期制
     */
    private RepayType repayType;

    /**
     * 还款单
     */
    private List<RepaymentBill> repaymentBillList;
}
