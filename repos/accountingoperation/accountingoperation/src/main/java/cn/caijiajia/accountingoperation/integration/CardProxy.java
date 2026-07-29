package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.util.CommonGrayUtil;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/8 11:10
 */
@Service
public class CardProxy {

    @Autowired
    private Configs configs;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    /**
     * 获取用户卡信息
     * @param uid uid
     * @return CardsWrapper
     */
    public CardsWrapper getCards(String uid, cn.caijiajia.card.common.constant.Function[] functions, CardType[] cardTypes, Boolean allStatus, Boolean withPre) {
        boolean switchOpen = getCustomerCardSdkChangeSwitchConfigBo(uid);
        if (switchOpen) {
            return customerCardFeignClientProxy.getCards(uid, functions, cardTypes, allStatus, withPre);
        } else {
            return cardFeignClient.getCards(uid, functions, cardTypes, allStatus, withPre);
        }
    }

    /**
     * 获取用户所有卡列表
     *
     * @param uid
     * @return
     */
    public List<CardVo> getCards(String uid) {
        CardsWrapper cardsWrapper = getCards(uid, null, null, true, null);
        if (cardsWrapper != null && CollectionUtils.isNotEmpty(cardsWrapper.getCards())) {
            return cardsWrapper.getCards();
        }
        return Lists.newArrayList();
    }

    /**
     * 根据卡id查询卡信息
     *
     * @param cardId
     * @return
     */
    public CardWrapper getCard(String cardId) {
        boolean switchOpen = getCustomerCardSdkChangeSwitchConfigBo(cardId);
        if (switchOpen) {
            return customerCardFeignClientProxy.getCardByCardId(null, cardId);
        } else {
            return cardFeignClient.getCard(cardId);
        }
    }

    /**
     * 重新试算校验调账金额是否是否灰度
     * @param uid uid
     * @return boolean
     */
    public boolean getCustomerCardSdkChangeSwitchConfigBo(String uid) {
        // 获取灰度配置
        CommonGraySwitchConfigBo configBo = configs.getCustomerCardSdkChangeSwitchConfigBo();
        // 判断是否在灰度内
        return CommonGrayUtil.inGray(configBo, uid);
    }

    /**
     * 获取卡信息
     * @param uid uid
     * @return CardBriefsResp
     */
    public CardBriefsResp getCardBriefs(String uid) {
        boolean switchOpen = getCustomerCardSdkChangeSwitchConfigBo(uid);
        if (switchOpen) {
            return customerCardFeignClientProxy.getCardBriefs(uid);
        } else {
            return cardFeignClient.getCardBriefs(uid);
        }
    }

    /**
     * 获取卡信息
     * @param cardNo cardNo
     * @param uid uid
     * @param withPre withPre
     * @return CardWrapper
     */
    public CardWrapper getCardByCardNo(String cardNo, String uid, Boolean withPre) {
        boolean switchOpen = getCustomerCardSdkChangeSwitchConfigBo(cardNo);
        if (switchOpen) {
            return customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, withPre, null);
        } else {
            return cardFeignClient.getCardByCardNo(cardNo, uid, withPre);
        }
    }


    /**
     * 获取卡信息
     * @param cardIdsForm cardNo
     * @return CardWrapper
     */
    public CardsWrapper getCardsByCardIds(CardIdsForm cardIdsForm) {
        boolean switchOpen = getCustomerCardSdkChangeSwitchConfigBo(null);
        if (switchOpen) {
            return customerCardFeignClientProxy.getCardByCardIds(null, cardIdsForm.getCardIds());
        } else {
            return cardFeignClient.getCardsByCardIds(cardIdsForm);
        }
    }
}
