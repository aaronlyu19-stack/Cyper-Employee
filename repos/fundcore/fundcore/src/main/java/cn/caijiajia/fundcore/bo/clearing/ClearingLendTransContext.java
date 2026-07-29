package cn.caijiajia.fundcore.bo.clearing;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author MJC
 * @create 2021/7/12 
 * @desc 二清 放款上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class ClearingLendTransContext extends ClearingContext{

    /**
     * 资方还款计划
     */
    private List<RepayPlanStoreResult.RepayPlan> assetPlans;

    /**
     * fundcore 组装还款计划
     */
    private List<StagePlan> stagePlans;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 资方
     */
    private String bank;

    /**
     * 上游流水号
     */
    private String loanLifeToken;

}
