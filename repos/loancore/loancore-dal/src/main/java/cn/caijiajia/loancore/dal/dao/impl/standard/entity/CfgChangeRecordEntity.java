package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/19.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cfg_change_record")
public class CfgChangeRecordEntity extends BaseEntity {
    @Basic
    @Column(name = "change_no", nullable = false, length = 64)
    private String changeNo;
    @Basic
    @Column(name = "change_type", nullable = false, length = 64)
    private String changeType;
    @Basic
    @Column(name = "change_time", nullable = true)
    private LocalDateTime changeTime;
    @Basic
    @Column(name = "status", nullable = false, length = 32)
    private String status;
    @Basic
    @Column(name = "approve_no", nullable = false, length = 64)
    private String approveNo;
    @Basic
    @Column(name = "approve_time", nullable = true)
    private LocalDateTime approveTime;
    @Basic
    @Column(name = "approve_status", nullable = false, length = 64)
    private String approveStatus;
    @Basic
    @Column(name = "approve_msg", nullable = false, length = 128)
    private String approveMsg;
    @Basic
    @Column(name = "sync_config_status", nullable = false, length = 32)
    private String syncConfigStatus;
    @Basic
    @Column(name = "change_data", nullable = false)
    @Lob
    private String changeData;
}
