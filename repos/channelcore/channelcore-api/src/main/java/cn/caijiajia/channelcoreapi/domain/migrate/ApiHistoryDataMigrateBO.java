package cn.caijiajia.channelcoreapi.domain.migrate;

import lombok.Data;

import javax.validation.constraints.NotEmpty;

/**
 * Api历史数据迁移任务 业务对象
 *
 * @author liuchenglong
 * @date 2025-08-20 11:02
 */
@Data
public class ApiHistoryDataMigrateBO {

    /**
     * 桶名
     */
    @NotEmpty(message = "bucketName不能为空")
    private String bucketName;

    /**
     * 文件地址
     */
    @NotEmpty(message = "fileName不能为空")
    private String fileName;

    /**
     * 是否允许重新执行迁移失败的
     */
    private Boolean rerunMigrateFailed;

    /**
     * 处理线程数
     */
    private Integer executeThreadNum = 6;

    /**
     * 最大等待任务数
     */
    private Integer maxWaitTaskCount = 500;
}
