package cn.caijiajia.hbloandeal.service.card.bind;

import cn.caijiajia.hbloandeal.bo.card.CardV2BindResultBo;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 上午10:39 2018/3/20
 * @Description:
 */
public interface ICardV2BindNode {

    /**
     * 绑卡V2版本
     *
     * @param cardV2BindReq
     * @return
     * @throws Exception
     */
    CardV2BindResultBo bindCard(CardV2BindReq cardV2BindReq) throws Exception;
}
