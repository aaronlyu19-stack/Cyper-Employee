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
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2024/8/20.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_ledger_seq")
public class ClsLedgerSeqEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

}
