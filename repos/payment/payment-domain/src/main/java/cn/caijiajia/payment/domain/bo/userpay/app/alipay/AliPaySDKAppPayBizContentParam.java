package cn.caijiajia.payment.domain.bo.userpay.app.alipay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * alipay.trade.app.pay(app支付接口2.0)
 * https://opendocs.alipay.com/open/028xr7
 *
 * @date 2021-09-22 14:46
 */
@Setter
@Getter
public class AliPaySDKAppPayBizContentParam {

    /**
     * 产品码，QUICK_MSECURITY_PAY
     */
    public static final String PRODUCT_CODE_QUICK_MSECURITY_PAY = "QUICK_MSECURITY_PAY";

    public static final String TRAND_TYPE_DEFAULT_SETTLE = "defaultSettle";

    /**
     * 证件枚举-身份证
     */
    public static final String EXTUSERINFO_CERTTYPE_CONST_IDENTITY_CARD = "IDENTITY_CARD";

    /**
     * 是否强制校验买家信息；
     * 需要强制校验传：T;
     * 不需要强制校验传：F或者不传；
     */
    public static final String EXTUSERINFO_NEEDCHECKINFO_CONST_T = "T";

    /**
     * 商户订单号。
     * 由商家自定义，64个字符以内，仅支持字母、数字、下划线且需保证在商户端不重复。
     */
    @JSONField(name = "out_trade_no")
    private String outTradeNo;

    /**
     * 产品码。
     * 商家和支付宝签约的产品码。 枚举值（点击查看签约情况）：
     * QUICK_MSECURITY_PAY：无线快捷支付产品；
     * CYCLE_PAY_AUTH：周期扣款产品。
     * 默认值为QUICK_MSECURITY_PAY。
     */
    @JSONField(name = "product_code")
    private String productCode;

    /**
     * 订单总金额。
     * 单位为元，精确到小数点后两位，取值范围：[0.01,100000000] 。
     */
    @JSONField(name = "total_amount")
    private String totalAmount;

    /**
     * 订单标题。
     * 注意：不可使用特殊字符，如 /，=，& 等。
     */
    @JSONField(name = "subject")
    private String subject;

    /**
     * 订单绝对超时时间。
     * 格式为yyyy-MM-dd HH:mm:ss。
     * 注：time_expire和timeout_express两者只需传入一个或者都不传，如果两者都传，优先使用time_expire。
     */
    @JSONField(name = "time_expire")
    private String timeExpire;

    /**
     * 订单相对超时时间。从买家确认支付时间开始计算。
     * 该笔订单允许的最晚付款时间，逾期将关闭交易。取值范围：5m～15d。m-分钟，h-小时，d-天，1c-当天（1c-当天的情况下，无论交易何时创建，都在0点关闭）。 该参数数值不接受小数点， 如 1.5h，可转换为 90m。
     * 默认值为15d。
     */
    @JSONField(name = "timeout_express")
    private String timeoutExpress;

    /**
     * 结算信息
     */
    @JSONField(name = "settle_info")
    private SettleInfo settleInfo;

    /**
     * 商户信息
     */
    @JSONField(name = "sub_merchant")
    private SubMerchant subMerchant;

    /**
     * 扩展参数
     */
    @JSONField(name = "extend_params")
    private ExtendParams extendParams;

    /**
     * 签约参数
     */
    @JSONField(name = "agreement_sign_params")
    private AgreementSignParams agreementSignParams;

    /**
     * 外部指定买家，买家信息
     */
    @JSONField(name = "ext_user_info")
    private ExtUserInfo extUserInfo;

    @Setter
    @Getter
    public static class SettleInfo {

        @JSONField(name = "settle_detail_infos")
        private List<SettleDetailInfo> settleDetailInfos;

    }

    @Setter
    @Getter
    public static class SettleDetailInfo {
        /**
         * 结算金额
         */
        @JSONField(name = "amount")
        private String amount;

