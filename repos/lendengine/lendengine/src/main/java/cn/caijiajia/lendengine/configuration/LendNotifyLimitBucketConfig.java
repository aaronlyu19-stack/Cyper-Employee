package cn.caijiajia.lendengine.configuration;

import lombok.Data;

@Data
public class LendNotifyLimitBucketConfig {

    /**
     * 资方名称
     */
    private String bank;

    /**
     * 限流桶名称
     */
    private String bucketName;

}
