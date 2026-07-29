package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description: 验证方式
 * @author: wuqingwu
 * @create: 2021/11/24 13:57
 */
public enum VerifyTypeEnum {
    SMS_TEXT("短信验证");

    @Getter
    private String caption;

    VerifyTypeEnum(String caption) {
        this.caption = caption;
    }
}