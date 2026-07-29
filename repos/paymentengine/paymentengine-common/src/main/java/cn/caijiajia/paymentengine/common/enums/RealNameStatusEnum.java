package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * 实名状态枚举
 * @description: 实名状态枚举
 * @author: wuqingwu
 * @create: 2024/07/17 11:49
 */
public enum RealNameStatusEnum {

    SUCCESS("实名通过"),
    FAILURE("实名失败");

    @Getter
    private String caption;

    RealNameStatusEnum(String caption) {
        this.caption = caption;
    }

    public boolean isSuccessStatus() {
        return SUCCESS.equals(this);
    }

}
