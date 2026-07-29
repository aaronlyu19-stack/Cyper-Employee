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
@Table(name = "cfg_parameter_log")
public class CfgParameterLogEntity extends BaseEntity {

    @Basic
    @Column(name = "parameter_no", nullable = false, length = 64)
    private String parameterNo;
    @Basic
    @Column(name = "parameter_name", nullable = false, length = 128)
    private String parameterName;
    @Basic
    @Column(name = "parameter_description", nullable = false, length = 128)
    private String parameterDescription;
    @Basic
    @Column(name = "parameter_type", nullable = false, length = 64)
    private String parameterType;
    @Basic
    @Column(name = "parameter_status", nullable = false, length = 32)
    private String parameterStatus;
    @Basic
    @Column(name = "parameter_version", nullable = false)
    private int parameterVersion;
    @Basic
    @Column(name = "parameter_change_no", nullable = false, length = 64)
    private String parameterChangeNo;
    @Basic
    @Column(name = "parameter_attribute", nullable = false)
    @Lob
    private String parameterAttribute;
}
