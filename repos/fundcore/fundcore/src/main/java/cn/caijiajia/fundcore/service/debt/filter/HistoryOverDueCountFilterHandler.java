package cn.caijiajia.fundcore.service.debt.filter;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.debt.DebtOrderFilterHandler;
import cn.caijiajia.fundcore.service.debt.DebtTransferContext;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 历史逾期次数筛选器处理程序
 *
 * @author huchen
 * @date 2025/09/02
 */
@Slf4j
@Service
public class HistoryOverDueCountFilterHandler implements DebtOrderFilterHandler {

    @Autowired
    private RepayPlanService repayPlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private Configs configs;

    @Autowired
    private RedisSerivce redisSerivce;

    private static final String REDIS_KEY = "fundcore:xztrust:uid:%s:date:%s";

    @Override
    public boolean supports(List<String> debtAssetIdList, String assetId) {
        return debtAssetIdList.contains(assetId);
    }

    @Override
    public boolean handle(DebtTransferContext context) {
        if (context.getStageOrder() == null) {
            return false;
        }
        try {
            // 剔除前一日放款订单
            Date yesterday = new DateTime().plusDays(-1).toDate();
            if (DateUtils.compareDate(yesterday, context.getStageOrder().getBizDate()) == 0) {
                return false;
            }
            Map debtConfig = JSON.parseObject(configs.getBankProperties().get(context.getStageOrder().getFund())
                    .get("debtConfig").toString(), Map.class);
            int loanOverCount = (int) Optional.ofNullable(debtConfig.get("loanOverDueCount")).orElse(3);
            // 单借据历史逾期一天 大于等于三次
            boolean isOverdueThreeTimes = getOverDueCounts(context.getStageOrder()) > loanOverCount;
            if (isOverdueThreeTimes) {
                return false;
            }
            // 用户当前有正在逾期的订单
            return !isUserExistCurrentOverDue(context.getStageOrder());
        } catch (Exception e) {
            log.warn("历史逾期次数筛选器处理程序异常,{},订单号：{}", e.getMessage(), context.getStageOrder().getStageOrderNo());
        }
        return false;
    }

    /**
     * 获取订单分期逾期
     *
     * @param stageOrder stageOrder
     * @return {@link List }<{@link RepayPlanItemBo }>
     */
    private int getOverDueCounts(StageOrder stageOrder) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
        List<RepayPlanItemBo> overdueList = repayPlanItemBos.stream().filter(repayPlanItemBo -> {
            Date hbRepaidTime = new Date();
            if (repayPlanItemBo.getHbRepaidTime() != null) {
                hbRepaidTime = repayPlanItemBo.getHbRepaidTime();
            }
            return DateUtils.compareDate(hbRepaidTime, repayPlanItemBo.getAgreedRepayDate()) > 0;
        }).collect(Collectors.toList());
        return overdueList.size();
    }

    /**
     * 用户当前是否逾期
     *
     * @param order order
     * @return boolean
     */
    private boolean isUserExistCurrentOverDue(StageOrder order) {
        boolean isUserExistCurrentOverDue = false;
        // 判断当前这个人是否有逾期
        if (redisSerivce.hasKey(buildRedisKey(order.getUid()))) {
            return true;
        }
        List<StageOrder> stageOrders = stageOrderService.getInLendingOrderWithBLOBsByUid(order.getUid());
        // 过滤已经债转的
        stageOrders = stageOrders.stream().filter(stageOrder ->
                !Objects.equals(stageOrder.getDebtTransferLabel(), DebtTransferLabelEnum.TRANSFER_OUT.name())).collect(Collectors.toList());
        for (StageOrder stageOrder : stageOrders) {
            List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getStageOrderNo(), stageOrder.getFund());
            Optional<RepayPlanItemBo> minPlan = repayPlanItemBos.stream().filter(item -> ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == item.getHbStatus())
                    .min(Comparator.comparing(RepayPlanItemBo::getStageNo));
            if (minPlan.isPresent() && DateUtils.compareDate(new Date(), minPlan.get().getAgreedRepayDate()) > 0) {
                isUserExistCurrentOverDue = true;
                redisSerivce.setIfAbsent(buildRedisKey(order.getUid()), stageOrder.getStageOrderNo(), 25, TimeUnit.HOURS);
                return isUserExistCurrentOverDue;
            }
        }
        return isUserExistCurrentOverDue;
    }

    /**
     * 构建redis密钥
     *
     * @param uid uid
     */
    private String buildRedisKey(String uid) {
        return String.format(REDIS_KEY, uid, new DateTime().toString("yyyyMMdd"));
    }

    @Override
    public int getOrder() {
        return 15;
    }

}
