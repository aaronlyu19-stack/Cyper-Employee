package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019-04-02
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInPayWithBizCodeBaseResp extends AllInPayBaseResp {

    private String bizRespCode;

    private String bizRespMsg;
}
