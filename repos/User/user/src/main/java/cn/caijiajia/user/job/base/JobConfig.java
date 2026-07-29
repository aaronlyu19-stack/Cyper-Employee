package cn.caijiajia.user.job.base;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

@Data
public class JobConfig {
    /**
     * 开始范围
     */
    private String startRangeValue;
    /**
     * 结束范围
     */
    private String endRangeValue;

    /**
     * 最大任务大小
     */
    private int limitCount;
    /**
     * 并发数
     */
    private int concurrentSize;

    /**
     * 分片数量
     */
    @JSONField(deserialize = false)
    private int shardingTotal;

    /**
     * 当前分片ID
     */
    @JSONField(deserialize = false)
    private int shardingItem;
}
