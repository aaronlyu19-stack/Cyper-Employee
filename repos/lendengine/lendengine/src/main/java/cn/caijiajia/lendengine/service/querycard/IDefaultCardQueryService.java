package cn.caijiajia.lendengine.service.querycard;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.lendengine.bo.CardDom;

import java.util.Map;

/**
 * @author jiangweifeng
 * @date:
 * @desc: 默认卡处理接口类
 */
public interface IDefaultCardQueryService {

    /**
     * 获取用户还呗默认卡信息
     *
     * @param cardQueryInput
     * @param cardType
     * @return
     */
    CardDom getHBDefaultCard(CardQueryInput cardQueryInput, CardType cardType);

    /**
     * 获取用户还呗默认卡
     */
    DefaultDebitCardResp safetyFetchDefaultCard(DefaultDebitCardQueryReq req);

    /**
     * 获取用户还呗默认卡
     *
     * @param cardQueryInput
     * @return
     */
    Map<CardType, CardDom> getHBDefaultCards(CardQueryInput cardQueryInput);

    /**
     * 从BankGateway获取默认扣款卡信息
     *
     * @param uid
     * @param assetBank
     * @param assetProductId
     * @return
     */
    CardDom getBankGatewayDefaultDebitCard(String uid, String assetBank, String assetProductId);

}
