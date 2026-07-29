package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.configuration.entity.BizCodeInfoConfig;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * 代付申请
 *
 * @date 2021-10-31 15:14
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class OpenAccountGwRequest extends BasePayGwRequest {
    /**
     * 请求第三方渠道参数
     */
    private OpenAccountGwRequest.ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        /**
         * 用户信息
         */
        private UserInfo userInfo;

        /**
         * 代付交易信息
         */
        private PayTransInfo payTransInfo;

        /**
         * 收款人信息
         */
        private PayPayeeInfo payPayeeInfo;

        /**
         * 付款人信息
         */
        private PayPayInfo payPayInfo;

        /**
         * 商户号信息
         */
        private MerchInfo merchInfo;

    }

    /**
     * 用户信息
     */
    @Setter
    @Getter
    public static class UserInfo {
        private String uid;

        private String name;

        private String certificateNo;

        private CertificateType certificateType;
    }

    /**
     * 代付交易信息
     */
    @Setter
    @Getter
    public static class PayTransInfo {

        private Long amount;

        private AccountTypeEnum accountTypeEnum;

        private String remark;

        /**
         * 代付交易流水号
         */
        private String thirdPartyMerchSerial;

        /**
         *
         */
        private String thirdPartyMerchId;

        /**
         * 交易创建时间
         */
        private Date createdAt;

        /**
         * 代付交易结果回调地址
         */
        private String notifyUrl;

        /**
         * 代付交易结果回调方式
         */
        private String notifyMethod;

        /**
         * 渠道个性化配置信息
         */
        private JSONObject individualizationParamJson;
    }

    /**
     * 收款人信息
     */
    @Setter
    @Getter
    public static class PayPayeeInfo {
        /**
         * 卡类型
         */
        private CardTypeEnum payeeCardType;

        /**
         * 收款人姓名
         */
        private String payeeName;

        /**
         * 收款人卡号
         */
        private String payeeCardNo;

        /**
         * 收款人银行名称
         */
        private String payeeBankName;

        /**
         * 收款人银行名称
         */
        private String payeeBankFullname;

        /**
         * 支付渠道银行名称
         */
        private String thirdPartyChannelPayeeBankName;

        /**
         * 支付渠道银行编码
         */
        private String thirdPartyChannelPayeeBankCode;

        /**
         * 收款人银行名称
         */
        private String payeeBank;

        /**
         * 收方开户行
         */
        private String payeeBankAssociatedCode;

        /**
         * 收方行号
         */
        private String payeeBrdnbr;

        /**
         * 收方行地址
         */
        private String payeeBankAddress;

        /**
         * 收方省份
         */
        private String payeeProvince;

        /**
         * 收方城市
         */
        private String payeeCity;
    }

    /**
     * 付款人信息
     */
    @Setter
    @Getter
    public static class PayPayInfo {

        /**
         * 付款账号
         */
        private String payAccountNo;

        /**
         * 渠道付款账号code
         * cn.caijiajia.payment.service.paychannel.baidupay.BaiduFullCardPayImpl#baiduConfigAdapter
         */
        private String thirdPartyChannelPayBankNoCode;

        /**
         * 付方开户地区代码
         */
        private String payDbtbbk;
    }

    /**
     * 商户信息
     */
    @Setter
    @Getter
    public static class MerchInfo {

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 商户个性化配置信息
         */
        private String merchIdInfoJson;

    }

    /**
     * BizCodeInfoConfig.PayPayeeInfoConfig to PayPayeeInfo
     *
     * @param payPayeeInfoConfig
     */
    public static OpenAccountGwRequest.PayPayeeInfo buildPayPayeeInfoConfig2PayPayeeInfo(BizCodeInfoConfig.PayPayeeInfoConfig payPayeeInfoConfig) {

        OpenAccountGwRequest.PayPayeeInfo payPayeeInfo = new OpenAccountGwRequest.PayPayeeInfo();

        payPayeeInfo.setPayeeCardNo(payPayeeInfoConfig.getPayeeCardNo());
        payPayeeInfo.setPayeeCardType(payPayeeInfoConfig.getPayeeCardType());
        payPayeeInfo.setPayeeBankAddress(payPayeeInfoConfig.getPayeeBankAddress());
        payPayeeInfo.setPayeeBankAssociatedCode(payPayeeInfoConfig.getPayeeBankAssociatedCode());
        payPayeeInfo.setPayeeCity(payPayeeInfoConfig.getPayeeCity());
        payPayeeInfo.setPayeeProvince(payPayeeInfoConfig.getPayeeProvince());
        payPayeeInfo.setPayeeName(payPayeeInfoConfig.getPayeeName());
        payPayeeInfo.setPayeeBrdnbr(payPayeeInfoConfig.getPayeeBrdnbr());

        return payPayeeInfo;
    }

    /**
     * BizCodeInfoConfig.PayPayInfo to PayPayeeInfo
     *
     * @param payPayInfoConfig
     */
    public static OpenAccountGwRequest.PayPayInfo buildPayPayeeInfoConfig2PayInfo(BizCodeInfoConfig.PayPayInfoConfig payPayInfoConfig) {
        OpenAccountGwRequest.PayPayInfo payPayInfo = new OpenAccountGwRequest.PayPayInfo();

        payPayInfo.setPayAccountNo(payPayInfoConfig.getPayAccountNo());
        payPayInfo.setPayDbtbbk(payPayInfoConfig.getPayDbtbbk());

        return payPayInfo;
    }
}
