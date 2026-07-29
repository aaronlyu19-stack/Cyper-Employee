package cn.caijiajia.payment.bo.bizflow;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 对公提现交易
 *
 * @author GengZhuozhuo
 * @date 2020-07-14
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CorporateWithdrawBo {

    /**
     * 订单表流水
     */
    private Long transSerial;

}
