package cn.caijiajia.loancore.dal.dao.impl.standard.entity;

import cn.caijiajia.loancore.dal.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.DynamicInsert;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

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
@Table(name = "cls_term_tag")
public class ClsTermTagEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "term_id", nullable = false, length = 45)
    private String termId;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "process_tag_type", nullable = true, length = 32)
    private String processTagType;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "process_tag_time", nullable = true)
    private Date processTagTime;
    @Basic
    @Column(name = "process_tag_content", nullable = true)
    @Lob
    private String processTagContent;
    @Basic
    @Column(name = "handle_tag_type", nullable = true, length = 32)
    private String handleTagType;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "handle_tag_time", nullable = true)
    private Date handleTagTime;
    @Basic
    @Column(name = "handle_tag_content", nullable = true)
    @Lob
    private String handleTagContent;


    @Basic
    @Column(name = "write_off_tag_type", nullable = true, length = 32)
    private String writeOffTagType;
    @Basic
    @Temporal(value = TemporalType.TIMESTAMP)
    @Column(name = "write_off_tag_time", nullable = true)
    private Date writeOffTagTime;
    @Basic
    @Column(name = "write_off_tag_content", nullable = true)
    @Lob
    private String writeOffTagContent;

}
