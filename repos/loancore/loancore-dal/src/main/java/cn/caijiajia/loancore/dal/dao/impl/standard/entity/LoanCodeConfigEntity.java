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
 * 账户交易码配置表
 * </pre>
 * Created by wangtaotao on 2024/9/11.
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "loan_code_config")
public class LoanCodeConfigEntity extends BaseEntity {
    @Basic
    @Column(name = "loan_code", nullable = false, length = 50)
    private String loanCode;
    @Basic
    @Column(name = "loan_code_name", nullable = false, length = 50)
    private String loanCodeName;
    @Basic
    @Column(name = "trans_attribute", nullable = false, length = 10)
    private String transAttribute;
    @Basic
    @Column(name = "dimension", nullable = true, length = 10)
    private String dimension;
    @Basic
    @Column(name = "components", nullable = false, length = 500)
    private String components;
    /**
     * 金额来源的值类型
     * <p>
     * PRE:前值
     * POST：后值
     * CHANGE：变更值
     */
    @Basic
    @Column(name = "source_value_type", nullable = false, length = 500)
    private String sourceValueType;
    @Basic
    @Column(name = "status_components", nullable = false, length = 500)
    private String statusComponents;
    @Basic
    @Column(name = "source_amt_type",  length = 10)
    private String sourceAmtType;
    @Basic
    @Column(name = "target_amt_type", nullable = true, length = 1000)
    private String targetAmtType;
    @Basic
    @Column(name = "code_type", nullable = false, length = 10)
    private String codeType;
    @Basic
    @Column(name = "reverse_loan_code", nullable = true, length = 50)
    private String reverseLoanCode;
    @Basic
    @Column(name = "condition", nullable = true, length = 500)
    private String condition;
    @Basic
    @Column(name = "biz_version", nullable = true)
    private int bizVersion;
}
