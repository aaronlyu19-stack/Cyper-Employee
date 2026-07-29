package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;

/**
 * <pre>
 * 数据同步明细表实体类
 * </pre>
 * Created by Claude Code on 2025/12/16.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "loan_log_sync_task")
public class LoanLogSyncTaskEntity extends BaseEntity {

    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;

    @Basic
    @Column(name = "handle_status", nullable = false, length = 45)
    private String handleStatus;

    @Basic
    @Column(name = "fail_reason", nullable = true, length = 256)
    private String failReason;

    @Basic
    @Column(name = "sharding_key", nullable = false)
    private Integer shardingKey;

    @Basic
    @Column(name = "adjust_id", nullable = false, length = 45)
    private String adjustId;

    @Basic
    @Column(name = "sh_event_id", nullable = false, length = 45)
    private String shEventId;

    @Basic
    @Column(name = "uid", nullable = false, length = 45)
    private String uid;

    @Basic
    @Column(name = "loan_log", nullable = false)
    @Lob
    private String loanLog;

    @Basic
    @Column(name = "term_log", nullable = true)
    @Lob
    private String termLog;

    @Basic
    @Column(name = "term_ext_log", nullable = true)
    @Lob
    private String termExtLog;
}
