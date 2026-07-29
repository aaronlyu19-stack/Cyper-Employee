package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.paymentengine.domain.bo.card.CardFeature;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.service.card.ICardFeatureService;
import cn.caijiajia.paymentengine.service.card.IDefaultCardService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/04/07 16:33
 */
@Service
@Slf4j
public class DefaultCardServiceImpl implements IDefaultCardService {

    @Autowired
    private ICardClient cardClient;
    @Autowired
    private ICardFeatureService cardFeatureService;
    /**
     * 设置默认卡
     * 1、获取uid下所有卡，查询这些卡是否存在该featureKey的记录。
     * 2、过滤卡id不等于当前cardId后存在属性为true的记录，则置为false。
     * 3、如果当前cardId也存在，则更新属性为true。
     * 4、如果当前cardId不存在则插入新记录。
     * @param uid
     * @param cardId
     * @param featureKey
     */
    @Override
    public void bindDefaultCard(String uid, String cardId, String featureKey) {
        CardsWrapper cardsWrapper = cardClient.getCardList(uid);
        if(cardsWrapper == null || CollectionUtils.isEmpty(cardsWrapper.getCards())){
            return;
        }
        List<String> cardIdList = cardsWrapper.getCards().stream().map(CardVo::getCardId).collect(Collectors.toList());
        List<CardFeature> cardFeatureList = cardFeatureService.getByCardIdListAndFeatureKey(cardIdList, featureKey, null);
        //该uid下所有卡都无此featureKey记录，直接插入新数据
        if(CollectionUtils.isEmpty(cardFeatureList)){
            CardFeature cardFeature = CardFeature.builder().cardId(cardId).uid(uid)
                    .featureKey(featureKey).featureValue(Boolean.TRUE.toString()).build();
            cardFeatureService.insert(cardFeature);
            return;
        }

        List<CardFeature> updCardFeatureList = Lists.newArrayList();
        List<CardFeature> insertCardFeatureList = Lists.newArrayList();
        List<CardFeature> needFalseCardFeatureList = cardFeatureList.stream().filter(item -> !item.getCardId().equals(cardId))
                .filter(item -> "true".equals(item.getFeatureValue())).collect(Collectors.toList());
        //同featureKey存在为true的其他卡记录，置为false
        if(CollectionUtils.isNotEmpty(needFalseCardFeatureList)){
            needFalseCardFeatureList.forEach(item ->{
                updCardFeatureList.add(CardFeature.builder()
                        .cardId(item.getCardId())
                        .featureKey(featureKey)
                        .featureValue(Boolean.FALSE.toString()).build());
            });
        }
        List<CardFeature> sameCardFeatureList = cardFeatureList.stream().filter(item -> item.getCardId().equals(cardId)).collect(Collectors.toList());
        //该cardid已存在同featureKey记录，更新为true
        if(CollectionUtils.isNotEmpty(sameCardFeatureList)){
            sameCardFeatureList.forEach(item ->{
                updCardFeatureList.add(CardFeature.builder()
                        .cardId(item.getCardId())
                        .featureKey(featureKey)
                        .featureValue(Boolean.TRUE.toString()).build());
            });
        } else {
            insertCardFeatureList.add(CardFeature.builder()
                    .uid(uid)
                    .cardId(cardId)
                    .featureKey(featureKey)
                    .featureValue(Boolean.TRUE.toString()).build());
        }
        cardFeatureService.bindDefaultCard(updCardFeatureList,insertCardFeatureList);
    }
}
