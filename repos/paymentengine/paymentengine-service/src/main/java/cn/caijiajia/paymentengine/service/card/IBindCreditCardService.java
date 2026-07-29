package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.request.CreditBindCardReq;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/24 18:54
 */
public interface IBindCreditCardService {
    String bindCard(CreditBindCardReq req);
}
