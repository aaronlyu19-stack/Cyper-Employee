package cn.caijiajia.paymentengine.service.card;

import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.request.CardTransReq;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.vo.CardTransVo;
import cn.caijiajia.paymentengine.service.bo.CardInfoBo;
import cn.caijiajia.paymentengine.service.bo.DefaultCardBo;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/08 14:42
 */
public interface ICardDataService {

    PagingResult<CardTransVo> getCardTransList(CardTransReq cardTransReq);

    List<CardInfoBo> getCardInfoList(CardInfoReq cardInfoReq);

    List<DefaultCardBo> getDefaultDebitCardList(DefaultDebitCardReq defaultDebitCardReq);

    void removeDefaultDebitCard(String uid);
}
