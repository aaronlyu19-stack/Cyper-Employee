package cn.caijiajia.payment.service.common.producer.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/5/8
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MerchPayResultMsg {
    /**
     * 交易流水号
     */
    private String bizSerial;
    /**
     * 交易状态
     */
    private String status;
    /**
     * 渠道返回描述
     */
    private String message;

    private String thirdPartyChannel;

    private String thirdPartyMerchSerial;

    private String thirdPartyMerchId;
}
