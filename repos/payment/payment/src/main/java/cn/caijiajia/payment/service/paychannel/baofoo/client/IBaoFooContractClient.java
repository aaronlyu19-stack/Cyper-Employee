package cn.caijiajia.payment.service.paychannel.baofoo.client;

import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayShareResultReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooUserPayShareResultResp;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
public interface IBaoFooContractClient {

    BaoFooUserPayShareResultResp userPayShareResult(BaoFooUserPayShareResultReq req);
}
