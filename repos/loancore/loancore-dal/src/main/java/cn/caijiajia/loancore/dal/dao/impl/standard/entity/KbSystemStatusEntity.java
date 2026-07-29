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
import java.util.Date;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/9/4.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "kb_system_status")
public class KbSystemStatusEntity extends BaseEntity {
    @Basic
    @Column(name = "org", nullable = false, length = 12)
    private String org;
    @Basic
    @Column(name = "business_date", nullable = false, columnDefinition = "DATE")
    private Date businessDate;
    @Basic
    @Column(name = "process_date", nullable = false, columnDefinition = "DATE")
    private Date processDate;
    @Basic
    @Column(name = "last_process_date", nullable = false, columnDefinition = "DATE")
    private Date lastProcessDate;
    @Basic
    @Column(name = "grace_time", nullable = true, columnDefinition = "DATETIME")
    private Date graceTime;
    @Basic
    @Column(name = "mtn_date", nullable = true, columnDefinition = "DATETIME")
    private Date mtnDate;
}
