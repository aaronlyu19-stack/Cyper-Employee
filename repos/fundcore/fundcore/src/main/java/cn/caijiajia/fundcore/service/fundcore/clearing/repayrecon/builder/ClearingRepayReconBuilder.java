package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/12/7 
 * @desc 二清还款成功 构建器
 **/
public interface ClearingRepayReconBuilder {


    /**
     * 构建还款成功之后还款计划的各个成分
     * @param buildItemBo
     * @return
     */
    RepayPlanItemBo buildPlan(ClearingRepayReconBo clearingRepayReconBo, BuildItemBo buildItemBo);

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    class BuildItemBo {
        /** 原始还款计划 */
        RepayPlanItemBo origRepayPlan;
        /** 订单 */
        StageOrder stageOrder;
        /** 原还款计划 */
        StagePlan stagePlan;
    }

    boolean supportBuild(BuildItemBo buildItemBo);

}
