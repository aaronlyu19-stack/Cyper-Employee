package cn.caijiajia.fundcore.bo.clearing;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Optional;

/**
 * @author MJC
 * @create 2021/7/9
 * @desc 还款金额成分项
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class RepayPlanAmountItemBo {

    /**
     * 本金
     */
    private Integer principal;

    /**
     * 利息
     */
    private Integer interest;

    /**
     * 保费
     */
    private Integer charge;

    /**
     * 手续费
     */
    private Integer fee;

    /**
     * 罚息
     */
    private Integer penalty;

    /**
     * 逾期违约金
     */
    private Integer breachOverdue;

    /**
     * 提前结清违约金
     */
    private Integer breachEarlySettle;

    /**
     * 减免金额
     */
    private Integer reduAmount;

    /**
     * 总额
     */
    private Integer totalAmount;
}
