package cn.caijiajia.payment.service.paychannel.baidupay.client.util;

import lombok.Getter;

/**
 * @Author: YantaoSha
 * @Description:
 * @Date: Created in 下午4:22 2018/3/22
 */
public enum BaiduPayParamEnum {
    /**
     * BaiduPayParamEnum
     */
    SIGN_KEY("sign_key", "秘钥"),
    RETURN_URL("return_url","回调url"),
    REQUEST_URL("request_url","请求url"),
    ACCOUNT_NO("sp_no","账户号"),
    ORDER_NO("order_no","订单号"),
    TOTAL_AMOUNT("total_amount", "金额"),
    REQ_IP("reqip","请求ip"),
    ORDER_CREATE_TIME("order_create_time","订单创建时间"),
    EXPIRE_TIME("expire_time", "失效时间"),
    CARD_TYPE("card_type","卡类型"),
    CARD_NO("card_no","卡号"),
    CARD_NAME("card_name","持卡人姓名"),
    CERTIFICATE_NO("certificate_no","证件号码"),
    PHONE("phone","手机号"),
    SERVICE_NAME("service_name", "服务名称"),
    MOBILE("mobile","手机号");//代扣使用mobile

    @Getter
    private String name;
    @Getter
    private String desc;

    BaiduPayParamEnum(String name, String desc) {
        this.name = name;
        this.desc = desc;
    }
}
