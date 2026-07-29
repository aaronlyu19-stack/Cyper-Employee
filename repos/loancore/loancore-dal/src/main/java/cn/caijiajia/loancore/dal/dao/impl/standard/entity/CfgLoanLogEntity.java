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
@Table(name = "cfg_loan_log")
public class CfgLoanLogEntity extends BaseEntity {
    @Basic
    @Column(name = "product_code", nullable = false, length = 64)
    private String productCode;
    @Basic
    @Column(name = "asset_id", nullable = false, length = 64)
    private String assetId;
    @Basic
    @Column(name = "channel", nullable = false, length = 64)
    private String channel;
    @Basic
    @Column(name = "description", nullable = false, length = 128)
    private String description;
    @Basic
    @Column(name = "status", nullable = false, length = 32)
    private String status;
    @Basic
    @Column(name = "cfg_version", nullable = false)
    private int cfgVersion;
    @Basic
    @Column(name = "change_no", nullable = false, length = 64)
    private String changeNo;
    @Basic
    @Column(name = "attribute", nullable = false)
    @Lob
    private String attribute;
}
