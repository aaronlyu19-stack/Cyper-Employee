package cn.caijiajia.paymentengine.service.card;


import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;

/**
 * @description: 绑卡
 * @author: wuqingwu
 * @create: 2021/12/03 10:01
 */
public interface IBindCardService {
    void dealBindCardVerifyInfo(CardTrans cardTrans, VerifyInfo verifyInfo);
    void updBindCardInfo(CardTrans cardTrans, VerifyInfo verifyInfo);
}
