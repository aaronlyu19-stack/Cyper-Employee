package cn.caijiajia.customercenter.operation.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 功能描述：内部注销校验领域
 *
 * @author 陈敬轩
 * @date 2025/7/16 10:46
 */
@AllArgsConstructor
@Getter
public enum InternalCheckSystemEnum {

    LOAN("账务"),

    UNRECORDED_LEND("未入账借款"),

    LIGHT_LOAN("轻资产"),

    FLASH_PAY_REFUND("还享花退款"),

    AO_TASK("账务运营工单"),

    VIP_BENEFIT("会员权益"),

    AUDIT_STATUS("风险审核"),

    OVERPAY("溢缴款");

    private final String desc;
}