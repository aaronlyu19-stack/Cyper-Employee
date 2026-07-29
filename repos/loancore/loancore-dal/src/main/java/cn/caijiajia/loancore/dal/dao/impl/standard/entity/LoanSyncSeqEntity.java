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
 * 借据同步序列表
 * </pre>
 *
 * @author Claude Code
 * @date 2026/01/20
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_loan_sync_seq")
public class LoanSyncSeqEntity extends BaseEntity {

    /** 用户ID */
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;

    /** 借据号 */
    @Basic
    @Column(name = "bill_no", nullable = false, length = 40)
    private String billNo;

    /** 事件序列号 */
    @Basic
    @Column(name = "event_id", nullable = false)
    private Integer eventId;
}
