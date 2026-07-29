package cn.caijiajia.customercenter.migration.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 历史数据同步任务表
 * 
 * @author 付晓飞
 * @date 2024/6/20 7:28 下午
 */
@Setter
@Getter
@Table(name = "history_data_syn_task")
public class HistoryDataSynTask {
    /**
     * 主键ID
     */
    @Id
    private Long id;

    /**
     * 数据类型
     */
    private String dataType;

    /**
     * 数据类型描述
     */
    private String dataTypeDecs;

    /**
     * 数据表名称
     */
    private String dataTable;

    /**
     * 任务编码
     */
    private String taskCode;

    /**
     * 任务最小更新时间
     */
    private Date minUpdatedAt;

    /**
     * 任务最大更新时间
     */
    private Date maxUpdatedAt;

    /**
     * 任务最小ID
     */
    private Long minId;

    /**
     * 任务最大ID
     */
    private Long maxId;

    /**
     * 执行状态,PROCESSING:处理中|INIT:初始化|SUCCESS:成功|FAILED:失败
     */
    private String executeStatus;

    /**
     * 重试次数
     */
    private Byte retryTimes;

    /**
     * 异常信息
     */
    private String errorMsg;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}