package cn.caijiajia.loancore.dal.dao.impl.zhx.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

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
@Table(name = "cls_loan_ext")
public class ClsLoanExtPo extends BasePo {
    /**
     * 用户id
     */
    private String uid;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 实际年化（反算）
     */
    private BigDecimal realAnnualFeeRate;
    /**
     * 实际年化-扣除返现金额（反算）
     */
    private BigDecimal realRateWithoutRebateAmount;
    /**
     * 资方实际年化（根据资方回灌计划反算）
     */
    private BigDecimal realFundRate;
    /**
     * 订单结清挡板金额（贯穿罚息）
     */
    private Integer orderLimitAmt;
    /**
     * 订单结清实收费率
     */
    private BigDecimal orderSettleRate;
    /**
     * 资金标签
     */
    private String fundTag;
    /**
     * 扩展参数-与业务不相关
     */
    private String extension;
}
