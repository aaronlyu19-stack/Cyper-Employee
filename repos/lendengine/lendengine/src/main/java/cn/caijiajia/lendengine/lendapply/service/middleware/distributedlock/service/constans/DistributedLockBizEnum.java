package cn.caijiajia.lendengine.lendapply.service.middleware.distributedlock.service.constans;

import lombok.Getter;

/**
 * 分布式锁业务枚举
 *
 * @author limingliang
 */
public enum DistributedLockBizEnum {

    /**
     * 借款提交入口幂等
     */
    BIZFLOW_CONCURRENCY("bizflow_concurrency", "bizFlow流程并发执行"),
    ;

    /**
     * 分布式锁的key
     */
    @Getter
    private final String key;

    /**
     * 分布式锁的描述
     */
    @Getter
    private final String caption;

    DistributedLockBizEnum(String key, String caption) {
        this.key = key;
        this.caption = caption;
    }

}
