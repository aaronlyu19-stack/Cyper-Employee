package cn.caijiajia.lendengine.lendapply.service.routecache;

import cn.caijiajia.lendengine.lendapply.service.routecache.dto.req.LendRouteCacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.req.LendRouteCacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.LendRouteCacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp.RedisCacheSaveResp;

/**
 * @author limingliang
 */
public interface ILendRouteCacheOperation {

    LendRouteCacheFetchResp fetch(LendRouteCacheFetchReq req);

    RedisCacheSaveResp save(LendRouteCacheSaveReq req);


}
