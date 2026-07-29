package cn.caijiajia.loancore.function.bo;

import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * desc: 账户出账日/还款日信息
 *
 * @author 1+7
 * @date 2024/7/29 8:33 PM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StmtRepayDay {
    /**
     * 账单日.
     */
    @NotNull(message = "stmtDay not null")
    private Integer stmtDay;
    /**
     * 固定还款日.
     */
    @NotNull(message = "pmtDay not null")
    private Integer pmtDay;
}
