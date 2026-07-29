package cn.caijiajia.lendengine.service.querycard;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.lendengine.bo.CardDom;

import java.util.Map;

/**
 * @author jiangweifeng
 * @date
 * @desc 卡查询接口
 */
public interface ICardQueryService {

    /**
     * 查询余额代偿卡列表信息:
     * 1、获取卡系统的卡信息
     * 2、过滤资金方支持的卡信息
     * 3、卡号脱敏
     *
     * @param cardQueryInput
     * @return
     */
    CardQueryOutput getBTCardList(CardQueryInput cardQueryInput);

    /**
     * 查询默认卡（借记卡、贷记卡）信息
     *
     * @param cardQueryInput
     * @return
     */
    Map<CardType, CardDom> getDefaultCard(CardQueryInput cardQueryInput);

    /**
     * 查询借款时的默认扣款卡信息
     *
     * @param cardQueryInput
     * @return
     */
    CardDom getLendDefaultDebitCard(CardQueryInput cardQueryInput);

}
