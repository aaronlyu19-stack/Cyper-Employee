package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author: 黄昊
 * @date: 2025/11/4 1:47 PM
 * @description: trylend预加载配置
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreloadTryLendConfig {


    /**
     * 缓存过期时间
     */
    private long cacheExpireSeconds = 60;

    /**
     * 分布式锁超时时间(单位毫秒) - 足够执行tryLend逻辑
     */
    private long lockTimeoutTimeMills = 300;

    /**
     * 单位毫秒
     * 加锁时间，超过加锁时间自动释放锁
     */
    private long lockLeaseTimeMills = 100;

}
