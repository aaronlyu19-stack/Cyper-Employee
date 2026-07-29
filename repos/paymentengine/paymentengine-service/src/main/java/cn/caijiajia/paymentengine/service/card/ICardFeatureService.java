package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/08 11:50
 */
public interface ICardFeatureService {

    boolean insert(CardFeature cardFeature);

    CardFeature getByCardIdAndFeatureKey(String cardId,String featureKey,Boolean featureValue);

    List<CardFeature> getByCardIdListAndFeatureKey(List<String> cardIdList, String featureKey,Boolean featureValue);

    List<CardFeature> getByCardIdAndFeatureKeyList(String cardId, List<String> featureKeyList,Boolean featureValue);

    void deleteById(Long id);

    void bindDefaultCard(List<CardFeature> updCardFeatureList,List<CardFeature> insertCardFeatureList);

    List<CardFeature> getByUidAndFeatureKey(String uid, String featureKey,Boolean featureValue);
    List<CardFeature> getByUidAndFeatureKeyList(String uid, List<String> featureKeyList,Boolean featureValue);

    void updById(CardFeature cardFeature);
}
