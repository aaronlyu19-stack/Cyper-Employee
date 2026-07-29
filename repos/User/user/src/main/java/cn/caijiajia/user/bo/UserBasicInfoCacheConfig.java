package cn.caijiajia.user.bo;

import lombok.Data;

/**
 * Created by maoxiaofeng on 2020/2/26.
 */
@Data
public class UserBasicInfoCacheConfig {

    /**
     * 缓存时间
     */
    private Integer basicInfoCacheTime;

    private Integer breakdownCacheTime;
}
