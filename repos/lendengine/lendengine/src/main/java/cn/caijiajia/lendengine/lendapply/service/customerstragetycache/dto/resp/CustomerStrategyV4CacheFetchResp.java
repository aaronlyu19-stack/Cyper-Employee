package cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp;

import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class CustomerStrategyV4CacheFetchResp {

    /**
     * 缓存 Key
     */
    private String cacheKey;

    /**
     * 缓存响应
     */
    private CustomerStrategyV4CacheResp cacheResp;
}
