package cn.caijiajia.lendengine.lendapply.service.customerstragetycache;

import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;

/**
 * @author limingliang
 */
public interface ICustomerStrategyV4CacheOperation {

    RedisCacheSaveResp save(CustomerStrategyV4CacheSaveReq req);

    CustomerStrategyV4CacheFetchResp fetch(CustomerStrategyV4CacheFetchReq req);

}
