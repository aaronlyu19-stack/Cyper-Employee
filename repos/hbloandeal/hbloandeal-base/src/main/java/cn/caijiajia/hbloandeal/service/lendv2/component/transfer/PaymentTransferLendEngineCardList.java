package cn.caijiajia.hbloandeal.service.lendv2.component.transfer;

import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.constant.BankSupportCode;
import cn.caijiajia.paymentengine.common.enums.UnSupportCode;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import org.apache.commons.collections4.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * paymentEngine转lendEngine CardList
 *
 * @author sjh
 * @date 2022/1/13 5:51 PM
 */
public class PaymentTransferLendEngineCardList implements Transfer<List<CardInfoVo>, List<UserCardBo>> {

    @Override
    public List<UserCardBo> transfer(List<CardInfoVo> cardList) {
        if (CollectionUtils.isEmpty(cardList)) {
            return new ArrayList<>();
        }
        List<UserCardBo> userCardBoList = new ArrayList<>();
        for (CardInfoVo cardInfoVo : cardList) {
            UserCardBo userCardBo = new UserCardBo();
            userCardBo.setCardId(cardInfoVo.getCardId());
            userCardBo.setBankName(cardInfoVo.getBankName());
            userCardBo.setShortCardNo(shortNo(cardInfoVo));
            userCardBo.setCardNo(cardInfoVo.getCardNo());
            userCardBo.setIsDefault(isDefault(cardInfoVo));
            userCardBo.setCardType(cn.caijiajia.card.common.constant.CardType.valueOf(cardInfoVo.getCardType()));
            userCardBo.setBankSupportCode(supportCode(cardInfoVo));
            userCardBo.setCreatedAt(cardInfoVo.getCardCreateAt());
            userCardBo.setUpdatedAt(cardInfoVo.getCardUpdateAt());
            userCardBoList.add(userCardBo);
        }
        return userCardBoList;
    }

    private boolean isDefault(CardInfoVo cardInfoVo) {
        return cardInfoVo.getBankDefaultCard() || cardInfoVo.getHbDefaultCard();
    }

    private String shortNo(CardInfoVo cardInfoVo) {
        String cardNo = cardInfoVo.getCardNo();
        if (StringUtil.isNotEmpty(cardNo)) {
            return cardNo.substring(cardNo.length() - 4, cardNo.length());
        }
        return null;
    }

    private BankSupportCode supportCode(CardInfoVo cardInfoVo) {
        if (cardInfoVo.getSupported()) {
            return BankSupportCode.SUPPORT;
        }

        UnSupportCode unSupportCode = UnSupportCode.valueOf(cardInfoVo.getUnSupportCode());
        if (unSupportCode.equals(UnSupportCode.BANK_NOT_SUPPORT)) {
            return BankSupportCode.BANK_GATEWAY_NOT_SUPPORT;
        }

        return BankSupportCode.NON_PERSONAL_CARD;
    }
}
