package cn.caijiajia.loancore.component.bo.common;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Date;

/**
 * <pre>
 * 外部回灌计算分期计划
 * 金额类型: BigDecimal
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/30
 */
@Getter
@Setter
@ToString
public class TermRechargeBO {

    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 每期应还款日
     */
    private LocalDate pmtDueDate;
    /**
     * 应还本金
     */
    private Integer principal;
    /**
     * 应还利息
     */
    private Integer interest;
    /**
     * 应还担保费
     */
    private Integer guaranteeFee;
}
