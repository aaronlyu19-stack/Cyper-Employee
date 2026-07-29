package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.req.DebitCardReq;
import cn.caijiajia.hbloandeal.common.resp.DefaultCardPageQueryResp;

public interface ICardManagerService {

    DebitCardListVo getDebitCardList(String assetId, String bank, String type, String productType,String queryScene);

    /**
     * 默认还款卡设置页展示信息
     *
     * @param cardId
     * @return
     */
    DefaultCardPageQueryResp defaultCardPageQuery(String cardId);
}
