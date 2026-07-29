package cn.caijiajia.paymentengine.service.performer;


import cn.caijiajia.paymentengine.domain.bo.card.TryBindCardParams;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/02 11:33
 */
public interface IBindCardPerformer {

    BindCardResult tryBindCard(TryBindCardParams tryBindCardParams);

    BindCardResult confirmBindCard(TryBindCardParams tryBindCardParams);

    BindCardResult queryBindCardResult(TryBindCardParams tryBindCardParams);


}
