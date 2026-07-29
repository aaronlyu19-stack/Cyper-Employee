package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Table;
import java.math.BigDecimal;

/**
 * Title: 信贷账户配置表
 * Description: 信贷账户配置表
 * Copyright: 数禾科技 Copyright(c) 2025-03-08
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "account_config")
public class AccountConfigPo extends BasePo{
    /**
     * 账户类型
     */
    private String accountType;
    /**
     * 账户名称
     */
    private String accountName;
    /**
     * 在贷本金上限
     */
    private Integer loanPrincipalLimit;
    /**
     * 订单定价上限
     */
    private BigDecimal loanIntRateUpperLimit;
    /**
     * 订单定价下限
     */
    private BigDecimal loanIntRateLowerLimit;
    /**
     * 订单年限
     */
    private Integer loanYearLimit;
    /**
     * 订单期数上限
     */
    private Integer loanTermLimit;
}
