package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 垫资户余额查询
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayBalanceReq {
    /**
     * 请求流水号
     */
    private String reqSerial;
    /**
     * 商户id
     */
    private String merchantId;
}
