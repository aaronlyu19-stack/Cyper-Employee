package cn.caijiajia.payment.common.resp;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LiLinZhi
 * @date 2018-11-14 下午11:10
 */
@JsonAutoDetect
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class AppPayTransResp {

    private String uid;

    /**
     * 调用方业务流水号
     */
    private String bizSerial;

    /**
     * 支付金额,调用方需要进行金额校验
     */
    private Integer amount;

    /**
     * 支付渠道
     */
    private String thirdPartyChannel;

    /**
     * 支付渠道标记,微信在用
     */
    private String subAppPayChannel;

    /**
     * payment发起支付的流水号;WeChat渠道是merchSerial,NowPay渠道是transSerial
     */
    private String transSerial;

    /**
     * 第三方返回的支付流水号
     */
    private String thirdPartySerial;

}