        @JSONField(name = "trans_in_type")
        private String transInType;
    }

    @Setter
    @Getter
    public static class SubMerchant {

        @JSONField(name = "merchant_id")
        private String merchantId;
    }

    @Setter
    @Getter
    public static class ExtendParams {

        @JSONField(name = "orig_total_amount")
        private String origTotalAmount;

        @JSONField(name = "bank_memo")
        private String bankMemo;
    }

    /**
     * SDK支付并签约参数
     * https://opendocs.alipay.com/pre-open/20170601105911096277new/fgv341
     *
     * @date 2021-09-22 14:46
     */
    @Setter
    @Getter
    public static class AgreementSignParams {

        /**
         * 个人签约产品码，GENERAL_WITHHOLDING_P
         */
        public static final String PERSONAL_PRODUCT_CODE_GENERAL_WITHHOLDING_P = "GENERAL_WITHHOLDING_P";

        /**
         * 签约场景，信贷还款
         */
        public static final String SIGN_SCENE_INDUSTRY_DIGITAL_MEDIA = "INDUSTRY|REPAYMENT";

        /**
         * 接入渠道，一般为支付宝钱包：ALIPAYAPP
         */
        public static final String ACCESS_PARAMS_CHANNEL_ALIPAYAPP = "ALIPAYAPP";


        /**
         * 个人签约产品码，商户和支付宝签约时确定
         */
        @JSONField(name = "personal_product_code")
        private String personalProductCode;

        /**
         * 协议签约场景，商户可参考列表 代扣场景码介绍(https://opendocs.alipay.com/pre-open/00a910) 选择符合自身的行业场景
         */
        @JSONField(name = "sign_scene")
        private String signScene;

        /**
         * 接入参数
         */
        @JSONField(name = "access_params")
        private AccessParams accessParams;

        /**
         * 商户签约号，代扣协议中标示用户的唯一签约号（要确保在商户系统中唯一）。
         * 格式规则：支持大写小写字母和数字，最长32位。
         * 商户系统按需传入，如果同一用户在同一产品码、同一签约场景下，签订了多份代扣协议，那么需要指定并传入该值
         */
        @JSONField(name = "external_agreement_no")
        private String externalAgreementNo;

        /**
         * 非必填，用户在商户网站的登录账号，用于在签约页面给用户展示。如果为空，则不展示。
         */
        @JSONField(name = "external_logon_id")
        private String externalLogonId;

        /**
         * 签约成功后商户用于接收异步通知的地址。如果不传入，签约与支付的异步通知都会发到外层 notify_url 参数传入的地址
         */
        @JSONField(name = "sign_notify_url")
        private String signNotifyUrl;

    }

    @Setter
    @Getter
    public static class AccessParams {

        /**
         * 接入渠道，一般为支付宝钱包：ALIPAYAPP
         */
        @JSONField(name = "channel")
        private String channel;
    }

    @Setter
    @Getter
    public static class ExtUserInfo {

        /**
         * 用户姓名
         */
        @JSONField(name = "name")
        private String name;

        /**
         * 指定买家证件类型。
         * 枚举值：
         * IDENTITY_CARD：身份证；
         * PASSPORT：护照；
         * OFFICER_CARD：军官证；
         * SOLDIER_CARD：士兵证；
         * HOKOU：户口本。如有其它类型需要支持，请与蚂蚁金服工作人员联系。
         * 注： need_check_info=T时该参数才有效，支付宝会比较买家在支付宝留存的证件类型与该参数传入的值是否匹配。
         */
        @JSONField(name = "cert_type")
        private String certType;

        /**
         * 买家证件号。
         * 注：need_check_info=T时该参数才有效，支付宝会比较买家在支付宝留存的证件号码与该参数传入的值是否匹配。
         */
        @JSONField(name = "cert_no")
        private String certNo;

        @JSONField(name = "need_check_info")
        private String needCheckInfo;
    }

}
