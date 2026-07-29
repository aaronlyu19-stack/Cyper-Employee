package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.dto.SingContractProtocolInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 代扣申请请求参数
 *
 * @date 2021-09-17 20:19
 */
@Setter
@Getter
public class UserPayPayGwRequest extends BasePayGwRequest {

    /**
     * 请求第三方渠道参数
     */
    private ThirdChannelForm thirdChannelForm;

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        private UserInfo userInfo;

        private CardInfo cardInfo;

        private TransInfo transInfo;

        private MerchInfo merchInfo;

        /**
         * bizCode 下 分账商户配置信息
         */
        private List<MulShareInfo> mulShareInfoConfigList;

        private JSONObject extend;

        /**
         * 请求参数透传到 支付渠道
         */
        private JSONObject passThroughJson;

    }

    /**
     * 用户信息
     */
    @Setter
    @Getter
    public static class UserInfo {

        /**
         * 用户id
         */
        private String uid;

        /**
         * 用户姓名
         */
        private String name;

        /**
         * 证件号码
         */
        private String certificateNo;

        /**
         * 证件类型
         */
        private CertificateType certificateType;

    }

    /**
     * 银行卡信息
     */
    @Setter
    @Getter
    public static class CardInfo {

        /**
         * 卡号
         */
        private String cardNo;

        /**
         * 银行名称
         */
        private String bankName;

        /**
         * 渠道方银行编码
         */
        private String bankCode;

        /**
         * 卡类型
         */
        private String cardType;

        /**
         * 协议号，协议支付场景需要
         */
        private String contractNo;

        /**
         * 协议签约流水号
         */
        private String contractMerchSerial;

        /**
         * 协议签约id
         */
        private String signContractOrderNo;

        /**
         * 协议签约信息扩张信息
         */
        private String contractExtend;

        /**
         * 银行卡预留手机号
         */
        private String mobile;

        // 连连渠道用户user_id
        // user_id，由连连返回，并保存在payment_trans 中，
        // 由于历史原因该值先保存在扩展信息中的channelUserId，后来修改为 thirdPartyMerchSerial
        // 最后 存储在 thirdPartySerial,该结论由与连连协议支付交互时的老代码中推理而来
        // 取值时由上到下，判断空值，取不为空的字段的值，只适用于连连支付
        // channelUserId -> thirdPartyMerchSerial -> thirdPartySerial
        private String channelUserId;
        private String thirdPartyMerchSerial;
        private String thirdPartySerial;

        /**
         * 银联挂载协议信息
         * 使用场景
         * 1.苏宁协议支付
         */
        private List<SingContractProtocolInfo> singContractProtocolInfoList;


    }

    /**
     * 交易信息
     */
    @Setter
    @Getter
    public static class TransInfo {

        /**
         * 交易创建时间，trans_log.created_at
         */
        private Date createdAt;

        private Date thirdPartyPayTime;

        /**
         * 交易流水号
         */
        private String merchSerial;

        /**
         * 交易金额，单位：分
         */
        private Long amount;

        /**
         * 交易结果回调
         */
        private String notifyUrl;

        /**
         * 分账信息
         */
        private List<MulShareInfo> mulShareInfoList;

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

}
