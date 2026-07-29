package cn.caijiajia.channelcoreapi.api.job;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * job通用参数
 * @author xiayu
 */
@Setter
@Getter
@Builder
public class JobCommonBo {
    /**
     * 分片总数
     */
    Integer shardingTotal;

    /**
     * 当前分片数
     */
    Integer shardingItem;

    /**
     * 状态
     */
    private String handleStatus;

    /**
     * 批次的日期
     */
    private Date bizDate;

    /**
     * 每次查询的条数
     */
    private Integer limtCnt = 100;

    /**
     * 查询场景
     */
    private String scene;

    /**
     * 重试次数上限
     */
    private int retryLimit;

    /**
     * 指定流水号
     */
    private String bizSerial;


}
