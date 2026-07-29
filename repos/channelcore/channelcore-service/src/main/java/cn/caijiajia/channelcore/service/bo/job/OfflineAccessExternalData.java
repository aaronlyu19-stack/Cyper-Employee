package cn.caijiajia.channelcore.service.bo.job;

import lombok.Data;
import lombok.experimental.Accessors;


/**
 * 离线撞库任务执行参数
 *
 * @author liuchenglong
 * @date 2025-05-30 15:26
 */
@Data
@Accessors(chain = true)
public class OfflineAccessExternalData {

    /**
     * 批次号
     */
    private String batchNo;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 批次处理数据量
     */
    private Integer limit = 1000;

    /**
     * 是否依赖批次处理文件执行：Y-是，N-否
     */
    private String dependOnFile;

    /**
     * 离线撞库处理线程数
     */
    private Integer offlineExecuteThreadNum = 6;

    /**
     * 离线撞库最大等待任务数
     */
    private Integer maxWaitTaskCount = 500;
}
