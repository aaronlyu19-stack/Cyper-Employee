package cn.caijiajia.feecalculator.domain.bo.context;

import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import lombok.*;

import java.util.Date;
import java.util.List;

@Builder
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class LoanTrialContext {

    /**
     * 计算上下文
     */
    private LoanTrialBo loanTrialBo;
    /**
     * 试算临时变量（非最终计划）
     */
    private List<TrialStagePlan> trialStagePlans;
    /**
     * 最终试算结果
     */
    private LoanTrialResp loanTrialResp;

    /**
     * sparkling节点开始时间
     */
    private Date sparklingStartTime;

}
