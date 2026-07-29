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
@Table(name = "cfg_product_log")
public class CfgProductLogEntity extends BaseEntity {
    @Basic
    @Column(name = "product_code", nullable = false, length = 64)
    private String productCode;
    @Basic
    @Column(name = "product_name", nullable = false, length = 128)
    private String productName;
    @Basic
    @Column(name = "product_description", nullable = false, length = 128)
    private String productDescription;
    @Basic
    @Column(name = "product_type", nullable = false, length = 64)
    private String productType;
    @Basic
    @Column(name = "product_status", nullable = false, length = 32)
    private String productStatus;
    @Basic
    @Column(name = "product_version", nullable = false)
    private int productVersion;
    @Basic
    @Column(name = "product_change_no", nullable = false, length = 64)
    private String productChangeNo;
    @Basic
    @Column(name = "product_attribute", nullable = false)
    @Lob
    private String productAttribute;
}
