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
 * 借据扩展表
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/11
 */
@Getter
@Setter
@ToString
@DynamicInsert
@DynamicUpdate
@Entity
@Table(name = "cls_loan_ext")
public class ClsLoanExtEntity extends BaseEntity {
    @Basic
    @Column(name = "uid", nullable = false, length = 36)
    private String uid;
    @Basic
    @Column(name = "bill_no", nullable = false, length = 45)
    private String billNo;
    @Basic
    @Column(name = "real_annual_fee_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal realAnnualFeeRate;
    @Basic
    @Column(name = "real_rate_without_rebate_amount", nullable = true, precision = 12, scale = 8)
    private BigDecimal realRateWithoutRebateAmount;
    @Basic
    @Column(name = "real_fund_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal realFundRate;
    @Basic
    @Column(name = "order_limit_amt", nullable = true, precision = 0)
    private Integer orderLimitAmt;
    @Basic
    @Column(name = "order_settle_rate", nullable = true, precision = 12, scale = 8)
    private BigDecimal orderSettleRate;
    @Basic
    @Column(name = "fund_tag", nullable = true, length = 32)
    private String fundTag;
    @Basic
    @Column(name = "extension", nullable = true, length = -1)
    private String extension;
}
