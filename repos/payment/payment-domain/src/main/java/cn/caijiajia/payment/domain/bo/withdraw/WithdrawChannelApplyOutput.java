package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.dto.BpmTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WithdrawChannelApplyOutput {

    /**
     * 当前渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 当前渠道
     */
    private ThirdPartyChannel realChannel;

    /**
     * 交易结果
     */
    private TransResultStatus transResultStatus;

    /**
     * payment 传给支付渠道流水号
     */
    private String merchSerial;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 渠道放返回流水号
     */
    private String thirdPartySerial;

    /**
     * 渠道返回的code , 数字类型
     */
    private Integer code;

    private String payChannelRespCode;

    /**
     * 渠道返回的描述
     */
    private String message;

    /**
     * 根据渠道code转换后code
     */
    private Integer hbCode;

    /**
     * 根据渠道code转换后code
     */
    private String hbMessage;

    /**
     * 交易申请时间
     */
    private Date createdAt;

    /**
     * 交易终态时间
     */
    private Date finishedAt;

    /**
     * 订单表订单号
     */
    private String paymentTransOrderNo;

    /**
     * 审批流信息
     */
    private BpmTransDo bpmTransDo;

    /**
     * TransLogInfo 转换为 UserPaySubmitResultBo
     *
     * @param paymentTransInfo
     */
    public static WithdrawChannelApplyOutput mapPaymentTransInfo2This(PaymentTransInfo paymentTransInfo) {
        WithdrawChannelApplyOutput merchPayApplyOutput = new WithdrawChannelApplyOutput();

        merchPayApplyOutput.setTransResultStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        if (!StringUtils.isBlank(paymentTransInfo.getThirdPartyChannel())) {
            merchPayApplyOutput.setThirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        }
        merchPayApplyOutput.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        merchPayApplyOutput.setMerchId(paymentTransInfo.getThirdPartyMerchId());
        merchPayApplyOutput.setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        try {
            if (!StringUtils.isBlank(paymentTransInfo.getThirdPartyCode())) {
                merchPayApplyOutput.setCode(Integer.valueOf(paymentTransInfo.getThirdPartyCode()));
                merchPayApplyOutput.setPayChannelRespCode(paymentTransInfo.getThirdPartyCode());
            }
        } catch (Exception e) {
        }
        merchPayApplyOutput.setMessage(paymentTransInfo.getThirdPartyMessage());
        merchPayApplyOutput.setHbCode(paymentTransInfo.getHbCode());

        if (TransResultStatus.SUCCESS.name().equals(paymentTransInfo.getResult())
                || TransResultStatus.FAILED.name().equals(paymentTransInfo.getResult())) {
            // 终态
            merchPayApplyOutput.setCreatedAt(paymentTransInfo.getCreatedAt());
            merchPayApplyOutput.setFinishedAt(paymentTransInfo.getFinishAt());
        }

        return merchPayApplyOutput;
    }

    public static WithdrawChannelApplyOutput buildTransLogInfo2This(TransLogInfo transLogInfo) {
        WithdrawChannelApplyOutput withdrawChannelApplyOutput = new WithdrawChannelApplyOutput();

        withdrawChannelApplyOutput.setTransResultStatus(transLogInfo.getResult());
        withdrawChannelApplyOutput.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        withdrawChannelApplyOutput.setThirdPartySerial(transLogInfo.getThirdPartySerial());

        return withdrawChannelApplyOutput;
    }

}
