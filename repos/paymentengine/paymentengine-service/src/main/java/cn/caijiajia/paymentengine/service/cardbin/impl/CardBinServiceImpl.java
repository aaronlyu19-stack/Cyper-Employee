package cn.caijiajia.paymentengine.service.cardbin.impl;

import cn.caijiajia.paymentengine.common.constant.MessageTopic;
import cn.caijiajia.paymentengine.domain.bo.cardbin.CardBinBo;
import cn.caijiajia.paymentengine.feign.ICardClient;
import cn.caijiajia.paymentengine.feign.IPaymentClient;
import cn.caijiajia.paymentengine.service.cardbin.ICardBinService;
import cn.caijiajia.paymentengine.service.producer.MsgProducer;
import cn.caijiajia.paymentengine.wrapper.card.CardBinWrapper;
import cn.caijiajia.switchs.starter.core.SwitchContext;
import lombok.Setter;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0.0
 * @date 2021/10/22
 */
@Service
public class CardBinServiceImpl implements ICardBinService {

    @Setter
    @Autowired
    private IPaymentClient paymentClient;

    @Setter
    @Autowired
    private ICardClient cardClient;

    @Autowired
    private MsgProducer msgProducer;
    @Autowired
    private SwitchContext switchContext;

    /**
     * 发送卡bin消息开关
     */
    private static final String SEND_CARDBIN_MSG = "send_cardbin_msg";

    @Override
    public CardBinBo getCardBin(String cardNo, String cardType,Boolean validateLength) {
        CardBinBo cardBinBo;
        CardBinWrapper cardBin = cardClient.getCardBin(cardNo, cardType,validateLength);
        if(cardBin != null && StringUtils.isNotBlank(cardBin.getCardBin())){
            cardBinBo = CardBinWrapper.convert(cardBin);
            return cardBinBo;
        }
        cardBinBo = cn.caijiajia.paymentengine.wrapper.payment.CardBinWrapper.convert(paymentClient.getCardBin(cardNo));
        sendMsg(cardBinBo,cardType);
        return cardBinBo;
    }

    @Override
    public CardBinBo getCardBin(String cardNo) {
        // 查银联的卡bin
        return cn.caijiajia.paymentengine.wrapper.payment.CardBinWrapper.convert(paymentClient.getCardBin(cardNo));
    }

    public void sendMsg(CardBinBo cardBinBo, String cardType){
        if(cardBinBo != null && (StringUtils.isBlank(cardType) || (StringUtils.isNotBlank(cardType) && cardType.equals(cardBinBo.getCardType())))){
            // 将查到的卡bin发消息到卡系统，更新卡bin表
            if(BooleanUtils.isTrue(switchContext.getSwitch(SEND_CARDBIN_MSG,Boolean.class,true))){
                msgProducer.sendMessage(MessageTopic.EXCHANGE_CARD_BIN_RESULT,null,cardBinBo);
            }
        }
    }
}
