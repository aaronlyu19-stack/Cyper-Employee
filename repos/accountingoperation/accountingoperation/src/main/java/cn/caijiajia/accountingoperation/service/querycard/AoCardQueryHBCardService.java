package cn.caijiajia.accountingoperation.service.querycard;

import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;

import java.util.List;

/**
 * 从还呗卡系统查询卡信息接口类
 */
public interface AoCardQueryHBCardService {

    /**
     * 从还呗卡系统查询卡信息
     * @param uid
     * @return
     */
    List<QueryCardOut> getAllDebitCards(String uid, String channel);

}
