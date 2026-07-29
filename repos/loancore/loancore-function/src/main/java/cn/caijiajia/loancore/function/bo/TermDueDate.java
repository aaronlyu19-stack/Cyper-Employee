package cn.caijiajia.loancore.function.bo;

import lombok.*;

import java.time.LocalDate;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/9 7:37 PM
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TermDueDate {
    /**
     * 期数
     */
    private int termNo;
    /**
     * 每期应还款日
     */
    private LocalDate pmtDueDate;

    /**
     * 周期天数(本期还款实际占用天数)
     */
    private int cycleDays;
}
