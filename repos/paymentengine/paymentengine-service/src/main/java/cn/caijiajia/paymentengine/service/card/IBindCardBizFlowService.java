package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.bankgateway.common.dto.ValidationLogDto;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.BindCardResultResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;

/**
 * @description:银行卡绑定
 * @author: wuqingwu
 * @create: 2021/11/23 15:28
 */
public interface IBindCardBizFlowService {
    TryBindCardResp tryBindCard(TryBindCardReq tryBindCardReq);

    ConfirmBindCardResp confirmBindCard(ConfirmBindCardReq confirmBindCardReq);

    BaseResp bindDefaultCard(BindDefaultCardReq bindDefaultCardReq);

    BindCardResultResp bindCardResult(BindCardResultReq bindCardResultReq);

    void receiveBindCardResult(String uid, String transSerialNo);

    String confirmNoCodeBindCard(String bizSerial);
    /**
     * 静默绑卡(支持同步协议信息)
     * @param noCodeBindCardReq 请求对象
     * @return 响应
     */
    ConfirmNoCodeBindCardResp noCodeBindCard(NoCodeBindCardReq noCodeBindCardReq);
}
