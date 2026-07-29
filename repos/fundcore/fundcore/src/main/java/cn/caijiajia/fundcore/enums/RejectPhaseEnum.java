package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 拒绝原因
 *
 * @author huangshimin
 * @date 2024/1/25
 */
@Getter
@AllArgsConstructor
public enum RejectPhaseEnum {

    CREDIT_FAILED_OUT("授信外部拒绝"),

    CREDIT_FAILED_IN("授信内部拒绝"),

    LEND_FAILED_OUT("放款外部拒绝"),

    LEND_FAILED_IN("放款内部拒绝"),

    REPAY_FAILED_OUT("还款外部拒绝"),

    REPAY_FAILED_IN("还款内部拒绝"),

    /**
     * 目前用在修单置为失败的场景
     */
    MANUAL_FAILED("手动置为失败"),


    ;

    private String msg;
}
