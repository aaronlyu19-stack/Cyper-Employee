package cn.caijiajia.channelcore.components.common.handle.item;

import cn.caijiajia.loan.common.constants.StagePlanStatus;
import lombok.Getter;
import lombok.Setter;

/**
 * 还款计划字段处理
 *
 * @author wuxiaoxing
 * @date 2023/5/4 17:08
 */
@Getter
@Setter
public class RepayPlanFieldHandleVo {
    /**
     * 借款状态
     *
     * @see StagePlanStatus
     */
    private String status;
    //逾期状态
    private String exceedStatus;
    /**
     * 应还
     */
    private Integer amount;

    /**
     * 已还
     */
    private Integer paidAmount;

    /**
     * 应还日
     */
    private Long dueTime;

    /**
     * 结清日
     */
    private Long payOffTime;
}
