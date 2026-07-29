package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description: 交易子状态标记,内部使用不,对外暴露
 * @author: wuqingwu
 * @create: 2021/11/09 11:24
 */
public enum TransTagEnum {

    SIGN_SUCCESS("签约成功"),
    SIGN_FAILED("签约失败");

    @Getter
    private String caption;

    TransTagEnum(String caption) {
        this.caption = caption;
    }

    public boolean isSignFinishedStatus() {
        return SIGN_SUCCESS.equals(this) || SIGN_FAILED.equals(this);
    }

    public boolean isSignSuccess() {
        return SIGN_SUCCESS.equals(this);
    }
}
