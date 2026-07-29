package cn.caijiajia.hbloandeal.service.card.query;


import cn.caijiajia.hbloandeal.bo.card.CardQueryBo;
import cn.caijiajia.hbloandeal.bo.card.CardQueryResultBo;

/**
 * @Author: Panyuanyuan
 * @Date: Created in 下午5:52 2018/2/1
 * @Description:
 */
public interface ICardQueryNode {



    /**
     * 查询卡列表: 信用卡 + 储蓄卡
     *
     * @param cardQueryBo
     * @return
     */
    CardQueryResultBo queryCardList(CardQueryBo cardQueryBo) throws Exception;
}
