package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserPayResultMsg {

    private String uid;

    /**
     * 上游调支付接口时传递的交易流水号
     * 使用场景：上游对账时会使用该字段，不能为空
     * 需求：http://jira.caijj.net/browse/JYLC-2155
     */
    private String bizSerial;

    /**
     * 支付系统内部流水号,payment_trans.orderNo
     */
    private String transSerial;

    /**
     * 业务code
     */
    private String bizCode;

    private Long amount;

    /**
     * 交易结果
     */
    private String result;

    /**
     * 最后一个支付渠道交易信息
     */
    private PayChannelInfo payChannelInfo;

    /**
     * 返回上游的code
     */
    private Integer hbCode;

    /**
     * 支付渠道列表
     */
    private List<String> channels;

    /**
     * 扩展属性，{@link TransResultExtendKeys}
     * TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME 必返
     */
    private JSONObject extend;

    /**
     * 最后一个渠道信息
     */
    @Setter
    @Getter
    public static class PayChannelInfo {

        /**
         * 渠道方返回的code
         */
        private Integer code;

        private String message;

        /**
         * 最后一个渠道编码
         */
        private String thirdPartyChannel;

        /**
         * 最后一个渠道，payment传给支付机构交易流水号
         */
        private String merchSerial;

        /**
         * 最后一个渠道，商户号
         */
        private String merchId;

    }

    /**
     * @param paymentTransInfo
     * @return
     */
    public static UserPayResultMsg mappingPaymentTransInfo2This(PaymentTransInfo paymentTransInfo) {
        UserPayResultMsg userPayResultMsg = new UserPayResultMsg();

        userPayResultMsg.setUid(paymentTransInfo.getUid());
        userPayResultMsg.setBizSerial(paymentTransInfo.getBizSerial());
        userPayResultMsg.setTransSerial(paymentTransInfo.getOrderNo());
        userPayResultMsg.setBizCode(paymentTransInfo.getBizCode());
        userPayResultMsg.setAmount(paymentTransInfo.getAmount());
        userPayResultMsg.setResult(paymentTransInfo.getResult());

        PayChannelInfo payChannelInfo = new PayChannelInfo();
        payChannelInfo.setMessage(paymentTransInfo.getThirdPartyMessage());
        payChannelInfo.setThirdPartyChannel(paymentTransInfo.getThirdPartyChannel());
        payChannelInfo.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        payChannelInfo.setMerchId(paymentTransInfo.getThirdPartyMerchId());
        userPayResultMsg.setPayChannelInfo(payChannelInfo);

        return userPayResultMsg;
    }
}
