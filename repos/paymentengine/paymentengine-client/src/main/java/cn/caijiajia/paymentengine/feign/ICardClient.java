package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.card.common.req.CardForm;
import cn.caijiajia.card.common.req.PreBindCardForm;
import cn.caijiajia.card.common.req.UpdateCardMobileReq;
import cn.caijiajia.card.common.resp.*;
import cn.caijiajia.paymentengine.wrapper.card.CardBinWrapper;

/**
 * @version 1.0.0
 * @date 2021/10/12
 */
public interface ICardClient {

    CardBinWrapper getCardBin(String cardNo, String cardType,Boolean validateLength);

    CardWrapper getCardByCardNoAndUid(String cardNo,String uid,Boolean withPre);

    PutCardResp preBindCard(PreBindCardForm cardForm);

    PutCardResp bindCard(CardForm cardForm);

    CardWrapper getCard(String cardId);

    /**
     * 获取卡信息
     * @param uid 用户标识
     * @param cardId 卡id
     * @return 卡信息
     */
    CardWrapper getCard(String uid,String cardId);

    void updateCardMobile(UpdateCardMobileReq req);

    UserRealInfo getUserRealInfo(String uid);

    CardBriefsResp getCardListByUid(String uid);

    CardsWrapper getCardList(String uid);

    CardWrapper getCardByCardNo(String cardNo);
}
