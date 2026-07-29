package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;

/**
 * BatchSkipRecordPo
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
@Table(name = "batch_skip_record")
public class BatchSkipRecordPo extends BasePo{
    /**
     * 批量执行id : 记录对应批量正在运行的id，以便restart
     */
    private Long jobExecutionId;
    /**
     * 步骤执行id
     */
    private Long stepExecutionId;
    /**
     * 步骤名称
     */
    private String stepName;
    /**
     * 业务数据id
     */
    private Long jobDataId;
    /**
     * 分片键
     */
    private String shardNum;
    /**
     * 异常数据
     */
    private String bizKey;
    /**
     * 丢弃原因
     */
    private String skipReason;
    /**
     * 重试状态
     */
    private String retryStatus;
}
