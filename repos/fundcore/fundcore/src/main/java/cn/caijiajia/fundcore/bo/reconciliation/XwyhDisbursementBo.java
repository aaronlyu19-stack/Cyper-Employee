package cn.caijiajia.fundcore.bo.reconciliation;

import lombok.*;

import java.math.BigDecimal;

/**
 * Created by zhanghao on 2019/8/21.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class XwyhDisbursementBo {
    private String parOrderNo;

    private String xwOrderNo;

    private String productId;

    private BigDecimal amount;

    private BigDecimal paidInt;

    private String loanDate;

    private String loanEndDate;

    private Integer totalStage;

    private Integer stageNo;

    private String repayDate;

    private BigDecimal principal;

    private BigDecimal interest;

    private BigDecimal fee;

    private String other;
}
