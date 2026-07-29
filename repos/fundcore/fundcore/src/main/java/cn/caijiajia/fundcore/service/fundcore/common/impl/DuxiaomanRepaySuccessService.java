package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;


@Slf4j
@Service
@SupportBank(value = BankEnum.DUXIAOMAN,supportBanks = {BankEnum.YINGXIAOHUA})
public class DuxiaomanRepaySuccessService extends RepayLogService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void updateStagePlanFundStatus(RepayResult repayResult, RepayTransBo repayTransBo) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(stageOrder);
        log.info("度小满还款成功后同步订单最新{}还款计划 = {}",repayTransBo.getOrderNo(), JSONObject.toJSONString(repayPlanStoreResult));

        updateLocalPlanByBankPlan(repayPlanStoreResult,stageOrder);
    }

    public List<StagePlan> updateLocalPlanByBankPlan(RepayPlanStoreResult repayPlanStoreResult, StageOrder stageOrder) {
        List<StagePlan> affectPlans = Lists.newArrayList();
        Date repaidTime = new Date();
        List<StagePlan> stagePlans = stagePlanService.queryStagePlanByOrderWithBLOBs(stageOrder.getStageOrderNo());
        if (CollectionUtils.isEmpty(stagePlans)) {
            return affectPlans;
        }
        List<RepayPlanStoreResult.RepayPlan> plans = repayPlanStoreResult.getPlans();
        //stageplan是本地的分期，plans是资方的分期
        plans.stream().forEach(plan -> stagePlans.stream()
                .filter(stagePlan -> stagePlan.getStageNo().intValue() == plan.getStageNo()).findFirst().ifPresent(stagePlan -> {
                    StagePlan updatePlan = new StagePlan();
                    updatePlan.setId(stagePlan.getId());
                    // 比较订单状态是否更新
                    if (BankPlanStatusEnum.PAY_OFF == plan.getCurrentStatus()) { // 如果资方的状态是结清
                        if (!StagePlanStatus.PAY_OFF.toString().equals(stagePlan.getFundStatus())) { // 本地的fundStatus不是结清，就更改状态
                            updatePlan.setFundStatus(StagePlanStatus.PAY_OFF.toString());
                            int actualAmount = plan.getPaidAmount(); //实还金额
                            updatePlan.setActualAmount(actualAmount);
                            updatePlan.setHbRepaidTime(repaidTime);
                            updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                        }
                        // 资方的还款时间从返回中获取
                        if (plan.getRepaySuccessDate() != null) {
                            updatePlan.setFundRepaidTime(plan.getRepaySuccessDate());
                        }
                        affectPlans.add(stagePlan);
                        updatePlan.setUpdatedAt(repaidTime);
                        stagePlanMapper.updateByPrimaryKeySelective(updatePlan);
                    }
                }));
        if (repayPlanStoreResult.getSettleUp() != null && repayPlanStoreResult.getSettleUp()) {
            if (stageOrder != null && StageOrderStatus.LENDING.toString().equals(stageOrder.getHbStatus())) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(stageOrder.getId());
                updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
                updateOrder.setFundRepayTime(plans.get(plans.size()-1).getRepaySuccessDate());
                updateOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                updateOrder.setSettleUpAt(updateOrder.getFundRepayTime());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }
        return affectPlans;
    }


    @Override
    public String getBank() {
        return BankEnum.DUXIAOMAN.toString();
    }

}
