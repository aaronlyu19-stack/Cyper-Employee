package cn.caijiajia.hbloandeal.service.card.setcard;

import cn.caijiajia.hbloandeal.bo.card.CardV2SetResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午5:40 2018/3/22
 * @Description:
 */
@Slf4j
@Service
public class CardV2SetRepayDayFromLocalNode implements ICardV2SetNode {

    @Autowired
    private CardV2SetService cardV2SetService;

    @Override
    public CardV2SetResultBo setCard(CardV2SetCardReq setCardReq) throws Exception {
        return cardV2SetService.setCardCommon(setCardReq, "CardV2SetRepayDayFromLocalNode");
    }
}
