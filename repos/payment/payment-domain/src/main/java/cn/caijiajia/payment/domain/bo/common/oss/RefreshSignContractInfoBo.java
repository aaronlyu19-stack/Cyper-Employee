package cn.caijiajia.payment.domain.bo.common.oss;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 刷新协议签约信息
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RefreshSignContractInfoBo {

    /**
     * 用户id
     */
    private String uid;

    /**
     * 交易流水号
     */
    private String orderNo;

    /**
     * 支付渠道编码
     */
    private String thirdPartyChannel;

    /**
     * 银行卡号
     */
    private String cardNo;

    /**
     * 用户姓名
     */
    private String userName;

    /**
     * 手机号
     */
    private String mobile;

    /**
     * 身份证号
     */
    private String certificateNo;

}
