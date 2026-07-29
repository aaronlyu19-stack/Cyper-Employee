package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import lombok.*;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountInfoQueryResp extends AllInPayBaseResp {

    private String accountName;

    private String accountNo;

    private Long amount;

    private Long availableAmount;
    /**
     * 是否可以提现
     */
    private Boolean canWithDraw;
}
