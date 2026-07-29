package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * user pay提交响应
 *
 * @date 2021-08-31 10:27
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserPaySubmitResultBo {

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
     * 扩展属性
     */
    private JSONObject extend;

    /**
     * TransLogInfo 转换为 UserPaySubmitResultBo
     *
     * @param paymentTransInfo
     */
    public static UserPaySubmitResultBo buildPaymentTransInfo2This(PaymentTransInfo paymentTransInfo) {
        UserPaySubmitResultBo userPaySubmitResultBo = new UserPaySubmitResultBo();

        userPaySubmitResultBo.setTransResultStatus(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        if (!StringUtils.isBlank(paymentTransInfo.getThirdPartyChannel())) {
            userPaySubmitResultBo.setThirdPartyChannel(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));
        }
        userPaySubmitResultBo.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        userPaySubmitResultBo.setMerchId(paymentTransInfo.getThirdPartyMerchId());
        userPaySubmitResultBo.setThirdPartySerial(paymentTransInfo.getThirdPartySerial());
        try {
            userPaySubmitResultBo.setCode(Integer.valueOf(paymentTransInfo.getThirdPartyCode()));
        } catch (Exception e) {
        }
        userPaySubmitResultBo.setMessage(paymentTransInfo.getThirdPartyMessage());
        userPaySubmitResultBo.setHbCode(paymentTransInfo.getHbCode());

        PaymentTransInfo.Extend extend = paymentTransInfo.getExtend();
        if (!Objects.isNull(extend)
                && !Objects.isNull(extend.getExtendJson())) {
            userPaySubmitResultBo.setExtend(extend.getExtendJson());
        }

        return userPaySubmitResultBo;
    }

}
