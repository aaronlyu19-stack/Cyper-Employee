package cn.caijiajia.hbloandeal.service.card.unbind;

import cn.caijiajia.hbloandeal.bo.card.CardUnBindBo;
import cn.caijiajia.hbloandeal.bo.card.CardUnBindResultBo;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午3:35 2018/1/31
 * @Description:
 */
public interface ICardUnBindV2Node {

    /**
     * 解绑卡
     *
     * @param unBindCardReq
     * @return
     */
    CardUnBindResultBo unBindCard(CardUnBindBo unBindCardReq) throws Exception;
}
