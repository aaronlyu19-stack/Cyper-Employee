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
import java.math.BigDecimal;

/**
 * <pre>
 * 信贷账户配置表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/2
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "account_config")
public class AccountConfigEntity extends BaseEntity {
    @Basic
    @Column(name = "account_id", nullable = false, length = 64)
    private String accountId;
    @Basic
    @Column(name = "account_name", nullable = false, length = 50)
    private String accountName;
    @Basic
    @Column(name = "loan_principal_limit", nullable = false)
    private int loanPrincipalLimit;
    @Basic
    @Column(name = "loan_int_rate_upper_limit", nullable = false, precision = 12, scale = 8)
    private BigDecimal loanIntRateUpperLimit;
    @Basic
    @Column(name = "loan_int_rate_lower_limit", nullable = false, precision = 12, scale = 8)
    private BigDecimal loanIntRateLowerLimit;
    @Basic
    @Column(name = "loan_year_limit", nullable = false)
    private int loanYearLimit;
    @Basic
    @Column(name = "loan_term_limit", nullable = false)
    private int loanTermLimit;

}
