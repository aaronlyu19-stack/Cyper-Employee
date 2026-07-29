package cn.caijiajia.fundcore.bo.reconciliation;

import lombok.*;

import java.math.BigDecimal;

/**
 * Created by zhanghao on 2019/8/21.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class XwyhPostLoanStatusBo {
    private String parOrderNo;

    private String xwOrderNo;

    private Integer totalStage;

    private Integer currentStage;

    private BigDecimal duePrin;

    private BigDecimal dueInt;

    private BigDecimal dueFee;

    private BigDecimal repayPrin;

    private BigDecimal repayInt;

    private BigDecimal repayFee;

    private BigDecimal undrawnPrin;

    private Integer overdueDays;

    private BigDecimal overduePrin;

    private BigDecimal overdueInt;

    private BigDecimal overdueFee;

    private String status;

    private String reportDate;
}
