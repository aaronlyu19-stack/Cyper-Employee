package cn.caijiajia.accountingoperation.common.constants;


import cn.caijiajia.accountingoperation.common.bo.CodeName;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Getter
public enum RefundChargeUpFirstReasonType {
    REFUND_NORMAL("正常退款", Lists.newArrayList(RefundChargeUpSecondReasonType.REFUND_NORMAL_OVER_FLOW, RefundChargeUpSecondReasonType.REFUND_NORMAL_LIGHT_ASSET)),
    REFUND_ABNORMAL("异常退款", Lists.newArrayList(RefundChargeUpSecondReasonType.REFUND_ABNORMAL_ONLINE, RefundChargeUpSecondReasonType.REFUND_ABNORMAL_VIP,
            RefundChargeUpSecondReasonType.REFUND_ABNORMAL_RIGHTS,RefundChargeUpSecondReasonType.REFUND_ABNORMAL_USER_CLOSED,
            RefundChargeUpSecondReasonType.REFUND_ABNORMAL_OTHER)),
    REFUND_ABNORMAL_INCREMENT("增值业务异常退款",Lists.newArrayList(RefundChargeUpSecondReasonType.REFUND_ABNORMAL_ONLINE_INCREMENT)),

    REFUND_COMPENSATION("补偿退款",Lists.newArrayList(RefundChargeUpSecondReasonType.REFUND_COMPENSATION_EARLY,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_OTHER, RefundChargeUpSecondReasonType.REFUND_COMPENSATION_TESTER,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_IRR_EARLY, RefundChargeUpSecondReasonType.REFUND_COMPENSATION_WARRANTY,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_HIGH_INTEREST, RefundChargeUpSecondReasonType.REFUND_COMPENSATION_FUND_ACCOUNT_RULE_LIMIT,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_SHUSANG_DIRECT_SELL, RefundChargeUpSecondReasonType.REFUND_COMPENSATION_MARKET,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_Z_FRAUD, RefundChargeUpSecondReasonType.REFUND_COMPENSATION_LATE_FEE,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_INTEREST, RefundChargeUpSecondReasonType.REFUND_COMPENSATION_SYS_ERR,
            RefundChargeUpSecondReasonType.REFUND_COMPENSATION_U_CONSULT
    )),
    REFUND_REMITTANCE("提前结清返现重汇",Lists.newArrayList(RefundChargeUpSecondReasonType.REFUND_TICKET_REBATE)),
    MANUAL_RECOUP_REFUND_REBATE("优惠返现重汇",Lists.newArrayList(RefundChargeUpSecondReasonType.MANUAL_RECOUP_REFUND_REBATE)),
    ;
    private String desc;
    private List<RefundChargeUpSecondReasonType> subs;

    public static List<RefundChargeUpFirstReasonType> SINGLE_BATCH_TYPES
            = Lists.newArrayList(RefundChargeUpFirstReasonType.REFUND_NORMAL,RefundChargeUpFirstReasonType.REFUND_ABNORMAL);
    public static List<RefundChargeUpFirstReasonType> COMPENSATION_TYPES
            = Lists.newArrayList(RefundChargeUpFirstReasonType.REFUND_COMPENSATION,
            RefundChargeUpFirstReasonType.REFUND_REMITTANCE,
            RefundChargeUpFirstReasonType.MANUAL_RECOUP_REFUND_REBATE
            );

    public static List<CodeName> toCodeName(List<RefundChargeUpFirstReasonType> types) {
        return types.stream().map(it -> {
            CodeName first = new CodeName();
            first.setCode(it.name());
            first.setName(it.getDesc());
            first.setSubs(it.getSubs().stream().map(sub -> {
                CodeName second = new CodeName();
                second.setCode(sub.name());
                second.setName(sub.getDesc());
                return second;
            }).collect(Collectors.toList()));
            return first;
        }).collect(Collectors.toList());
    }
}
