package cn.caijiajia.loancore.function.bo.input;

import cn.caijiajia.loancore.common.type.CycleType;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/9 7:34 PM
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CalcTermDueDate {
    /**
     * 借款日期
     */
    @NotNull(message = "lendingDate not null")
    private LocalDate lendingDate;
    /**
     * 默认空，允许外部指定首期还款日
     */
    private LocalDate firstTermDueDate;
    /**
     * 借款期限
     */
    @Min(value = 1, message = "loanTerm min 1")
    private int loanTerm;
    /**
     * 周期类型
     */
    @NotNull(message = "cycleType not null")
    private CycleType cycleType;
    /**
     * 周期间隔
     */
    @Min(value = 1, message = "cycleIntervalValue min 1")
    private int cycleIntervalValue;
}
