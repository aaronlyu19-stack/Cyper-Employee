package cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LendRouteCacheFetchResp {

    /**
     * 缓存 Key
     */
    private String cacheKey;

    /**
     * 缓存响应
     */
    private LendRouteCacheResp cacheResp;
}
