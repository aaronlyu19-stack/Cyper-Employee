package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.service.card.CardManageService;
import cn.caijiajia.loanproduct.common.constant.card.CardBindStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午11:05 2018/3/20
 * @Description:
 */
@Slf4j
@Service
public class CardV2BindToPreNode implements ICardV2BindNode {

    @Autowired
    private CardManageService cardManageService;

    @Autowired
    private CardV2BindToCardNode cardV2BindToCardNode;

    @Override
    public CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception {
        CardV2BindResultBo resultBo = new CardV2BindResultBo();
        resultBo.setStatus(CardBindStatusEnum.SUCCESS);
        resultBo.setNodeName("CardV2BindToPreNode");

        try {
            String cardId = cardV2BindToCardNode.newPutCard(cardV2BindReq);
            cardV2BindReq.setCardId(cardId);
        } catch (Exception e) {
            cardManageService.doException(e, resultBo);
        }

        return resultBo;
    }
}
