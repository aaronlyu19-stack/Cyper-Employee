package cn.caijiajia.paymentengine.service.card;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/04/07 16:32
 */
public interface IDefaultCardService {

    void bindDefaultCard(String uid,String cardId,String featureKey);
}
