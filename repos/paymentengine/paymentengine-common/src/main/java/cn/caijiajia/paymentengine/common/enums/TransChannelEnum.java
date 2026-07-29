package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/06 10:12
 */
public enum TransChannelEnum {


    PAYMENT("数禾渠道"),
    VCODE("还呗动码系统"),
    DOCKING("第三方资方系统");
    ;

    @Getter
    private String caption;

    TransChannelEnum(String caption) {
        this.caption = caption;
    }
}
