package cn.caijiajia.fundcore.service.fundcore.repay.plan;

import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import java.util.List;

/**
 * 还款计划落库接口
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 11:12
 * @Version 1.0
 **/
public interface IRepayPlanStoreService {

    /**
     * 是否支持对应的资方
     *
     * @param bank 资方
     * @return true：支持资方；false：不支持资方
     */
    boolean supportBank(String bank);

    /**
     * 还款计划落库
     *
     * @param reqBo
     * @return
     */
    RepayPlanStoreResult queryRepayPlan(RepayPlanStoreInfoBo reqBo);

    /**
     * 还款计划推送至资方
     *
     * @param stagePlanList
     * @param lendTransBo
     * @return
     */
    RepayPlanStoreResult syncRepaymentPlan(List<StagePlan> stagePlanList, LendTransBo lendTransBo);

    /**
     * 根据资方的还款计划更新到stage_plan表
     * @param repayPlanStoreResult
     * @param stageOrderNo
     * @return
     */
    List<StagePlan> updateLocalPlanByBankPlan(RepayPlanStoreResult repayPlanStoreResult, StageOrder stageOrderNo);

    /**
     * 还款结果推送
     *
     * @param repayTransBo
     * @return
     */
    RepayPlanStoreResult syncRepaymentDetail(RepayTransBo repayTransBo);
}
