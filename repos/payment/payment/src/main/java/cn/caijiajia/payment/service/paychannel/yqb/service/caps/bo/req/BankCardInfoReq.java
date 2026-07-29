package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankCardInfoReq {
    /**
     * 发起渠道
     */
    private String channel;
    /**
     * 来源系统名
     */
    private String system;
    /**
     * 对应商户号
     */
    private String merchantNo;
    /**
     * 平安付会员号
     */
    private String customerId;
    /**
     * 商户会员编号
     */
    private String partnerId;
}
