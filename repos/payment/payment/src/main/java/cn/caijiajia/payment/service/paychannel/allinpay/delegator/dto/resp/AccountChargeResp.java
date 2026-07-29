package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayWithBizCodeBaseResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AccountChargeResp extends AllInPayWithBizCodeBaseResp {

    private String settleDay;
}
