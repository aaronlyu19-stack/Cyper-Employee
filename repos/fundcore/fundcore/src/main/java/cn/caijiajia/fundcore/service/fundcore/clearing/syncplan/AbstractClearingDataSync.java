package cn.caijiajia.fundcore.service.fundcore.clearing.syncplan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public abstract class AbstractClearingDataSync {

    @Autowired
    protected ClearingConfigs clearingConfigs;

    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;

    /**
     * 提前结清打标，打标内容
     */
    protected static final List<String> settleFlagList = Arrays.asList("settle start","2","OD2");

    protected static final List<String> buybackFlagList = Arrays.asList("1","REBUY_SUCCESS","REBUY","BUYBACK","OVERDUE_REBUY_SUCCESS");

    protected ClearingExtraComponentBo buildExtraComponent(StagePlan stagePlan) {
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingExtraComponentBo.builder()
                .hbPreStatus(stagePlan.getHbPreStatus())
                .build();

        if (StringUtils.isEmpty(stagePlan.getExtraParam())) {
            return clearingExtraComponentBo;
        }
        try {
            JSONObject jsonObject = JSONObject.parseObject(stagePlan.getExtraParam());
            if(jsonObject.containsKey("bankAmount")) {
                clearingExtraComponentBo.setBankAmount(Optional.ofNullable(jsonObject.getBigDecimal("bankAmount")).orElse(BigDecimal.ZERO).intValue());
                clearingExtraComponentBo.setRepaidBankAmount(Optional.ofNullable(jsonObject.getBigDecimal("bankAmount")).orElse(BigDecimal.ZERO).intValue());
                clearingExtraComponentBo.setShuheAmount(Optional.ofNullable(jsonObject.getBigDecimal("shuheAmount")).orElse(BigDecimal.ZERO).intValue());
                clearingExtraComponentBo.setRepaidShuHeAmount(Optional.ofNullable(jsonObject.getBigDecimal("shuheAmount")).orElse(BigDecimal.ZERO).intValue());
            }
            return clearingExtraComponentBo;
        } catch (Exception e) {
            log.warn("构建成分异常,{}", JSON.toJSONString(stagePlan), e);
            return clearingExtraComponentBo;
        }

    }

    /**
     * 仅仅是对stage_plan 的数据进行转换，转换统一的格式在进行处理
     * @param stagePlans
     * @param stageOrder
     */
    protected void convertStagePlan(List<StagePlan> stagePlans, StageOrder stageOrder) {
        try {
            if(!StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getFundStatus()) || clearingConfigs.getNotNeedShrinkBanks().contains(stageOrder.getFund())) {
                return;
            }
            stagePlans = stagePlans.stream().sorted(Comparator.comparingInt(StagePlan::getStageNo)).collect(Collectors.toList());

            StagePlan startStagePlan = null;
            int start = 0;
            // 首先获取 有无缩期金额的期数
            for (int i = 0; i < stagePlans.size() -1; i++) {
                StagePlan stagePlan = stagePlans.get(i);
                if (!StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
                    return;
                }
                StagePlan nextStagePlan = stagePlans.get(i + 1);
                Integer actualAmount = Optional.ofNullable(stagePlan.getActualAmount()).orElse(0);
                Integer principal = stagePlan.getPrincipal();
                Integer nextPrincipal = nextStagePlan.getPrincipal();
                if (actualAmount.intValue() >= IntegerMathUtil.add(principal, nextPrincipal)) {
                    startStagePlan = stagePlan;
                    start = i;
                    break;
                }
            }
            if (startStagePlan == null) {
                return;
            }
            // 存在缩期的stage_plan，则将之后的actualAmount 设置为本金
            // 将剩余的金额作为开始期数的actualAmount
            Integer shrinkAmount = startStagePlan.getActualAmount();
            for (int i = start + 1; i < stagePlans.size(); i++) {
                StagePlan stagePlan = stagePlans.get(i);
                stagePlan.setActualAmount(stagePlan.getPrincipal());
                shrinkAmount -= stagePlan.getPrincipal();
            }
            startStagePlan.setActualAmount(shrinkAmount);
        } catch (Exception e) {
            log.warn("同步还款计划，二清处理异常,{}", JSON.toJSONString(stagePlans), e);
        }

    }

    protected Integer getSettleStartStageNo(List<StagePlan> stagePlans) {
        // is_settle_up_start  FUND_SETTLE_STATUS_FLAG       aheadStatus                      plan.setIsSettleUpStart("2"); FUND_SETTLE_STATUS_FLAG   OD2
        Optional<StagePlan> optionalStagePlan = stagePlans.stream().filter(plan -> settleFlagList.contains(plan.getIsSettleUpStart())).findFirst();
        return optionalStagePlan.isPresent() ? optionalStagePlan.get().getStageNo() : null;
    }

    protected void buildAlreadyPayOffPlan(RepayPlanItemBo itemBo,StagePlan stagePlan) {

        itemBo.setExtraComponent(JSON.toJSONString(buildExtraComponent(stagePlan)));

        if (!StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) || null == stagePlan.getActualAmount()) {
            return;
        }
        itemBo.setReconState(ReconResultStatus.SUCCESS.toString());
        itemBo.setFundStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : itemBo.getFundStatus());
        itemBo.setFundRepaidTime(stagePlan.getFundRepaidTime());
        itemBo.setLastActualRepaidDate(DateUtils.dateToString(itemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
        if(stagePlan.getIsMargin() != null && stagePlan.getIsMargin()) {
            ClearingRepayLabelEnum clearingRepayLabelEnum = ClearingRepayLabelEnum.COMPENSATORY;
            if (!StringUtils.isEmpty(stagePlan.getFundPreStatus()) && buybackFlagList.stream().anyMatch(flag -> stagePlan.getFundPreStatus().indexOf(flag) >= 0)) {
                clearingRepayLabelEnum = ClearingRepayLabelEnum.BUYBACK;
            }
            itemBo.setDueLabel(clearingRepayLabelEnum.getCode());
            itemBo.setActualLabel(clearingRepayLabelEnum.getCode());
        } else {
            itemBo.setDueLabel(ClearingRepayLabelEnum.BENEFIT.getCode());
            itemBo.setActualLabel(ClearingRepayLabelEnum.BENEFIT.getCode());
        }
        Integer actualAmount = stagePlan.getActualAmount();
        int principal = itemBo.getDuePrincipal(), interest = 0, penalty = 0;
        if (actualAmount > 0) {
            int oriPrincipal = Optional.ofNullable(stagePlan.getPrincipal()).orElse(0);
            int oriInterest = Optional.ofNullable(stagePlan.getInterest()).orElse(0);
            principal = oriPrincipal;
            if ((actualAmount - oriPrincipal) > 0) {
                if (actualAmount - oriPrincipal - oriInterest > 0) {
                    interest = oriInterest;
                    penalty = actualAmount - oriPrincipal - oriInterest;
                } else {
                    interest = actualAmount - oriPrincipal;
                }
            } else {
                principal = actualAmount;
            }
        }

        // 实结
        itemBo.setActualRepaidPrincipal(principal);
        itemBo.setActualRepaidInterest(interest);
        itemBo.setActualRepaidPenalty(penalty);
        itemBo.setActualRepaidCharge(0);
        itemBo.setActualRepaidBreachOverdue(0);
        itemBo.setActualRepaidBreachEarlySettle(0);
        itemBo.setActualRepaidFee(0);
        itemBo.setActualRepaidAmcServiceFee(0);
        itemBo.setActualRepaidTotalAmount(actualAmount);
        // 应还
        itemBo.setDuePrincipal(principal);
        itemBo.setDueInterest(interest);
        itemBo.setDuePenalty(penalty);
        itemBo.setDueCharge(0);
        itemBo.setDueBreachOverdue(0);
        itemBo.setDueBreachEarlySettle(0);
        itemBo.setDueReduAmount(0);
        itemBo.setDueFee(0);
        itemBo.setDueAmcServiceFee(0);
        itemBo.setDueTotalAmount(actualAmount);


        // 应结
        itemBo.setRepaidPrincipal(principal);
        itemBo.setRepaidInterest(interest);
        itemBo.setRepaidPenalty(penalty);
        itemBo.setRepaidCharge(0);
        itemBo.setRepaidBreachOverdue(0);
        itemBo.setRepaidBreachEarlySettle(0);
        itemBo.setRepaidFee(0);
        itemBo.setRepaidAmcServiceFee(0);
        itemBo.setRepaidTotalAmount(actualAmount);

        // 未还
        itemBo.setUnpaidPrincipal(0);
        itemBo.setUnpaidInterest(0);
        itemBo.setUnpaidFee(0);
        itemBo.setUnpaidCharge(0);
        itemBo.setUnpaidReduAmount(0);
        itemBo.setUnpaidPenalty(0);
        itemBo.setUnpaidBreachEarlySettle(0);
        itemBo.setUnpaidBreachOverdue(0);
        itemBo.setUnpaidAmcServiceFee(0);
        itemBo.setUnpaidTotalAmount(0);
    }

    protected Integer defaultInt(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

}
