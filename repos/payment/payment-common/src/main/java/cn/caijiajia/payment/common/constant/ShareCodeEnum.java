package cn.caijiajia.payment.common.constant;

import lombok.Getter;

public enum ShareCodeEnum {

    BANK("资方"),
    THIRD_PARTY("三方"),
    // 还呗金额不支持外部传入
    HB("还呗")
    ;

    @Getter
    private String desc;

    ShareCodeEnum(String desc){
        this.desc = desc;
    }
}
