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
public class SignInfo {
    /**
     * 签约类型
     */
    private String signType;
    /**
     * 平安付会员号
     */
    private String customerId;
    /**
     * 已绑卡Id
     */
    private String bindCardId;
}
