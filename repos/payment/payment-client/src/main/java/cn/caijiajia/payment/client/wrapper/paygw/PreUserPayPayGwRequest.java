package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

/**
 * 代扣预申请请求参数
 *
 * @date 2021-09-17 20:19
 */
@Setter
@Getter
public class PreUserPayPayGwRequest extends BasePayGwRequest {

    /**
     * 请求第三方渠道参数
     */
    private PreUserPayPayGwRequest.ThirdChannelForm thirdChannelForm;

    public static PreUserPayPayGwRequest mapPreUserPayBo2This(PreUserPayBo preUserPayBo, String appId, String interfaceId) {
        PreUserPayPayGwRequest preUserPayPayGwRequest = new PreUserPayPayGwRequest();
        preUserPayPayGwRequest.setAppId(appId);
        preUserPayPayGwRequest.setInterfaceId(interfaceId);

        PreUserPayPayGwRequest.ThirdChannelForm thirdChannelForm = new PreUserPayPayGwRequest.ThirdChannelForm();
        PreUserPayPayGwRequest.UserInfo userInfo = new PreUserPayPayGwRequest.UserInfo();
        userInfo.setClientIP(preUserPayBo.getClientIp());
        userInfo.setUid(preUserPayBo.getUid());
        userInfo.setName(preUserPayBo.getName());
        userInfo.setOpenid(preUserPayBo.getOpenid());
        userInfo.setOs(preUserPayBo.getOs());
        thirdChannelForm.setUserInfo(userInfo);

        // 交易信息
        PreUserPayPayGwRequest.TransInfo transInfo = new PreUserPayPayGwRequest.TransInfo();
        transInfo.setRemark(preUserPayBo.getRemark());
        transInfo.setAmount(preUserPayBo.getAmount());
        transInfo.setMerchSerial(preUserPayBo.getThirdPartyMerchSerial());
        transInfo.setNotifyUrl(preUserPayBo.getThirdPartyNotifyUrl());
        transInfo.setTradeType(preUserPayBo.getTradeType());
        transInfo.setCreatedAt(preUserPayBo.getPreUserPayApplyTime());
        transInfo.setTimeoutTimeInterval(preUserPayBo.getTimeoutTimeInterval());
        transInfo.setInnerOrderNo(preUserPayBo.getOrderNo());
        transInfo.setTransactionChannelSource(preUserPayBo.getTransactionChannelSource());
        thirdChannelForm.setTransInfo(transInfo);

        // 商户信息
        PreUserPayPayGwRequest.MerchInfo merchInfo = new PreUserPayPayGwRequest.MerchInfo();
        merchInfo.setMerchId(preUserPayBo.getThirdPartyMerchId());
        merchInfo.setAppId(preUserPayBo.getThirdPartyAppId());
        merchInfo.setMd5Key(preUserPayBo.getMd5Key());
        thirdChannelForm.setMerchInfo(merchInfo);
        preUserPayPayGwRequest.setThirdChannelForm(thirdChannelForm);

        return preUserPayPayGwRequest;
    }

    /**
     * 和第三方渠道交互参数
     */
    @Setter
    @Getter
    public static class ThirdChannelForm {

        private PreUserPayPayGwRequest.UserInfo userInfo;

        private PreUserPayPayGwRequest.TransInfo transInfo;

        private PreUserPayPayGwRequest.MerchInfo merchInfo;

        private JSONObject extend;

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

        /**
         * 用户在商户appid下的唯一标识
         */
        private String openid;

        /**
         * 终端ip
         */
        private String clientIP;

        /**
         * os
         */
        private String os;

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

        /**
         * 交易描述
         */
        private String remark;

        /**
         * 交易类型
         * 使用场景：微信SDK支付
         */
        private String tradeType;

        /**
         * 订单过期时间，单位：分钟，trans_log.created_at + orderExpiryTimeMinute < now()
         */
        private int timeoutTimeInterval = 15;

        /**
         * 内部订单号
         */
        private String innerOrderNo;
        /**
         * 渠道来源
        */
        private String transactionChannelSource;
    }

    /**
     * 商户信息
     */
    @Setter
    @Getter
    public static class MerchInfo {

        private String appId;

        /**
         * 商户号
         */
        private String merchId;

        /**
         * 商户个性化配置信息
         */
        private String merchIdInfoJson;

        /**
         * md5 key
         */
        private String md5Key;

    }
}
