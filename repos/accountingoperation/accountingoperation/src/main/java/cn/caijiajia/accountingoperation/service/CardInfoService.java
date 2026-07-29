package cn.caijiajia.accountingoperation.service;

import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfo;
import cn.caijiajia.accountingoperation.common.bo.querycard.FeatureTag;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.integration.CardProxy;
import cn.caijiajia.accountingoperation.integration.CardEngineProxy;
import cn.caijiajia.accountingoperation.integration.ChannelcoreProxy;
import cn.caijiajia.accountingoperation.integration.FeatureHubProxy;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.cardengine.common.resp.DefaultCreditCardResp;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.card.QueryCardResponse;
import cn.caijiajia.featurehub.common.req.FeatureValueReq;
import cn.caijiajia.featurehub.common.resp.FeatureValueResp;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.magicquery.constant.CallerStatusEnum;
import cn.caijiajia.magicquery.constant.CallerTypeEnum;
import cn.caijiajia.magicquery.pojo.CallerInfoReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureResultResp;
import cn.caijiajia.magicquery.service.FeatureIdTypeService;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description: 卡信息查询相关服务
 * @Date:Create: in 2024/4/8 10:55
 */
@Slf4j
@Service
public class CardInfoService {

    /**
     * 卡标签索引字段
     */
    private static final String CARD_IDTYPE = "CRD_ID";

    @Autowired
    private CardProxy cardProxy;
    @Autowired
    private CardEngineProxy cardEngineProxy;
    @Autowired
    private FeatureHubProxy featureHubProxy;
    @Autowired
    private Configs deductConfigs;
    @Autowired
    private ChannelcoreProxy channelcoreProxy;

    @Autowired
    private FeatureIdTypeService featureIdTypeService;

