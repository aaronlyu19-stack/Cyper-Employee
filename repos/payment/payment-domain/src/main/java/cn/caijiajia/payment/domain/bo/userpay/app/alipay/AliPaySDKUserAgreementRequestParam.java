package cn.caijiajia.payment.domain.bo.userpay.app.alipay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

/**
 * alipay.user.agreement.page.sign(支付宝个人协议页面签约接口)
 * https://opendocs.alipay.com/pre-apis/00a8xl
 * @date 2021-09-22 14:48
 */
@Setter
@Getter
public class AliPaySDKUserAgreementRequestParam {

    /**
     * 支付宝分配给开发者的应用ID，maxLength：32
     */
    @JSONField(name = "app_id")
    private String appId;

    /**
     * 接口名称，maxLength：128
     */
    @JSONField(name = "method")
    private String method = "alipay.user.agreement.page.sign";

    @JSONField(name = "format")
    private String format = "JSON";

    /**
     * 请求使用的编码格式，如utf-8,gbk,gb2312等
     */
    @JSONField(name = "charset")
    private String charset = "utf-8";

    /**
     * 商户生成签名字符串所使用的签名算法类型，目前支持RSA2和RSA，推荐使用RSA2
     */
    @JSONField(name = "sign_type")
    private String signType = "RSA2";

    /**
     * 商户请求参数的签名串，maxLength：344
     */
    @JSONField(name = "sign")
    private String sign;

    /**
     * 发送请求的时间，格式"yyyy-MM-dd HH:mm:ss"
     */
    @JSONField(name = "timestamp")
    private String timestamp;

    /**
     * 调用的接口版本，固定为：1.0
     */
    @JSONField(name = "version")
    private String version = "1.0";

    /**
     * 回调地址
     */
    @JSONField(name = "notify_url")
    private String notifyUrl;

    /**
     * 支付成功后回调地址
     */
    @JSONField(name = "return_url")
    private String returnUrl;

    /**
     * 请求参数的集合，最大长度不限，除公共参数外所有请求参数都必须放在这个参数中传递，具体参照各产品快速接入文档
     */
    @JSONField(name = "biz_content")
    private String bizContent;

}