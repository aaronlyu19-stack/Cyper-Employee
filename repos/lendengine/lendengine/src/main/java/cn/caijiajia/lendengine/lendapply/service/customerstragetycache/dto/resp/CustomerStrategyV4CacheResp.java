package cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp;

import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class CustomerStrategyV4CacheResp extends CustomerStrategyV4CacheRedisDto {

    /**
     * 缓存状态
     */
    private LendRouteCacheStatusEnum cacheStatus;

    /**
     * 结果描述
     */
    private String statusDesc;

}
