package cn.caijiajia.fundcore.dockingmigration.service;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.UltraOrderResetStatusReq;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.dockingmigration.bo.RefreshPlanContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.UltraOrderFixDbService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Created by huangshimin on 2023-06-07.
 */
@Slf4j
@Service
public class RefreshPlanService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private UltraOrderFixDbService buildUltraOrderFlow;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    @Autowired
    private Configs configs;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    public void refreshPlan(RefreshPlanContext context) {
        if (CollectionUtils.isNotEmpty(context.getBizDateList())) {
            refreshPlanByDate(context);
        } else {
            refreshPlanByOrder(context);
        }
    }

    private void refreshPlanByOrder(RefreshPlanContext context) {
        List<StageOrder> orderNoList = stageOrderService.listByOrderNo(context.getOrderNoList());
        for (StageOrder stageOrder : orderNoList) {
            if (Objects.equals(stageOrder.getHbStatus(), StageOrderStatus.FAILED.name()) || Objects.equals(stageOrder.getHbStatus(), StageOrderStatus.PAY_OFF.name())) continue;

            beginRefresh(stageOrder, context.isFixByFlow());
        }
    }

    private void refreshPlanByDate(RefreshPlanContext context) {
        List<String> bizDateList = context.getBizDateList();
        List<Date> bizDates = new ArrayList<>(bizDateList.size());
        bizDateList.forEach(date -> bizDates.add(DateUtils.stringToDate(date, DateStyle.YYYYMMDD)));
        bizDates.forEach(bizDate -> {
            List<StageOrder> ordersByBizDate = stageOrderService.getOrdersByBizDate(bizDate);
            for (StageOrder stageOrder : ordersByBizDate) {
                if (Objects.equals(stageOrder.getHbStatus(), StageOrderStatus.FAILED.name())
                        || Objects.equals(stageOrder.getHbStatus(), StageOrderStatus.UNKNOWN.name())
                        || Objects.equals(stageOrder.getHbStatus(), StageOrderStatus.PAY_OFF.name())) continue;

                beginRefresh(stageOrder, context.isFixByFlow());
            }

        });

    }

    private void beginRefresh(StageOrder curOrder, boolean fixByFlow) {
        try {
            // 有一期结清，就不处理
            List<StagePlan> stagePlanByStageOrderNo = stagePlanService.getStagePlanByStageOrderNo(curOrder.getStageOrderNo());
            if (stagePlanByStageOrderNo.stream().anyMatch(plan -> Objects.equals(plan.getHbStatus(), StageOrderStatus.PAY_OFF.name()))) return;

            stagePlanService.deletePlansByOrderNo(curOrder.getStageOrderNo());
            repayPlanService.deletePlansByOrderNo(curOrder.getStageOrderNo());
            repayPlanSnapshotService.deletePlansByOrderNo(curOrder.getStageOrderNo());
            String lendBizKey = configs.getLendBsKey().get(curOrder.getFund());
            if (fixByFlow) {
                // 通过业务流修复
                buildUltraOrderFlow.buildUltraOrderFlow(UltraOrderResetStatusReq.builder()
                        .bizSerial(curOrder.getStageOrderNo() + "_refresh_plan")
                        .build(), curOrder, lendBizKey, false);
            } else {
                // 同步修复
                asyncUpdatePlan(curOrder);
            }
        } catch (Exception e) {
            log.warn("{}修复异常", curOrder.getStageOrderNo(), e);
        }
    }

    private void asyncUpdatePlan(StageOrder curOrder) {
        RepayPlanStoreResult result = commonOrderQueryService.getRepayPlanStoreResult(curOrder);
        if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
            List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
            if (!org.apache.commons.collections.CollectionUtils.isEmpty(plans) && plans.size() == curOrder.getTotalStage()) {
                LendForm lendForm = new LendForm();
                lendForm.setBank(curOrder.getFund());
                lendForm.setStageOrderNo(curOrder.getStageOrderNo());
                stagePlanService.batchInsertPlan(plans, lendForm);
            }
        }

    }
}
