package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

/**
 * 跑批丢弃记录
 *
 * @author zfl
 * @date 2024/10/31 15:00
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "batch_skip_record")
public class BatchSkipRecordEntity extends BaseEntity {
    @Basic
    @Column(name = "job_execution_id", nullable = false)
    private long jobExecutionId;
    @Basic
    @Column(name = "step_execution_id", nullable = false)
    private long stepExecutionId;
    @Basic
    @Column(name = "step_name", nullable = false, length = 100)
    private String stepName;
    @Basic
    @Column(name = "job_data_id", nullable = false)
    private long jobDataId;
    @Basic
    @Column(name = "shard_num", nullable = false, length = 64)
    private String shardNum;
    @Basic
    @Column(name = "biz_key", nullable = false, length = 1000)
    private String bizKey;
    @Basic
    @Column(name = "skip_reason", nullable = true, length = 1000)
    private String skipReason;
    @Basic
    @Column(name = "retry_status", nullable = false, length = 10)
    private String retryStatus;
}
