package cn.caijiajia.lendengine.configuration;

import lombok.Data;

/**
 * @Auther: houjun
 * @Date: 2018/10/29 16:26
 * @Description:
 */
@Data
public class SeamlessRouteUseCacheConfig {

    private int useCacheSwitch = 0;
    private int expireInterval = 120;
}
