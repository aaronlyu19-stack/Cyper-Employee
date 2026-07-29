package cn.caijiajia.hbloandeal.service.card.setcard;

import cn.caijiajia.hbloandeal.bo.card.CardV2SetResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午2:12 2018/3/22
 * @Description:
 */
public interface ICardV2SetNode {

    /**
     * 设置默认卡
     *
     * @param setCardReq
     * @return
     */
    CardV2SetResultBo setCard(CardV2SetCardReq setCardReq) throws Exception;
}
