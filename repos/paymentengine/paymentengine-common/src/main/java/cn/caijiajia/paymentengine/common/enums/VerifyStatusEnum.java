package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description:验证状态
 * @author: wuqingwu
 * @create: 2021/11/24 13:58
 */
public enum VerifyStatusEnum {
    INIT("初始状态"),
    ABORT("已失败,无需要验证"),
    PRE_VERIFY("待验证"),
    VERIFYING("验证中"),
    VERIFIED_SUCCESS("验证成功"),
    VERIFIED_FAIL("验证失败");

    @Getter
    private String caption;

    VerifyStatusEnum(String caption) {
        this.caption = caption;
    }

    public boolean isFinishedStatus() {
        return VERIFIED_SUCCESS.equals(this) || VERIFIED_FAIL.equals(this) || ABORT.equals(this);
    }
    public boolean isVerifySuccess() {
        return VERIFIED_SUCCESS.equals(this);
    }
    public boolean isVerifying() {
        return VERIFYING.equals(this);
    }

    public boolean isPreVerify() {
        return PRE_VERIFY.equals(this) || VERIFYING.equals(this);
    }
}
