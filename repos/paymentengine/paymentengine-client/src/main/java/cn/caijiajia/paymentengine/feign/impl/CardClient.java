package cn.caijiajia.paymentengine.feign.impl;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.req.PreBindCardForm;
import cn.caijiajia.card.common.req.UpdateCardMobileReq;
import cn.caijiajia.card.common.resp.*;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.CustomerFeignClientProxy;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.wrapper.card.CardBinWrapper;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @version 1.0.0
 * @date 2021/10/12
 */
@Component
@Slf4j
public class CardClient implements ICardClient {
    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private CardUserFeignClient cardUserFeignClient;
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private CustomerFeignClientProxy customerFeignClientProxy;
    @Autowired
    private PaymentEngineConfigFunctions paymentEngineConfigFunctions;

    @Override
    public CardBinWrapper getCardBin(String cardNo, String cardType,Boolean validateLength) {
        try {
            CardBinVo cardBinVo;
            if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.GET_CARD_BIN_GRAY_CC,CommonConst.OPEN_GRAY_CC)){
                cardBinVo = customerCardFeignClientProxy.getCardBin(cardNo, StringUtils.isBlank(cardType) ? null : Enums.getIfPresent(CardType.class, cardType).orNull(), validateLength);
            } else {
                cardBinVo = cardFeignClient.getCardBin(cardNo, StringUtils.isBlank(cardType) ? null : Enums.getIfPresent(CardType.class, cardType).orNull(), validateLength);
            }
            return CardBinWrapper.convert(cardBinVo);
        } catch (Exception ignored) {
        }
        return null;
    }

    @Override
    public CardWrapper getCardByCardNoAndUid(String cardNo, String uid,Boolean withPre) {
        if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.GET_CARD_BY_CARD_NO_GRAY_CC,uid)){
            return customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, withPre, Boolean.FALSE);
        }
        return cardFeignClient.getCardByCardNo(cardNo,uid,withPre);
    }

    /**
     * 绑卡 - 针对未实名认证用户
     * 在该场景中允许同一张卡被不同用户绑定，并生成不一致的cardId
     * 该绑卡不影响实名认证后的重新绑卡
     * @param cardForm
     * @return
     */
    public PutCardResp preBindCard(PreBindCardForm cardForm) {
        return cardFeignClient.preBindCard(cardForm);
    }

    @Override
    public PutCardResp bindCard(CardForm cardForm) {
        return cardFeignClient.putCard(cardForm);
    }

    @Override
    public CardWrapper getCard(String cardId) {
        return cardFeignClient.getCard(cardId);
    }

    /**
     * 根据卡id获取卡信息
     * @param uid 用户标识
     * @param cardId 卡ID
     * @return 卡信息
     */
    @Override
    public CardWrapper getCard(String uid,String cardId) {
        if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.GET_CARD_BY_ID_GRAY_CC,uid)){
            return customerCardFeignClientProxy.getCardByCardId(uid,cardId);
        }
        return cardFeignClient.getCard(cardId);
    }

    @Override
    public void updateCardMobile(UpdateCardMobileReq req) {
        cardFeignClient.updateCardMobile(req);
    }

    /**
     * 根据uid获取用户实名信息
     * @param uid
     * @return
     */
    public UserRealInfo getUserRealInfo(String uid) {
        if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.GET_USER_REAL_INFO_GRAY_CC,uid)){
            return customerFeignClientProxy.getUserRealInfoByUid(uid);
        }
        return cardUserFeignClient.getUserInfoByUid(uid);
    }

    /**
     * 根据uid获取用户卡,包含预绑卡
     * @param uid
     * @return
     */
    public CardBriefsResp getCardListByUid(String uid){
        return cardFeignClient.getCardBriefs(uid);
    }

    /**
     * 根据uid获取用户卡,不包含预绑卡
     * @param uid
     * @return
     */
    public CardsWrapper getCardList(String uid){
        if(paymentEngineConfigFunctions.checkGrayCCUid(CommonConst.GET_CARD_LIST_GRAY_CC,uid)){
            return customerCardFeignClientProxy.getCards(uid,null,null,null,null);
        }
        return cardFeignClient.getCards(uid,null,null,null,null);
    }


    @Override
    public CardWrapper getCardByCardNo(String cardNo){
        return cardFeignClient.getCardByCardNo(cardNo,null,null);
    }

}
