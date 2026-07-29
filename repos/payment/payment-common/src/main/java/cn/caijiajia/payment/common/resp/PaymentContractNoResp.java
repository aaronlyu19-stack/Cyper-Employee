package cn.caijiajia.payment.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author LiLinZhi
 * @date 2018-10-17 下午5:44
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class PaymentContractNoResp {

    private String uid;

    /**
     * 卡号
     */
    private String cardNo;

    /**
     * 协议支付号
     */
    private String contractNo;

    /**
     * 静默签约方式获取的协议号
     */
    private Boolean silentSignFlag;

    /**
     * 签约渠道
     */
    private String channel;

    /**
     * 商户号
     */
    private String merchId;

    /**
     * 证件号
     */
    private String certificateNo;

    /**
     * 创建时间
     */
    private Date createdAt;

}
