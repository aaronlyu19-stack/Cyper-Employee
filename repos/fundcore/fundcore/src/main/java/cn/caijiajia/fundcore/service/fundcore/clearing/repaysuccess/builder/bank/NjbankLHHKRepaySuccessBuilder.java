package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 南京银行灵活还款后，更新应还、实结金额
 * @author zengxiaojie
 */
@Slf4j
@Service
public class NjbankLHHKRepaySuccessBuilder extends CommonRepaySuccessBuilder {

    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId()) && stageOrder.getFund().equals(BankEnum.NJBANK.toString());
    }

    @Override
    protected RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        RepayPlanItemBo repayPlanItemBo = super.buildItem(assetPlan, buildItemBo);
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();

        Map<String, Integer> componentAmount = new HashMap<>(8);

        // 当前本次还款
        List<PreRepayResp.AmountDetail> currentRealRepayComponents = Optional.ofNullable(repayTransBo.getRepayResult().getAmountDetails()).orElseGet(ArrayList::new);

        long isHaveChange = currentRealRepayComponents.stream()
                .filter(realPlanComponent -> realPlanComponent.getStage().equals(assetPlan.getStageNo()))
                .filter(detail -> detail.getAmount() > 0).count();

        // 是否是回购
        Boolean isBuyBack = Optional.ofNullable(repayTransBo.getIsMargin()).orElse(false);

        // 只变更实还
        if (isHaveChange > 0) {
            repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(repayPlanItemBo.getFundRepaidTime()).orElse(new Date()));
            repayPlanItemBo.setActualLabel(isBuyBack ? ClearingRepayLabelEnum.BUYBACK.getCode(): ClearingRepayLabelEnum.BENEFIT.getCode());
            repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));

            currentRealRepayComponents.stream().filter(realPlanComponent -> realPlanComponent.getStage().equals(assetPlan.getStageNo())).forEach(amountDetail -> {
                componentAmount.put(amountDetail.getRepayBalanceType(), amountDetail.getAmount());
            });

            List<StagePlan> stagePlans = stagePlanService.getStagePlansWithBlobs(repayTransBo.getOrderNo(), Lists.newArrayList(assetPlan.getStageNo()));
            RepayPlanStoreResult.RepayPlan plaExtraParam = JSONObject.parseObject(Optional.ofNullable(stagePlans.get(0)).map(plan -> plan.getExtraParam()).orElse(null), RepayPlanStoreResult.RepayPlan.class);
            // 历史累计已还
            List<BankStagePlanBo.BalanceItem> historyRealComponents = Optional.ofNullable(plaExtraParam.getRealComponents()).orElseGet(ArrayList::new);

            // 如果是灵活还款 实还 = 累计已还（脚本里已兼容，累计已还 = 当前 + 历史还） ，否则 实还 = 当前已还 + 累计已还（脚本里没有兼容当前）
            if (!RepaymentTypeEnum.ANY_REPAY.equals(repayTransBo.getRepaymentType())) {
                // 如果是到期还款，则直接拿还款计划【应值】 作为 【实结】
                if (RepaymentTypeEnum.DUE_REPAY.equals(repayTransBo.getRepaymentType())) {
                    componentAmount.put(ComponentsEnum.PRINCIPAL.name(), assetPlan.getPrincipal());
                    componentAmount.put(ComponentsEnum.FEE.name(), assetPlan.getInterest());
                    componentAmount.put(ComponentsEnum.AMOUNT.name(), assetPlan.getTotalAmount());
                    componentAmount.put(ComponentsEnum.INTEREST.name(), assetPlan.getDamageFee());
                } else {
                    historyRealComponents.stream().forEach(balanceItem -> {
                        componentAmount.entrySet().forEach(entry -> {
                            if (balanceItem.getType().equals(entry.getKey())) {
                                entry.setValue(balanceItem.getAmount() + entry.getValue());
                            }
                        });
                    });
                }
            } else {
                // 灵活还款
                componentAmount.clear();
                historyRealComponents.stream().forEach(balanceItem -> {
                    componentAmount.put(balanceItem.getType(), balanceItem.getAmount());
                });
            }

            // 设置实还金额
            componentAmount.entrySet().forEach(entry -> {
                if (ComponentsEnum.PRINCIPAL.name().equals(entry.getKey())) {
                    repayPlanItemBo.setActualRepaidPrincipal(entry.getValue());
                }
                if (ComponentsEnum.FEE.name().equals(entry.getKey())) {
                    repayPlanItemBo.setActualRepaidInterest(entry.getValue());
                }
                if (ComponentsEnum.INTEREST.name().equals(entry.getKey())) {
                    repayPlanItemBo.setActualRepaidPenalty(entry.getValue());
                }
                if (ComponentsEnum.AMOUNT.name().equals(entry.getKey())) {
                    repayPlanItemBo.setActualRepaidTotalAmount(entry.getValue());
                }
            });

            if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() != repayPlanItemBo.getFundStatus()) {
                repayPlanItemBo.setFundStatus(ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
            }
            String originExtraComponent = repayPlanItemBo.getExtraComponent();
            if (!Strings.isNullOrEmpty(originExtraComponent)) {
                Map map = JSON.parseObject(originExtraComponent, Map.class);
                map.put("planExtraParam", plaExtraParam);
                repayPlanItemBo.setExtraComponent(JSON.toJSONString(map));
            } else {
                repayPlanItemBo.setExtraComponent(JSON.toJSONString(plaExtraParam));
            }
        } else if (RepaymentTypeEnum.EARLY_SETTLE.equals(repayTransBo.getRepaymentType()) || isBuyBack){
            repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(repayPlanItemBo.getFundRepaidTime()).orElse(new Date()));
            // 如果是提前结清场景，由于缩期，金额都缩到最小期，对于非最小期，需要设置actual_amount金额为0
            repayPlanItemBo.setActualRepaidPrincipal(0);
            repayPlanItemBo.setActualRepaidInterest(0);
            repayPlanItemBo.setActualRepaidPenalty(0);
            repayPlanItemBo.setActualRepaidTotalAmount(0);
            repayPlanItemBo.setActualLabel(isBuyBack ? ClearingRepayLabelEnum.BUYBACK.getCode(): ClearingRepayLabelEnum.BENEFIT.getCode());
            repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
        }

        // 设置应还
        repayPlanItemBo.setDuePrincipal(assetPlan.getPrincipal());
        repayPlanItemBo.setDueInterest(assetPlan.getInterest());
        repayPlanItemBo.setDueTotalAmount(assetPlan.getTotalAmount());
        repayPlanItemBo.setDuePenalty(assetPlan.getDamageFee());
        repayPlanItemBo.setDueFee(0);


        buildUnpaidAmount(repayPlanItemBo,repayPlanItemBo);
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanItemBo.getExtraComponent());
        clearingExtraComponentBo.setDeductChannel(RepayChannelEnum.PAYMENT.name());
        repayPlanItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
        return repayPlanItemBo;
    }

    @Override
    public boolean supportInterfaceSettlement(StageOrder stageOrder) {
        return AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId());
    }

    /**
     * 灵活还款处理当期和之后其次的还款计划，覆盖下父类方法，调用父类的灵活还款处理方法
     * @author bazhandao
     * @date 2023-07-19
     * @param assetPlans
     * @param stageList
     * @return
     */
    @Override
    protected List<RepayPlanStoreResult.RepayPlan> filterAssetPlans(List<RepayPlanStoreResult.RepayPlan> assetPlans, List<Integer> stageList) {
        if (CollectionUtils.isEmpty(stageList)) {
            return assetPlans;
        }
        // 灵活还款，大于等于当前期次的都返回进行处理，更新stage_plan应还金额
        return assetPlans.stream().filter(repayPlan -> repayPlan.getStageNo() >= stageList.get(0)).collect(Collectors.toList());
    }

}
