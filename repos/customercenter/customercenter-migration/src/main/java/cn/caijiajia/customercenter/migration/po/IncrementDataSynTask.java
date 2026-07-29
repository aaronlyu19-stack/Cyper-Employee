package cn.caijiajia.customercenter.migration.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 增量数据同步任务表
 * 
 * @author 付晓飞
 * @date 2024/6/20 7:29 下午
 */
@Getter
@Setter
@Table(name = "increment_data_syn_task")
public class IncrementDataSynTask {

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
     * 数据唯一标识类型:uid,id,customer_no,card_id
     */
    private String dataPkType;

    /**
     * 数据唯一标识
     */
    private String dataPk;

    /**
     * 数据操作类型：DELETE|UPDATE|INSERT
     */
    private String dataOperationType;

    /**
     * 任务来源:MQ_INCREMENT:消息增量 | HISTORY_PROCESS_ERROR:历史数据处理异常 | BIN_LOG_INCREMENT:MySQL变更更新 | DATA_COMPARE_ERROR:对数异常
     */
    private String taskSource;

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
     * 对比状态：0待比对；1比对成功；-1比对失败；2比对中
     */
    private Byte compareStatus;

    /**
     * 数据备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}