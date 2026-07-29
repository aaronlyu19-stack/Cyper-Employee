package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.RepayModeEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 通用处理二清还款成功构建者
 **/
@Slf4j
@Service
public class CommonRepaySuccessBuilder extends AbstractRepaySuccessBuilder {

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return false;
    }

    @Override
    public List<RepayPlanItemBo> buildRepayPlanItemBo(BuildItemBo buildItemBo) {
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        List<Integer> stageList = stageList(repayTransBo);
        StageOrder stageOrder = buildItemBo.getStageOrder();
        ClearingQueryAssetPlanContext assetPlanContext = ClearingQueryAssetPlanContext.builder()
                .stageOrder(stageOrder)
                .uid(stageOrder.getUid())
                .loanNo(stageOrder.getLoanReceiptNo())
                .bank(stageOrder.getFund())
                .accessToken(Optional.ofNullable(repayTransBo).map(RepayTransBo::getAccessToken).orElse(null))
                .repayReq(Optional.ofNullable(repayTransBo).map(RepayTransBo::getRepayReq).orElse(null))
                .build();

        buildItemBo.setRStageList(stageList);

        // 调用资方接口获取资方最新的还款计划列表
        List<RepayPlanStoreResult.RepayPlan> assetPlans = clearingCommonService.listAssetPlan(assetPlanContext);

        // 只处理当前成功还款计划之后的数据
        assetPlans = filterAssetPlans(assetPlans, stageList);
        log.info("获取要更新的期数集合：{}", JSON.toJSONString(assetPlans));
        return buildRepayPlanItems(assetPlans, buildItemBo);
    }

    protected List<RepayPlanItemBo> buildRepayPlanItems(List<RepayPlanStoreResult.RepayPlan> assetPlans, BuildItemBo buildItemBo) {
        List<RepayPlanItemBo> result = new ArrayList<>();
        for (RepayPlanStoreResult.RepayPlan assetPlan : assetPlans) {
            result.add(buildItem(assetPlan, buildItemBo));
        }
        return result;
    }

    /**
     * 构建还款成功入库项参数
     *
     * @param buildItemBo
     * @return
     */
    protected RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        Map<Integer, RepayPlanItemBo> currRepayMap = buildItemBo.getOriRepayPlanItemMap();
        RepayPlanItemBo itemBo = new RepayPlanItemBo();
        BeanUtils.copyProperties(currRepayMap.get(assetPlan.getStageNo()), itemBo);

        // 构建还款成功引起的数据变更
        buildRepayUpdate(itemBo, assetPlan, buildItemBo);

        // 资方不支持还款计划查询 不更新应还
        if (buildItemBo.isNotSupportPlanQuery()) {
            return itemBo;
        }

        // 构建金额项（应还、未还、实还等）
        buildAmountItem(itemBo, buildItemBo, assetPlan);

        checkAndResetItemBo(itemBo,currRepayMap.get(assetPlan.getStageNo()),buildItemBo);
        return itemBo;
    }

    protected void buildRepayUpdate(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo) {
        StageOrder stageOrder = buildItemBo.getStageOrder();
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        RepayResult repayResult = repayTransBo == null ? new RepayResult() : Optional.ofNullable(repayTransBo.getRepayResult()).orElse(new RepayResult());
        boolean isOnline = buildItemBo.isOnline();
        List<Integer> stageList = buildItemBo.getRStageList();
        Map<Integer, StagePlan> stagePlanMap = buildItemBo.getStagePlanMap();
        StagePlan stagePlan = stagePlanMap.get(assetPlan.getStageNo());

        itemBo.setOrderId(stageOrder.getId().longValue());
        itemBo.setStageOrderNo(stageOrder.getStageOrderNo());
        itemBo.setStagePlanNo(stagePlan.getStagePlanNo());
        itemBo.setHbStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        itemBo.setFundStatus(StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()) ? ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() : ClearingRepayPlanStatusEnum.NOT_REPAY.getCode());
        itemBo.setHbRepaidTime(stagePlan.getHbRepaidTime());
        itemBo.setFundRepaidTime(repayResult.getRepayTime());
        itemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
        itemBo.setReconState(stagePlan.getReconState());

        if (!CollectionUtils.isEmpty(stageList) && stageList.contains(assetPlan.getStageNo())) {
            Integer lastStage = Optional.ofNullable(buildItemBo.getRStageList() == null ? null : Collections.max(buildItemBo.getRStageList())).orElse(itemBo.getStageNo());

            itemBo.setRepayMode(Optional.ofNullable(itemBo.getRepayMode()).orElse(isOnline ? RepayModeEnum.ONLINE.name() : RepayModeEnum.OFFLINE.name()));
            itemBo.setAheadStatus(checkEarlyRepay(stageOrder, stagePlanMap.get(lastStage),itemBo));
            itemBo.setExtraComponent(buildExtraComponent(itemBo,stagePlan, buildItemBo));
        }
    }


    protected void buildAmountItem(RepayPlanItemBo itemBo, BuildItemBo buildItemBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        Map<Integer, RepayPlanItemBo> currRepayMap = buildItemBo.getOriRepayPlanItemMap();

        RepayPlanItemBo repayPlanItemBo = currRepayMap.get(assetPlan.getStageNo());
        buildDueAmount(itemBo, assetPlan);

        if (!CollectionUtils.isEmpty(assetPlan.getRealComponents()) && itemBo.getFundRepaidTime() != null) {
            buildActualAmount(itemBo, assetPlan);

            buildUnpaidAmount(itemBo, itemBo);
        } else {
            buildUnpaidAmount(itemBo, repayPlanItemBo);
        }
    }

    /**
     * 构建应还成分
     *
     * @param itemBo
     * @param assetPlan
     */
    protected void buildDueAmount(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        //应还本金
        itemBo.setDuePrincipal(checkOrDefault(assetPlan.getPrincipal()));
        // 应还利息
        itemBo.setDueInterest(checkOrDefault(assetPlan.getInterest()));
        // 应还罚息
        itemBo.setDuePenalty(checkOrDefault(assetPlan.getDamageFee()));
        // 应还违约金（逾期）
        itemBo.setDueBreachOverdue(checkOrDefault(assetPlan.getOverFee()));
        // 应还违约金（提前结清）
        itemBo.setDueBreachEarlySettle(checkOrDefault(assetPlan.getBreachEarlySettle()));
        // 应还手续费
        itemBo.setDueFee(checkOrDefault(assetPlan.getFee()));
        // 应还保费
        itemBo.setDueCharge(checkOrDefault(assetPlan.getWarrantyFee()));
        // 应还减免
        itemBo.setDueReduAmount(checkOrDefault(assetPlan.getReduAmount()));
        // 总费用
        int dueTotalAmount = IntegerMathUtil.add(itemBo.getDuePrincipal(), itemBo.getDueBreachOverdue(), itemBo.getDueBreachEarlySettle(),
                itemBo.getDueFee(), itemBo.getDueCharge(), itemBo.getDuePenalty(), itemBo.getDueInterest());
        dueTotalAmount -= Optional.ofNullable(itemBo.getDueReduAmount()).orElse(0);
        itemBo.setDueTotalAmount(dueTotalAmount);
    }

    /**
     * 构建未还本金成分
     *
     * @param buildBo
     * @param sourceBo
     */
    protected void buildUnpaidAmount(RepayPlanItemBo buildBo, RepayPlanItemBo sourceBo) {

        // 更新对应未还信息
        buildBo.setUnpaidPrincipal(IntegerMathUtil.minus(buildBo.getDuePrincipal(), sourceBo.getActualRepaidPrincipal()));
        buildBo.setUnpaidInterest(IntegerMathUtil.minus(buildBo.getDueInterest(), sourceBo.getActualRepaidInterest()));
        buildBo.setUnpaidPenalty(IntegerMathUtil.minus(buildBo.getDuePenalty(), sourceBo.getActualRepaidPenalty()));
        buildBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(buildBo.getDueBreachOverdue(), sourceBo.getActualRepaidBreachOverdue()));
        buildBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(buildBo.getDueBreachEarlySettle(), sourceBo.getActualRepaidBreachEarlySettle()));
        buildBo.setUnpaidFee(IntegerMathUtil.minus(buildBo.getDueFee(), sourceBo.getActualRepaidFee()));
        buildBo.setUnpaidCharge(IntegerMathUtil.minus(buildBo.getDueCharge(), sourceBo.getActualRepaidCharge()));
        buildBo.setUnpaidReduAmount(buildBo.getDueReduAmount());
        int unpaidTotalAmount = IntegerMathUtil.add(buildBo.getUnpaidPrincipal(), buildBo.getUnpaidPenalty(), buildBo.getUnpaidInterest(), buildBo.getUnpaidBreachOverdue(),
                buildBo.getUnpaidBreachEarlySettle(), buildBo.getUnpaidFee(), buildBo.getUnpaidCharge());
        unpaidTotalAmount -= Optional.ofNullable(buildBo.getDueReduAmount()).orElse(0);
        buildBo.setUnpaidTotalAmount(unpaidTotalAmount);

    }

    /**
     * 构建实还成分
     *
     * @param itemBo
     * @param assetPlan
     */
    protected void buildActualAmount(RepayPlanItemBo itemBo, RepayPlanStoreResult.RepayPlan assetPlan) {
        Map<String, Integer> realComponentMap = assetPlan.getRealComponents().stream()
                .collect(Collectors.toMap(BankStagePlanBo.BalanceItem::getType, BankStagePlanBo.BalanceItem::getAmount));
        itemBo.setActualRepaidPrincipal(checkOrDefault(realComponentMap.get(ComponentsEnum.PRINCIPAL.name())));
        itemBo.setActualRepaidInterest(checkOrDefault(realComponentMap.get(ComponentsEnum.FEE.name())));
        itemBo.setActualRepaidPenalty(checkOrDefault(realComponentMap.get(ComponentsEnum.INTEREST.name())));
        itemBo.setActualRepaidCharge(checkOrDefault(realComponentMap.get(ComponentsEnum.WARRANTY_FEE.name())));
        itemBo.setActualRepaidBreachOverdue(checkOrDefault(realComponentMap.get(ComponentsEnum.LATE_FEE.name())));
        itemBo.setActualRepaidBreachEarlySettle(checkOrDefault(realComponentMap.get(ComponentsEnum.EARLY_SETTLE_FEE.name())));
        itemBo.setActualRepaidFee(checkOrDefault(realComponentMap.get(ComponentsEnum.MERCHANT_FEE.name())));
        int actualTotalAmount = IntegerMathUtil.add(itemBo.getActualRepaidPrincipal(), itemBo.getActualRepaidPenalty(), itemBo.getActualRepaidInterest(), itemBo.getActualRepaidBreachOverdue(),
                itemBo.getActualRepaidBreachEarlySettle(), itemBo.getActualRepaidFee(), itemBo.getActualRepaidCharge());
        itemBo.setActualRepaidTotalAmount(actualTotalAmount);
    }

    /**
     * 只处理当前成功还款计划之后的数据
     *
     * @param assetPlans
     * @param stageList
     * @return
     */
    protected List<RepayPlanStoreResult.RepayPlan> filterAssetPlans(List<RepayPlanStoreResult.RepayPlan> assetPlans, List<Integer> stageList) {
        if (CollectionUtils.isEmpty(stageList)) {
            return assetPlans;
        }
        return assetPlans.stream().filter(repayPlan -> stageList.contains(repayPlan.getStageNo())).collect(Collectors.toList());
    }

}
