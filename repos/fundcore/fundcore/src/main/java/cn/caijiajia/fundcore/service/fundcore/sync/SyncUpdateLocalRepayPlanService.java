package cn.caijiajia.fundcore.service.fundcore.sync;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created by zhanghao on 2020/4/26.
 */
@Slf4j
@Component
public class SyncUpdateLocalRepayPlanService extends AbstractLimitQueryService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    public void syncRepayPlanByDate(Date date) {
        log.info("开始同步当前日期：{}", DateUtils.dateToString(date, DateStyle.YYYY_MM_DD));
        execute0(date);
    }

    @Override
    public Integer getCount(Date date) {
        return stagePlanService.countRepayDetailByRepayDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StagePlan> stagePlans = stagePlanService.listRepayDetailByRepayDateAndLimit(date, begin, limit);
        List<String> orders = new ArrayList<>();
        stagePlans.stream().forEach(stagePlan -> orders.add(stagePlan.getStageOrderNo()));
        List<StageOrder> stageOrders = stageOrderService.queryOrders(orders);
        stageOrders.stream().forEach(order -> syncRepayPlanByOrder(order));
    }

    public void syncRepayPlanByOrderNo(String stageOrderNo) {
        try {
            log.info("开始同步订单：{}", stageOrderNo);
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            if (stageOrder != null) {
                syncRepayPlanByOrder(stageOrder);
            }
        } catch (Exception ex) {
            log.warn("当前订单：{}, 同步还款日信息异常", stageOrderNo, ex);
        }
    }

    public void syncRepayPlanByOrder(StageOrder stageOrder) {
        try {
            commonOrderQueryService.syncBankStageOrderBo(stageOrder);
        } catch (Exception ex) {
            log.warn("当前订单同步还款计划异常,订单号：{}", stageOrder.getStageOrderNo(), ex);
        }
    }
}
