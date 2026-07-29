package cn.caijiajia.loancore.dal.common.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.*;
import java.util.Date;

/**
 * <pre>
 *
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/19
 */
@Getter
@Setter
@ToString
@MappedSuperclass
public class BaseEntity {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "id", nullable = false)
    private Long id;
    @Basic
    @Column(name = "created_at", nullable = false)
    private Date createdAt;
    @Basic
    @Column(name = "created_by", nullable = false, length = 32)
    private String createdBy;
    @Basic
    @Column(name = "updated_at", nullable = false)
    private Date updatedAt;
    @Basic
    @Column(name = "updated_by", nullable = false, length = 32)
    private String updatedBy;
    @Version
    @Basic
    @Column(name = "jpa_version", nullable = false)
    private int jpaVersion;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = new Date();
        }
        if (this.updatedAt == null) {
            this.updatedAt =new Date();
        }
        if (this.createdBy == null) {
            this.createdBy = "SYS_AUTO";
        }

        if (this.updatedBy == null) {
            this.updatedBy = "SYS_AUTO";
        }

        this.jpaVersion = 0;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
        if (this.updatedBy == null) {
            this.updatedBy = "SYS_AUTO";
        }
    }
}
