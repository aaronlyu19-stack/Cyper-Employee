package cn.caijiajia.payment.domain.bo.userpay.app.alipay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

/**
 * alipay.user.agreement.page.sign(支付宝个人协议页面签约接口)
 * https://opendocs.alipay.com/pre-apis/00a8xl
 *
 * @date 2021-09-22 14:46
 */
@Setter
@Getter
public class AliPaySDKUserAgreementBizContentParam {

    /**
     * 用户在商户网站的登录账号，用于在签约页面展示。如果为空，则不展示
     */
    @JSONField(name = "external_logon_id")
    private String externalLogonId;

    /**
     * 商户签约号
     * 代扣协议中标示用户的唯一签约号（确保在商户系统中唯一）。
     * 格式规则：支持大写小写字母和数字，最长32位。
     * 商户系统按需传入，如果同一用户在同一产品码、同一签约场景下，签订了多份代扣协议，那么需要指定并传入该值
     */
    @JSONField(name = "external_agreement_no")
    private String externalAgreementNo;

    /**
     * 产品码。
     * 销售产品码，商户签约的支付宝合同所对应的产品码。商户代扣场景固定为 GENERAL_WITHHOLDING。
     */
    @JSONField(name = "product_code")
    private String productCode = "GENERAL_WITHHOLDING";

    /**
     * 个人签约产品码，商户和支付宝签约时确定。商户代扣场景固定 GENERAL_WITHHOLDING_P
     */
    @JSONField(name = "personal_product_code")
    private String personalProductCode = "GENERAL_WITHHOLDING_P";

    /**
     * 协议签约场景，商户和支付宝签约时确定，商户可咨询技术支持。本参数为空时默认为 DEFAULT|DEFAULT。更多支持场景参见 代扣场景码介绍(https://opendocs.alipay.com/pre-open/20170601105911096277new/sgaanb)。
     * 注意： 当传入商户签约号 external_agreement_no 时，场景不能为默认值 DEFAULT|DEFAULT
     */
    @JSONField(name = "sign_scene")
    private String signScene = "INDUSTRY|REPAYMENT";

    /**
     * 签约第三方主体类型。对于三方协议，表示当前用户和哪一类的第三方主体进行签约， 默认为 PARTNER（平台商户）。 取值范围：
     * PARTNER：指平台商户。
     * MERCHANT：指集团商户，集团下子商户可共享用户签约内容。
     */
    @JSONField(name = "third_party_type")
    private String thirdPartyType = "PARTNER";

    /**
     * 请按当前接入的方式进行填充，且输入值必须为文档中的参数取值范围。
     * 扫码或者短信页面签约需要拼装 http 的请求地址访问中间页面，钱包 h5 页面签约可直接拼接 schema 的请求地址
     */
    @JSONField(name = "access_params")
    private AccessParam accessParam = new AccessParam();

    /**
     * 用户实名信息参数
     */
    @JSONField(name = "identity_params")
    private IdentityParams identityParams;


    @Setter
    @Getter
    public static class AccessParam {

        /**
         * 接入渠道，一般即支付宝钱包 ALIPAYAPP
         */
        @JSONField(name = "channel")
        private String channel = "ALIPAYAPP";
    }

    /**
     * 用户实名信息参数，包含：姓名、身份证号、签约指定uid。商户传入用户实名信息参数，支付宝会对比用户在支付宝端的实名信息。
     */
    @Setter
    @Getter
    public static class IdentityParams {

        /**
         * 用户姓名
         */
        @JSONField(name = "user_name")
        private String userName;

        /**
         * 用户身份证号
         */
        @JSONField(name = "cert_no")
        private String certNo;

    }

}