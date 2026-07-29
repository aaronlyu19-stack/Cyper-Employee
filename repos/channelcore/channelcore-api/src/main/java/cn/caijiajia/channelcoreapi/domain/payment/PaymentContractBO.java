package cn.caijiajia.channelcoreapi.domain.payment;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;

/**
 * <pre>
 * 支付签约信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/5/15
 */
@Getter
@Setter
@ToString
public class PaymentContractBO {

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 支付渠道
     */
    private String thirdPartyChannel;

    /**
     * 签约渠道
     */
    private String thirdPartyContractChannel;

    /**
     * 签约时间，对应payment中update_at
     */
    private Date signAt;

    /**
     * 协议号
     */
    private String contractNo;
}
