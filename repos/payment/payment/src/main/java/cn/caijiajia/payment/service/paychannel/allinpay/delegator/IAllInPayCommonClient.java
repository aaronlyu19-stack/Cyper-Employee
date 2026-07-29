package cn.caijiajia.payment.service.paychannel.allinpay.delegator;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.*;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.*;

/**
 * @author liMingLiang
 * @date 2019-03-25
 */
public interface IAllInPayCommonClient {

    /**
     * 交易结果查询
     */
    TransResultQueryResp transResultQuery(TransResultQueryReq req);

    /**
     * 账户信息查询
     */
    AccountInfoQueryResp accountInfoQuery(AccountInfoQueryReq req);

}
