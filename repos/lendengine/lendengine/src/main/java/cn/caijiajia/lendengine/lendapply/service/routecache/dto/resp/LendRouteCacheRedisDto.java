package cn.caijiajia.lendengine.lendapply.service.routecache.dto.resp;

import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class LendRouteCacheRedisDto {

    /**
     * 当前时间，格式：yyyy-MM-dd HH:mm:ss
     */
    private String dateTime;

    /**
     * 缓存结果
     */
    private LendRouteContextV3 data;
}
