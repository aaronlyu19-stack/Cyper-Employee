package cn.caijiajia.payment.client.feign;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.req.CardIdsForm;
import cn.caijiajia.card.common.resp.CardBinVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.common.resp.CardsWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.payment.client.wrapper.card.CardBinWrapper;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhangrong
 * @date 16/12/14
 */
@Component
@Slf4j
public class CardDelegator {

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    private final CardFeignClient cardFeignClient;

    public CardDelegator(CardFeignClient cardFeignClient) {
        this.cardFeignClient = cardFeignClient;
    }

    public CardBinWrapper getCardBin(String cardNo, String cardType, Boolean validateLength) {
        try {
            CardBinVo cardBinVo = customerCardFeignClientProxy.getCardBin(cardNo, Enums.getIfPresent(CardType.class, cardType).orNull(), validateLength);
            return CardBinWrapper.convert(cardBinVo);
        } catch (Exception ignored) {
        }
        return null;
    }

    @Deprecated
    public String queryBankName(String cardNo, String type) {
        CardBinVo cardBinVo = cardFeignClient.getCardBin(cardNo, CardType.valueOf(type), false);
        if (StringUtils.isNoneBlank(cardNo) && cardBinVo != null) {
            return cardBinVo.getBankName();
        }
        return null;
    }

    public CardInfo getCardInfo(String cardNo, String uid) {

        CardWrapper cardWrapper = customerCardFeignClientProxy.getCardByCardNo(cardNo, uid, null, Boolean.FALSE);

        if (Objects.isNull(cardWrapper)
                || Objects.isNull(cardWrapper.getCard())) {
            return null;
        }
        CardInfo cardInfo = new CardInfo();
        BeanUtils.copyProperties(cardWrapper.getCard(), cardInfo);
        return cardInfo;
    }

    /**
     * 根据cardId批量查询
     *
     * @param cardIdList
     * @return
     */
    public List<CardInfo> listCardInfo(List<String> cardIdList, String uid) {
        if (CollectionUtils.isEmpty(cardIdList)) {
            return Lists.newArrayList();
        }

        CardIdsForm cardIdsForm = new CardIdsForm();
        cardIdsForm.setCardIds(cardIdList);
        CardsWrapper cardsWrapper = customerCardFeignClientProxy.getCardByCardIds(uid, cardIdList);

        if (Objects.isNull(cardsWrapper)
                || CollectionUtils.isEmpty(cardsWrapper.getCards())) {
            return Lists.newArrayList();
        }

        List<CardInfo> cardInfoList = cardsWrapper.getCards().stream()
                .map(cardVo -> {
                    CardInfo cardInfo = new CardInfo();
                    cardInfo.mapCardVo2This(cardVo);
                    return cardInfo;
                })
                .collect(Collectors.toList());
        return cardInfoList;
    }


}
