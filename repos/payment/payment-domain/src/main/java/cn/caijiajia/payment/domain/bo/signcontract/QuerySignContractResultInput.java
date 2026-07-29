package cn.caijiajia.payment.domain.bo.signcontract;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 签约结果查询
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuerySignContractResultInput {

    /**
     * 签约渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * payment.orderNo
     */
    private String orderNo;


    // =============================================================== 直接从支付宝查询签约记录 begin ===============================================================
    /**
     * 外部交互流水号
     */
    private String thirdPartyMerchSerial;

    /**
     * 外部交互商户号
     */
    private String thirdPartyMerchId;

    /**
     * 协议签约信息
     */
    private PaymentTransInfo.SignContractNoLog signContractNoLog;
    // =============================================================== 直接从支付宝查询签约记录 end ===============================================================


}
