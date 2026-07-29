package cn.caijiajia.accountingoperation.common.constants;

import lombok.Getter;

/**
 * 还款方式枚举类，包含分期还款和随借随还。具体文档
 * 参考上海银行人工扣款 v2。
 */
@Getter
public enum RepaymentTypeEnum {

    REPAYMENT_STAGE("分期还款"),

    REPAYMENT_ANY_PAY("随借随还");

    private String desc;

    RepaymentTypeEnum(String desc) {
        this.desc = desc;
    }
}