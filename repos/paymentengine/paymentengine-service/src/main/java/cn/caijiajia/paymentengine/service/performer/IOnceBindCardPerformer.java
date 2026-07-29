package cn.caijiajia.paymentengine.service.performer;

import cn.caijiajia.payment.common.req.BindCardParamsReq;
import cn.caijiajia.payment.common.resp.BindCardParamsResp;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/06 14:40
 */
public interface IOnceBindCardPerformer {


    BindCardParamsResp getPayParams(BindCardParamsReq req);

    void queryResult(CardTrans cardTrans);

}
