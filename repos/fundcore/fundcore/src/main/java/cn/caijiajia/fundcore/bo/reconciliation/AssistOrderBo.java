package cn.caijiajia.fundcore.bo.reconciliation;

import lombok.*;

import java.util.Date;

/**
 * Created by zhanghao on 2019/8/22.
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssistOrderBo {
    private String xwOrderNo;

    private Integer loanAmt;

    private Date loanDate;

    private Date loanEndDate;
}
