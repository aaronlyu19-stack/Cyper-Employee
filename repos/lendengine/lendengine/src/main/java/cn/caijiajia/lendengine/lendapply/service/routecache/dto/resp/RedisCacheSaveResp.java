package cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedisCacheSaveResp {
    /**
     * 缓存 Key
     */
    private String cacheKey;

    private boolean success;

    private String failMsg;

}
