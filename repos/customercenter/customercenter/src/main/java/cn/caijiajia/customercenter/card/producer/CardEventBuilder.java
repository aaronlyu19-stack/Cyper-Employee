package cn.caijiajia.customercenter.card.producer;

import cn.caijiajia.customercenter.base.enums.CardEventType;
import cn.caijiajia.customercenter.base.req.card.CardMobileUpdateReq;
import cn.caijiajia.customercenter.base.req.card.CardPutReq;
import cn.caijiajia.customercenter.base.resp.CardEventDto;
import cn.caijiajia.customercenter.card.po.Card;
import lombok.experimental.UtilityClass;
import org.springframework.beans.BeanUtils;

import java.util.Date;

/**
 * 客户事件构建器
 *
 * @author 付晓飞
 * @date 2025/1/8 16:13
 */
@UtilityClass
public class CardEventBuilder {

    /**
     * 银行卡绑定事件
     *
     * @param cardPutReq 银行卡绑定请求
     * @param card  银行卡信息
     * @return 银行卡绑定事件
     */
    public CardEventDto cardCreateEvent(CardPutReq cardPutReq, Card card) {
        CardEventDto eventDto = new CardEventDto();
        BeanUtils.copyProperties(cardPutReq, eventDto);
        eventDto.setEventSerial(cardPutReq.getBizSerial());
        eventDto.setCustomerNo(card.getCustomerNo());
        eventDto.setEventTime(new Date());
        eventDto.setEventType(CardEventType.BIND_CARD);
        eventDto.setCardId(card.getCardId());
        return eventDto;
    }

    /**
     * 银行卡绑定手机号变更事件
     *
     * @param cardMobileUpdateReq 银行卡绑定手机号变更请求
     * @param card  银行卡信息
     * @return 银行卡绑定手机号变更事件
     */
    public CardEventDto changeCardMobileEvent(CardMobileUpdateReq cardMobileUpdateReq, Card card) {
        CardEventDto eventDto = new CardEventDto();
        BeanUtils.copyProperties(card, eventDto);
        eventDto.setEventSerial(cardMobileUpdateReq.getBizSerial());
        eventDto.setCustomerNo(card.getCustomerNo());
        eventDto.setMobile(cardMobileUpdateReq.getMobile());
        eventDto.setEventTime(new Date());
        eventDto.setEventType(CardEventType.CHANGE_CARD_MOBILE);
        return eventDto;
    }

}
