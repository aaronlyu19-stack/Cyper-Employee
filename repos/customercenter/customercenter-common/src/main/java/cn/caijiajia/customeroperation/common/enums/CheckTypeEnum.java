package cn.caijiajia.customeroperation.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：客户注销校验类型(为上游提供)
 *
 * @author 陈敬轩
 * @date 2025/7/16 10:46
 */
@AllArgsConstructor
@Getter
public enum CheckTypeEnum {

    LOAN_CHECK("在贷校验"),

    UNRECORDED_LEND_CHECK("未入账借款订单校验"),

    REFUND_CHECK("退款校验"),

    AO_TASK_CHECK("账务运营工单校验"),

    VIP_BENEFIT_CHECK("会员权益校验"),

    AUDIT_STATUS_CHECK("风险审核状态校验"),

    OVERPAY_CHECK("溢缴款校验");

    private final String desc;

}
