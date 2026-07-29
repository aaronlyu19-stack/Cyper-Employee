package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2021/7/12
 * @desc 二清 同步还款计划
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingSyncPlanContext {


    /**
     * 资方还款计划
     */
    private List<RepayPlanStoreResult.RepayPlan> assetPlans;

    /**
     * fundcore 组装还款计划
     */
    private List<StagePlan> stagePlans;

    /**
     * 订单
     */
    private StageOrder stageOrder;

    /**
     * 是否为放款触发
     */
    private boolean ifLend = false;

    /**
     * 是否重复
     */
    private boolean ifRepeat = false;

    /**
     * 上游流水号
     */
    private String loanLifeToken;
}
