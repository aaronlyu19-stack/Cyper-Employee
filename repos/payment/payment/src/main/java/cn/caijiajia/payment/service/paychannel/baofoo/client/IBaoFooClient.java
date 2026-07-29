package cn.caijiajia.payment.service.paychannel.baofoo.client;

import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.*;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.*;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
public interface IBaoFooClient {

    BaoFooCardVerifyResp cardVerify(BaoFooCardVerifyReq req);

    BaoFooUserPayShareResultResp userPayShareResult(BaoFooUserPayShareResultReq req);

}
