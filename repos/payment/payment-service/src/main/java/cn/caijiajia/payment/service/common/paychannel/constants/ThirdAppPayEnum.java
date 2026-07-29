package cn.caijiajia.payment.service.common.paychannel.constants;

import lombok.Getter;

/**
 * Created by roderickWang on 3/6/17.
 * 待下线统一收口到
 * value: 策略返回的参数
 */

public enum ThirdAppPayEnum {
    /**
     * thirdAppPayEnum
     */
    NowPay("nowPayImpl","NowPay"),
    // 支付宝
    AliPay("aliPayImpl","AliPay"),
    WeChat("weChatImpl","WXPAY_SDK"),
    WeChatSmb("weChatSmbImpl","WXPAY_SMB"),
    yzhPay("yzhPayImpl","yzhPay"),
    ;

    @Getter
    private String name;
    private String value;

    ThirdAppPayEnum(String name,String value) {
        this.name = name;
        this.value = value;
    }

    /**
     * 根据value获取枚举
     * @param value value
     * @return  枚举值
     */

    public static ThirdAppPayEnum getByValue(String value){
        for (ThirdAppPayEnum item : ThirdAppPayEnum.values()) {
            if (item.value.equals(value)) {
                return item;
            }
        }
        return null;
    }


}