    /**
     * 查询用户所有卡信息
     * @param uid
     * @return
     */
    public List<CardInfo> queryCardInfos(String uid) {
        // 查询用户绑卡和默认卡信息
        List<CardVo> cards = cardProxy.getCards(uid);
        DefaultDebitCardResp defaultDebitCardResp = cardEngineProxy.fetchDefaultDebitCard(uid);
        List<CardInfo> cardInfoItemList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(cards)) {
            // 获取用户下api绑卡的所有签约状态
            Map<String, Boolean> apiCardBindStatusMap = this.getApiCardBindStatusMap(uid, cards);
            cards.forEach(cardVo -> {
                CardInfo cardInfoItem = new CardInfo();
                cardInfoItem.setCardId(cardVo.getCardId());
                cardInfoItem.setCardType(cardVo.getCardType().name());
                cardInfoItem.setIsAddFunction(checkCardBindStatus(cardVo.getFunctions()));
                cardInfoItem.setIsDefaultCard(checkCardDefaultStatus(cardVo.getCardId(), defaultDebitCardResp, null));
                cardInfoItem.setFunctions(this.convertChannel(cardVo.getCardId(), cardVo.getFunctions(), apiCardBindStatusMap));
                cardInfoItem.setBankName(cardVo.getBankName());
                List<String> cardFeature = FeatureTag.getCardFeatures();
                enhanceFeature(cardVo, cardInfoItem, cardFeature, uid);
                cardInfoItemList.add(cardInfoItem);
            });
        }
        log.info("uid:{}, cardInfoItemList:{}", uid, JSON.toJSONString(cardInfoItemList));
        return cardInfoItemList;
    }

    /**
     * 获取卡信息
     * @param cardVo cardVo
     * @param cardInfoItem cardInfoItem
     * @param cardFeature cardFeature
     * @param uid uid
     */
    public void enhanceFeature(CardVo cardVo, CardInfo cardInfoItem, List<String> cardFeature, String uid) {
        if (CollectionUtils.isNotEmpty(cardFeature)) {
            boolean checkSDKSwitch = featureHubProxy.checkSDKSwitch(uid);
            if (checkSDKSwitch) {
                enhanceFeatureNew(cardVo, cardInfoItem, cardFeature);
            }else {
                enhanceFeatureOld(cardVo, cardInfoItem, cardFeature);
            }
        }
    }



    private void enhanceFeatureOld(CardVo cardVo, CardInfo cardInfoItem, List<String> cardFeature) {
        FeatureValueReq featureValueReq = new FeatureValueReq();
        featureValueReq.setIdType(CARD_IDTYPE);
        featureValueReq.setFeatureList(Joiner.on(",").join(cardFeature));
        featureValueReq.setIdentifier(cardVo.getCardId());
        FeatureValueResp featureValue = featureHubProxy.getFeatureValue(featureValueReq);
        if (featureValue != null && CollectionUtils.isNotEmpty(featureValue.getData())) {
            featureValue.getData().stream()
                    .filter(map -> cardVo.getCardId().equals(map.get(CARD_IDTYPE)))
                    .findFirst().ifPresent(map -> {
                        cardInfoItem.setOffCrdSigAgr(map.get(FeatureTag.OFF_CRD_SIG_AGR.getCode()));
                        cardInfoItem.setOffCrdSigTim(map.get(FeatureTag.OFF_CRD_SIG_TIM.getCode()));
                    });
        }
    }

    private void enhanceFeatureNew(CardVo cardVo, CardInfo cardInfoItem, List<String> cardFeature) {
        Map<String, Object> param = Maps.newHashMap();
        param.put(featureIdTypeService.valueOf(CARD_IDTYPE).getObtainField(),cardVo.getCardId());
        FetchFeatureReq req = FetchFeatureReq.builder()
                .callerInfo(CallerInfoReq.builder()
                        .callerType(CallerTypeEnum.SYSTEM)
                        .callerStatus(CallerStatusEnum.NORMAL_RUN)
                        .build())
                .featureKeyList(cardFeature)
                .bizSerial(UUID.randomUUID().toString())
                .param(param)
                .build();
        Map<String, FetchFeatureResultResp> respMap = featureHubProxy.getFeatureValue(req);
        String offCrdSigAgr = String.valueOf(featureHubProxy.getFeatureValue(respMap, FeatureTag.OFF_CRD_SIG_AGR.getCode()));
        String offCrdSigTim = String.valueOf(featureHubProxy.getFeatureValue(respMap, FeatureTag.OFF_CRD_SIG_TIM.getCode()));
        cardInfoItem.setOffCrdSigAgr(offCrdSigAgr);
        cardInfoItem.setOffCrdSigTim(offCrdSigTim);
    }


    public CardBo getCardsByCardId(String cardId) {
        CardWrapper card = cardProxy.getCard(cardId);
        if (Objects.isNull(card)) {
            return null;
        }
        return JSON.parseObject(JSONObject.toJSONString(card.getCard()), CardBo.class);
    }

    /**
     * 如果存在卡绑定了api渠道,则获取用户下api绑卡的所有签约状态
     *
     * @param uid
     * @param cards
     * @return
     */
    private Map<String, Boolean> getApiCardBindStatusMap(String uid, List<CardVo> cards) {
        Map<String, Boolean> apiCardBindStatusMap = null;
        if (deductConfigs.getApiCardCheck() > 0) {
            // 加载出所有卡绑定的渠道
            List<String> allFunctions = cards.stream()
                    .map(CardVo::getFunctions)
                    .flatMap(Collection::parallelStream)
                    .map(Function::name).distinct()
                    .collect(Collectors.toList());
            // 当卡绑定的渠道包含api渠道时查询api绑卡信息再次确认
            if (CollectionUtils.isNotEmpty(CollectionUtils.intersection(allFunctions, deductConfigs.getApiChannels()))) {
                final QueryCardResponse channelCardInfo = channelcoreProxy.getChannelCardInfo(uid);
                if (channelCardInfo != null && CollectionUtils.isNotEmpty(channelCardInfo.getBankCardList())) {
                    apiCardBindStatusMap = Maps.newHashMap();
                    final List<QueryCardResponse.CardResponse> bankCardList = channelCardInfo.getBankCardList();
                    // 获取api用户下所有绑卡信息,并按 key = cardId+channel, value = signStatus分组
                    // 只要签约了就可以扣
                    final Map<String, List<QueryCardResponse.CardResponse>> cardMap = bankCardList.stream()
                            .filter(cardResponse -> StringUtils.isNoneBlank(cardResponse.getCardId(), cardResponse.getChannel()))
                            .collect(Collectors.groupingBy(cardResponse -> cardResponse.getCardId() + cardResponse.getChannel()))
                            ;
                    for (Map.Entry<String, List<QueryCardResponse.CardResponse>> entry : cardMap.entrySet()) {
                        final boolean signStatus = entry.getValue().stream().anyMatch(cardResponse -> cardResponse.getSignStatus() > 0);
                        apiCardBindStatusMap.put(entry.getKey(), signStatus);
                    }
                }
            }
        }
        return apiCardBindStatusMap;
    }

    /**
     * 映射绑卡渠道
     *
     * @param functions
     * @return
     */
    private List<String> convertChannel(String cardId, List<Function> functions, Map<String, Boolean> apiCardBindStatusMap) {
        // api渠道的绑卡再次校验
        if (apiCardBindStatusMap != null && CollectionUtils.isNotEmpty(functions)) {
            // function不在api渠道内或者在渠道内的要签约成功
            return functions.stream()
                    .map(Function::name)
                    .filter(channel -> {
                        if (!deductConfigs.getApiChannels().contains(channel)) {
                            return true;
                        }
                        if (!Boolean.TRUE.equals(apiCardBindStatusMap.get(cardId + channel))) {
                            log.warn("api card not sign {} {}", cardId, channel);
                            return false;
                        }
                        return true;
                    })
                    .distinct()
                    .collect(Collectors.toList());
        }
        if (CollectionUtils.isNotEmpty(functions)) {
            return functions.stream().map(Function::name).collect(Collectors.toList());
        }
        return null;
    }

    /**
     * 判断卡是否绑定还呗
     *
     * @param functions
     * @return
     */
    private String checkCardBindStatus(List<Function> functions) {
        if (CollectionUtils.isNotEmpty(functions) && functions.contains(Function.BALANCE_TRANSFER)) {
            return Indicator.Y.name();
        }
        return Indicator.N.name();
    }

    /**
     * 判断卡是否是默认卡
     *
     * @param cardId                卡ID
     * @param defaultDebitCardResp  默认借记卡
     * @param defaultCreditCardResp 默认信用卡
     * @return
     */
    private String checkCardDefaultStatus(String cardId, DefaultDebitCardResp defaultDebitCardResp, DefaultCreditCardResp defaultCreditCardResp) {
        if (defaultDebitCardResp != null && cardId.equals(defaultDebitCardResp.getCardId())) {
            return Indicator.Y.name();
        }
        if (defaultCreditCardResp != null && cardId.equals(defaultCreditCardResp.getCardId())) {
            return Indicator.Y.name();
        }
        return Indicator.N.name();
    }
}
