package cn.caijiajia.paymentengine.service.cardbin;

import cn.caijiajia.paymentengine.domain.bo.cardbin.CardBinBo;

/**
 * @version 1.0.0
 * @date 2021/10/22
 */
public interface ICardBinService {

    CardBinBo getCardBin(String cardNo, String cardType,Boolean validateLength);

    CardBinBo getCardBin(String cardNo);

}
