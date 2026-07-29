package cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp;

import cn.caijiajia.campaignloan.common.resp.CommonResp;
import lombok.Data;

/**
 * @author limingliang
 */
@Data
public class CustomerStrategyV4CacheRedisDto {

    /**
     * 当前时间，格式：yyyy-MM-dd HH:mm:ss
     */
    private String dateTime;

    /**
     * 缓存结果
     */
    private CommonResp data;
}
