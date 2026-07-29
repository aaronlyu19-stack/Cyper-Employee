package cn.caijiajia.paymentengine.common.enums;

import lombok.Getter;

/**
 * 枚举值需要和配置paymentengine_fail_code_config_item 项下key一致
 * @author: wuqingwu
 * @create: 2021/11/08 18:43
 */
public enum HBCodeType {
    ONE_CLICK_BIND_CARD("一键绑卡绑卡"),
    PAYMENT_COMMON_BIND_CARD("数禾渠道申请绑卡及确认绑卡"),
    DOCKING_COMMON_BIND_CARD("资方渠道申请绑卡及确认绑卡"),
    ;

    @Getter
    private String caption;

    HBCodeType(String caption) {
        this.caption = caption;
    }
}
