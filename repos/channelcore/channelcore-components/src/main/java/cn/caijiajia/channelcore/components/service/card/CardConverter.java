package cn.caijiajia.channelcore.components.service.card;


import cn.caijiajia.channelcore.components.domain.UserCardInfoBo;
import cn.caijiajia.channelcore.constants.enums.CardTypeEnum;
import cn.caijiajia.channelcore.repository.entity.BindCard;
import cn.hutool.core.lang.UUID;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author xiayu
 */
@Service
public class CardConverter {

  public BindCard convertToBusBindCard(UserCardInfoBo cardInfoBo) {
    BindCard busBindCard = new BindCard();
    busBindCard.setSerial(UUID.randomUUID().toString());
    busBindCard.setChannel(cardInfoBo.getCardChannel());
    busBindCard.setCuid(cardInfoBo.getOpenId());
    busBindCard.setUid(cardInfoBo.getUid());
    busBindCard.setIdNo(cardInfoBo.getCertificateNo());
    busBindCard.setMobile(cardInfoBo.getBankMobile());
    busBindCard.setName(cardInfoBo.getUserName());
    busBindCard.setBankCardNo(cardInfoBo.getCardNo());
    busBindCard.setCardId(cardInfoBo.getCardId());
    busBindCard.setCardType(Optional.ofNullable(cardInfoBo.getCardType()).map(CardTypeEnum::name).orElse(null));
    busBindCard.setBankName(cardInfoBo.getBankName());
    return busBindCard;
  }

}
