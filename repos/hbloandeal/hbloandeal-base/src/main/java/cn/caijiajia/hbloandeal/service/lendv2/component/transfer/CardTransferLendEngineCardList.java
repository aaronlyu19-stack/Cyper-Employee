package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

import cn.caijiajia.card.common.resp.CardBriefsResp;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * card转lendEngine CardList
 *
 * @author cyt
 * @date 2023/5/31 5:51 PM
 */
public class CardTransferLendEngineCardList implements Transfer<List<CardBriefsResp.CardBrief>, List<UserCardBo>> {

    @Override
    public List<UserCardBo> transfer(List<CardBriefsResp.CardBrief> cardList) {
        if (CollectionUtils.isEmpty(cardList)) {
            return new ArrayList<>();
        }
        List<UserCardBo> userCardBoList = new ArrayList<>();
        for (CardBriefsResp.CardBrief cardBrief : cardList) {
            UserCardBo userCardBo = new UserCardBo();
            userCardBo.setCardId(cardBrief.getCardId());
            userCardBo.setBankName(cardBrief.getBankName());
            userCardBo.setShortCardNo(shortNo(cardBrief));
            userCardBo.setCardNo(cardBrief.getCardNo());
            userCardBo.setIsDefault(false);
            userCardBo.setCardType(cardBrief.getCardType());
            userCardBo.setCardNo(cardBrief.getCardNo());
            userCardBo.setCreatedAt(cardBrief.getCreatedAt());
            userCardBo.setUpdatedAt(cardBrief.getUpdatedAt());
            userCardBoList.add(userCardBo);
        }
        return userCardBoList;
    }

    private String shortNo(CardBriefsResp.CardBrief cardBrief) {
        String cardNo = cardBrief.getCardNo();
        if (StringUtil.isNotEmpty(cardNo)) {
            return cardNo.substring(cardNo.length() - 4, cardNo.length());
        }
        return null;
    }
}
