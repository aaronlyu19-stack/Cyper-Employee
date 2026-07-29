package cn.caijiajia.hbloandeal.borrow.enums;

import lombok.Getter;

/**
 * @author shehong
 * @date 2019/6/17
 */
public enum PreLoanStatus {

    LEND_FAILED("预借款失败"),
    LEND_SUCCESS("预借款成功"),
    INIT("初始化"),
    PROCESSING("处理中");

    @Getter
    private String caption;

    PreLoanStatus(String caption) {
        this.caption = caption;
    }
}
