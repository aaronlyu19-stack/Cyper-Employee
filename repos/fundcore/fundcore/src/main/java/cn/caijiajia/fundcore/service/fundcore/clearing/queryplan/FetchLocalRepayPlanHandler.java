package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingSupportBank;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/9/3
 * @desc 获取本地还款计划
 **/
@Slf4j
@Component
public class FetchLocalRepayPlanHandler extends AbstractClearingFetchRepayPlanHandler {


    @Override
    public RepayPlanStoreResult queryAssetRepayPlan(ClearingQueryAssetPlanContext context) {
        List<StagePlan> stagePlanList = context.getStagePlanList();
        if (CollectionUtils.isEmpty(stagePlanList)) {
            stagePlanList = stagePlanService.getStagePlanByStageOrderNo(context.getStageOrder().getStageOrderNo());
        }
        RepayPlanStoreResult repayPlanStoreResult = new RepayPlanStoreResult();
        repayPlanStoreResult.setPlans(stagePlan2AssetPlan(stagePlanList, context));
        log.info("二清获取本地的还款计划！");
        return repayPlanStoreResult;
    }

    @Override
    protected void buildParam(ClearingRepayPlanBo repayPlanBo, ClearingQueryAssetPlanContext context) {

    }

    protected List<RepayPlanStoreResult.RepayPlan> stagePlan2AssetPlan(List<StagePlan> stagePlanList, ClearingQueryAssetPlanContext context) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return null;
        }
        List<RepayPlanStoreResult.RepayPlan> repayPlans = stagePlanList.stream().map(stagePlan -> {
            RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
            BeanUtils.copyProperties(stagePlan, repayPlan);
            return repayPlan;
        }).collect(Collectors.toList());
        return repayPlans;
    }

    @Override
    public List<String> supportBanks() {
        return Arrays.asList(ClearingSupportBank.FETCH_LOCAL);
    }

    @Override
    public int handlerOrder() {
        return 10;
    }
}