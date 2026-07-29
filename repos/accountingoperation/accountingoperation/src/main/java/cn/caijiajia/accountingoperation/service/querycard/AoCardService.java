package cn.caijiajia.accountingoperation.service.querycard;

import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardInput;
import cn.caijiajia.accountingoperation.common.bo.querycard.QueryCardOut;

import java.util.List;

/**
 * 查询卡服务
 */
public interface AoCardService {

    List<QueryCardOut> getAllDebitCard(QueryCardInput cardQueryInput);

}
