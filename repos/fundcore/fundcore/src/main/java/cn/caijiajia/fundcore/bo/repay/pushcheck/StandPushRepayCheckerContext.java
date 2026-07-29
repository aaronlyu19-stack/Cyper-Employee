package cn.caijiajia.fundcore.bo.repay.pushcheck;

import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class StandPushRepayCheckerContext {

    /**
     * 信息流推送截止日期
     */
    private Integer incomePushDeadlineIntervalDays;

    /**
     * 信息流推送截止时间
     */
    private String incomePushDeadlineTime;

    /**
     * 本次入账分期
     */
    List<StagePlan> stagePlans;

}
