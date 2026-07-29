package cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.bank;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.CommonRepaySuccessBuilder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 富民还款成功处理类
 */
@Slf4j
@Service
public class FmbankRepaySuccessBuilder extends CommonRepaySuccessBuilder {
    @Autowired
    private ClearingConfigs clearingConfigs;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    private static List<String> FMBANK_36_ASSETIDS = new ArrayList<>(Arrays.asList("FMBANK_ZSPH_36", "FMBANK_YLC_36", "FMXWDBANK_YLC_36"));

    @Override
    public boolean supportBuild(StageOrder stageOrder) {
        return BankEnum.FMBANK.name().equals(stageOrder.getFund());
    }


    @Override
    protected List<RepayPlanItemBo> buildRepayPlanItems(List<RepayPlanStoreResult.RepayPlan> assetPlans, BuildItemBo buildItemBo) {
        List<RepayPlanItemBo> result = new ArrayList<>();
        for (RepayPlanStoreResult.RepayPlan assetPlan : assetPlans) {
            result.add(buildItem(assetPlan, buildItemBo, assetPlans));
        }
        log.info("fmbank_repay_success_build_repayPlanItemBo is {}, 流水号:{}", JSON.toJSONString(result), buildItemBo.getRepayTransBo().getBizSerial());
        return result;
    }

    private RepayPlanItemBo buildItem(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo, List<RepayPlanStoreResult.RepayPlan> assetPlans) {
        RepayPlanItemBo repayPlanItemBo = super.buildItem(assetPlan, buildItemBo);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayPlanItemBo.getStageOrderNo());
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        TransLog transLog = transLogService.getRepayTransLogsByStageOrder(stageOrder.getStageOrderNo(), Collections.min(buildItemBo.getRStageList()));


        // 是否是回购
        Boolean isBuyBack = Optional.ofNullable(repayTransBo.getIsMargin()).orElse(false);
        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId())) {
            // 设置实还 和 应还
            boolean isUpdate = setActualAmountAndReturnIsUpdate(assetPlan, buildItemBo, assetPlans, repayPlanItemBo);
            log.info("fmbank_repay_plan_build_is_update {}, {}, {}", isUpdate, assetPlan.getStageNo(), buildItemBo.getRepayTransBo().getBizSerial());
            if (repayPlanItemBo.getActualRepaidTotalAmount() != null && repayPlanItemBo.getActualRepaidTotalAmount() > 0 && isUpdate) {
                repayPlanItemBo.setFundRepaidTime(Optional.ofNullable(repayPlanItemBo.getFundRepaidTime()).orElse(new Date()));
                repayPlanItemBo.setActualLabel(isBuyBack ? ClearingRepayLabelEnum.BUYBACK.getCode() : ClearingRepayLabelEnum.BENEFIT.getCode());
                repayPlanItemBo.setLastActualRepaidDate(DateUtils.dateToString(repayPlanItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));

                if (ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() != repayPlanItemBo.getFundStatus()) {
                    repayPlanItemBo.setFundStatus(ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
                }

                ClearingExtraComponentBo clearingExtraComponentBo = Optional.ofNullable(repayPlanItemBo.getExtraComponent()).map(str -> JSON.parseObject(str, ClearingExtraComponentBo.class)).orElseGet(ClearingExtraComponentBo::new);
                clearingExtraComponentBo.setUpdateBizSerial(buildItemBo.getRepayTransBo().getBizSerial());
                if (StringUtils.isBlank(clearingExtraComponentBo.getDeductChannel())) {
                    clearingExtraComponentBo.setDeductChannel(transLog != null && StringUtils.isNotBlank(transLog.getDeductChannel()) ? transLog.getDeductChannel() : RepayChannelEnum.PAYMENT.name());
                }
                repayPlanItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
            }

            // 设置未还
            buildUnpaidAmount(repayPlanItemBo, repayPlanItemBo);

            log.info("富民还款成功后更新repayPlan应还未还：{}", JSON.toJSONString(repayPlanItemBo));
        }
        return repayPlanItemBo;
    }

    private boolean setActualAmountAndReturnIsUpdate(RepayPlanStoreResult.RepayPlan assetPlan, BuildItemBo buildItemBo, List<RepayPlanStoreResult.RepayPlan> assetPlans, RepayPlanItemBo repayPlanItemBo) {
        Map<Integer, RepayPlanItemBo> currRepayPlanItemMap = buildItemBo.getOriRepayPlanItemMap();
        // 由于会调用多次，但实还只需要更新一次，所以需要做幂等判断
        String updateBizSerialFromDB = Optional.ofNullable(currRepayPlanItemMap).map(map -> map.get(assetPlan.getStageNo()))
                .map(RepayPlanItemBo::getExtraComponent)
                .map(str -> JSON.parseObject(str, ClearingExtraComponentBo.class))
                .map(ClearingExtraComponentBo::getUpdateBizSerial)
                .orElse(null);

        if (buildItemBo.getRepayTransBo().getBizSerial().equals(updateBizSerialFromDB)) {
            repayPlanItemBo.setDuePrincipal(assetPlan.getPrincipal());
            repayPlanItemBo.setDueInterest(assetPlan.getInterest());
            repayPlanItemBo.setDueTotalAmount(assetPlan.getTotalAmount());
            repayPlanItemBo.setDuePenalty(assetPlan.getDamageFee());
            repayPlanItemBo.setDueFee(0);
            log.info("该分期已更新实还，bizSerial：{}, 分期信息：{},{}", updateBizSerialFromDB, repayPlanItemBo.getStageOrderNo(), repayPlanItemBo.getStagePlanNo());
            return false;
        }

        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        Integer minStage = Optional.ofNullable(repayTransBo).map(RepayTransBo::getStageNoList).map(stageNoList -> stageNoList.stream().min(Integer::compareTo).get()).orElse(null);
        Integer maxStage = Optional.ofNullable(repayTransBo).map(RepayTransBo::getStageNoList).map(stageNoList -> stageNoList.stream().max(Integer::compareTo).get()).orElse(null);

        // 设置实还
        boolean isAdvanceSettleFlag = buildItemBo.getStageOrder().getTotalStage().equals(maxStage) && stagePlanService.isRepayAdvance(buildItemBo.getStagePlanMap().get(maxStage));
        log.info("fmbank builder repayPlanItemBo_assetPlan_is: {}, isAdvanceSettleFlag: {}", JSON.toJSONString(assetPlan), isAdvanceSettleFlag);
        // 如果是提前结清 且 循环的是当前期。 缩期，金额缩到首期
        if (isAdvanceSettleFlag) {
            // 如果是提前结清，用户还款最小期 与 当前循环的期数一致
            if (minStage.equals(assetPlan.getStageNo())) {
                Optional.ofNullable(repayTransBo.getRepayResult()).map(RepayResult::getRepayExts).ifPresent(components -> {
                    RepayPlanItemBo planItemBo = currRepayPlanItemMap.get(assetPlan.getStageNo());
                    // 金额都是累加
                    List<Integer> otherStageNos = repayTransBo.getRepayReq().getStagePlans().stream()
                            .filter(stagePlanBo -> !stagePlanBo.getStage().equals(assetPlan.getStageNo()))
                            .map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());

                    List<RepayPlanStoreResult.RepayPlan> otherRepayPlans = assetPlans.stream().filter(repayPlan -> otherStageNos.contains(repayPlan.getStageNo())).collect(Collectors.toList());

                    Integer totalDuePrincipal = 0, totalDueInterest = 0, totalPenalty = 0, totalAmount = 0;
                    for (RepayPlanStoreResult.RepayPlan repayPlan : otherRepayPlans) {
                        totalDuePrincipal += repayPlan.getPrincipal();
                        totalAmount += repayPlan.getPrincipal();
                    }

                    repayPlanItemBo.setActualRepaidPrincipal(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidPrincipal(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.PRINCIPAL.name()), 0) - totalDuePrincipal);
                    repayPlanItemBo.setActualRepaidInterest(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidInterest(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.FEE.name()), 0) - totalDueInterest);
                    repayPlanItemBo.setActualRepaidPenalty(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidPenalty(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.INTEREST.name()), 0) - totalPenalty);
                    repayPlanItemBo.setActualRepaidTotalAmount(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidTotalAmount(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.AMOUNT.name()), 0) - totalAmount);
                });
            } else {
                repayPlanItemBo.setActualRepaidPrincipal(assetPlan.getPrincipal());
                repayPlanItemBo.setActualRepaidInterest(0);
                repayPlanItemBo.setActualRepaidPenalty(0);
                repayPlanItemBo.setActualRepaidTotalAmount(assetPlan.getPrincipal());
            }
            // 提前结清用【实还】 覆盖【应还】
            log.info("fmbank builder repayPlanItemBo update due is: {}, isAdvanceSettleFlag: is true", JSON.toJSONString(repayPlanItemBo));
            repayPlanItemBo.setDuePrincipal(repayPlanItemBo.getActualRepaidPrincipal());
            repayPlanItemBo.setDueInterest(repayPlanItemBo.getActualRepaidInterest());
            repayPlanItemBo.setDueTotalAmount(repayPlanItemBo.getActualRepaidTotalAmount());
            repayPlanItemBo.setDuePenalty(repayPlanItemBo.getActualRepaidPenalty());
            repayPlanItemBo.setDueFee(repayPlanItemBo.getActualRepaidFee());
        } else {
            // 非提前结清，获取当前还款的期数，只有还款的期数与循环的一致，才赋值
            if (Objects.equals(minStage, assetPlan.getStageNo())) {
                Optional.ofNullable(repayTransBo.getRepayResult()).map(RepayResult::getRepayExts).ifPresent(components -> {
                    RepayPlanItemBo planItemBo = currRepayPlanItemMap.get(assetPlan.getStageNo());
                    // 金额都是累加
                    repayPlanItemBo.setActualRepaidPrincipal(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidPrincipal(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.PRINCIPAL.name()), 0));
                    repayPlanItemBo.setActualRepaidInterest(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidInterest(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.FEE.name()), 0));
                    repayPlanItemBo.setActualRepaidPenalty(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidPenalty(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.INTEREST.name()), 0));
                    repayPlanItemBo.setActualRepaidTotalAmount(ObjectUtil.defaultIfNull(planItemBo.getActualRepaidTotalAmount(), 0) + ObjectUtil.defaultIfNull(MapUtil.getInt(components, ComponentsEnum.AMOUNT.name()), 0));
                });
            }
            // 设置应还
            repayPlanItemBo.setDuePrincipal(assetPlan.getPrincipal());
            repayPlanItemBo.setDueInterest(assetPlan.getInterest());
            repayPlanItemBo.setDueTotalAmount(assetPlan.getTotalAmount());
            repayPlanItemBo.setDuePenalty(assetPlan.getDamageFee());
            repayPlanItemBo.setDueFee(0);
            log.info("fmbank非提前结清,设置repayPlan应还,replanPlanItemBo={}", JSON.toJSONString(repayPlanItemBo));
        }
        return true;
    }

    @Override
    public String buildExtraComponent(RepayPlanItemBo itemBo, StagePlan stagePlan, BuildItemBo buildItemBo) {
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        clearingExtraComponentBo.setActualAmount(stagePlan.getActualAmount());
        clearingExtraComponentBo.setHbPreStatus(Optional.ofNullable(clearingExtraComponentBo.getHbPreStatus()).orElse(stagePlan.getHbPreStatus()));
        Optional.ofNullable(buildItemBo.getRepayTransBo()).ifPresent(v -> {
            RepayReq repayReq = v.getRepayReq();
            clearingExtraComponentBo.setBizSerial(repayReq == null ? null : repayReq.getRepayLiftToken());

        });
        // 存在扣款渠道，且未设置过扣款渠道
        if (StringUtils.isNotBlank(buildItemBo.getDeductChannel())) {
            clearingExtraComponentBo.setDeductChannel(buildItemBo.getDeductChannel());
        }

        // 获取本次更新最小的期数
        Integer minStage = Optional.ofNullable(buildItemBo.getRStageList() == null ? null : Collections.min(buildItemBo.getRStageList())).orElse(itemBo.getStageNo());
        RepayTransBo repayTransBo = buildItemBo.getRepayTransBo();
        if (repayTransBo == null || itemBo.getStageNo().intValue() != minStage.intValue()) {
            return JSON.toJSONString(clearingExtraComponentBo);
        }

        // 计算数禾担保费 和资方金额
        setShuheAmount(clearingExtraComponentBo, repayTransBo, itemBo);

        return JSON.toJSONString(clearingExtraComponentBo);
    }

    @Override
    protected void setShuheAmount(ClearingExtraComponentBo clearingExtraComponentBo, RepayTransBo repayTransBo, RepayPlanItemBo itemBo) {

        boolean ifRecordShuheAmount = false;
        if (StringUtils.isNotBlank(repayTransBo.getBizSerial())) {
            TransLog transLog = transLogService.findTransLogByBizSerial(repayTransBo.getBizSerial());
            ifRecordShuheAmount = Objects.equals(itemBo.getFund(), transLog.getDeductChannel());
        }
        if (clearingConfigs.getFundSubAccountBanks().contains(itemBo.getFund())) {
            ifRecordShuheAmount = true;
        }
        // 存在还款试算
        if (repayTransBo.getRepayTrialResp() != null && repayTransBo.getRepayReq() != null && ifRecordShuheAmount) {
            // 如果存在还款试算结果和还款请求，且未资方扣款，则获取对应担保费和资方金额
            // 资方扣款，纪录拓展参数
            Integer repayTotal = Optional.ofNullable(repayTransBo.getRepayReq().getRepayTotal()).orElse(0);
            Integer trialAmount = Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).orElse(BigDecimal.ZERO).intValue();
            if (trialAmount >= 0) {
                clearingExtraComponentBo.setBankAmount(trialAmount);
                clearingExtraComponentBo.setRepaidBankAmount(trialAmount);
                clearingExtraComponentBo.setShuheAmount(checkAmount(getShuheAmt(repayTransBo.getRepayReq(), trialAmount)));
                clearingExtraComponentBo.setRepaidShuHeAmount(checkAmount(getShuheAmt(repayTransBo.getRepayReq(), trialAmount)));
                //线下,deductChannel不为FMBANK的时候,bankAmount = 0
                //因富民提前结清手续费会改为还呗自扣，当前表内shuheAmount用于记录提前结清手续费的值，以便后续运营对账清分：
                //因此对应repayplan扩展字段中：
                //线下还款：bankAmount、shuheAmount，都为0；
                //线上还款：bankAmount=该笔还款交易中，资方应收本息；shuheAmount=0；
                if (!BankEnum.FMBANK.name().equals(clearingExtraComponentBo.getDeductChannel()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
                    clearingExtraComponentBo.setBankAmount(0);
                    clearingExtraComponentBo.setRepaidBankAmount(0);
                    clearingExtraComponentBo.setShuheAmount(0);
                    clearingExtraComponentBo.setRepaidShuHeAmount(0);
                }
                if (BankEnum.FMBANK.name().equals(clearingExtraComponentBo.getDeductChannel()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
                    // 联合贷资金包：非提前结清时shuheAmount置0，提前结清时保留；非联合贷资金包置0
                    if (!StringUtils.contains(repayTransBo.getAssetId(), "FMBANK_LHD_")) {
                        clearingExtraComponentBo.setShuheAmount(0);
                    }
                    clearingExtraComponentBo.setRepaidShuHeAmount(0);
                }
                return;
            }
        }

        // 从还款结果的成分中获取
        if (repayTransBo.getRepayResult() != null && CollectionUtils.isNotEmpty(repayTransBo.getRepayResult().getComponents())) {
            Integer bankAmount = repayTransBo.getRepayResult().getComponents().stream()
                    .filter(item -> !ComponentsEnum.WARRANTY_FEE.name().equals(item.getType()))
                    .mapToInt(item -> Optional.ofNullable(item.getAmount()).orElse(0))
                    .sum();
            clearingExtraComponentBo.setBankAmount(bankAmount);
            clearingExtraComponentBo.setRepaidBankAmount(bankAmount);
            int repayAmount = Optional.ofNullable(repayTransBo.getRepayResult().getRepayAmount()).orElse(0L).intValue();
            clearingExtraComponentBo.setShuheAmount(checkAmount(getShuheAmt(repayTransBo.getRepayReq(), repayAmount, bankAmount)));
            clearingExtraComponentBo.setRepaidShuHeAmount(checkAmount(getShuheAmt(repayTransBo.getRepayReq(), repayAmount, bankAmount)));
            //线下,deductChannel不为FMBANK的时候,bankAmount = 0
            if (!BankEnum.FMBANK.name().equals(clearingExtraComponentBo.getDeductChannel()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
                clearingExtraComponentBo.setBankAmount(0);
                clearingExtraComponentBo.setRepaidBankAmount(0);
                clearingExtraComponentBo.setShuheAmount(0);
                clearingExtraComponentBo.setRepaidShuHeAmount(0);
            }
            if (BankEnum.FMBANK.name().equals(clearingExtraComponentBo.getDeductChannel()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
                // 联合贷资金包：非提前结清时shuheAmount置0，非联合贷资金包置0
                if (!StringUtils.contains(repayTransBo.getAssetId(), "FMBANK_LHD_")) {
                    clearingExtraComponentBo.setShuheAmount(0);
                }
                clearingExtraComponentBo.setRepaidShuHeAmount(0);
            }
            return;
        }

        // 正常还款
        if (repayTransBo.getRepayReq() != null && ifRecordShuheAmount) {
            Integer repayTotal = Optional.ofNullable(repayTransBo.getRepayReq().getRepayTotal()).orElse(0);

            clearingExtraComponentBo.setBankAmount(itemBo.getDueTotalAmount());
            clearingExtraComponentBo.setShuheAmount(checkAmount(getShuheAmt(repayTransBo.getRepayReq(), repayTotal, clearingExtraComponentBo.getBankAmount())));
            clearingExtraComponentBo.setRepaidShuHeAmount(checkAmount(getShuheAmt(repayTransBo.getRepayReq(), repayTotal, clearingExtraComponentBo.getBankAmount())));
            clearingExtraComponentBo.setRepaidBankAmount(itemBo.getDueTotalAmount());
            //线下,deductChannel不为FMBANK的时候,bankAmount = 0
            if (!BankEnum.FMBANK.name().equals(clearingExtraComponentBo.getDeductChannel()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
                clearingExtraComponentBo.setBankAmount(0);
                clearingExtraComponentBo.setRepaidBankAmount(0);
                clearingExtraComponentBo.setShuheAmount(0);
                clearingExtraComponentBo.setRepaidShuHeAmount(0);
            }
            if (BankEnum.FMBANK.name().equals(clearingExtraComponentBo.getDeductChannel()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
                // 联合贷资金包：非提前结清时shuheAmount置0，提前结清时保留；非联合贷资金包置0
                if (!StringUtils.contains(repayTransBo.getAssetId(), "FMBANK_LHD_")) {
                    clearingExtraComponentBo.setShuheAmount(0);
                }
                clearingExtraComponentBo.setRepaidShuHeAmount(0);
            }

        }

    }

    private Integer getShuheAmt(RepayReq repayReq, Integer trialAmount) {

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
        if (stageOrder != null && !CollectionUtils.isEmpty(repayReq.getStagePlans()) && StringUtils.isNotBlank(repayReq.getBizSerial()) && FMBANK_36_ASSETIDS.contains(stageOrder.getAssetId())) {
            TransLog transLog = transLogService.findTransLogByBizSerial(repayReq.getBizSerial());
            if (transLog != null && TransType.INCOME.toString().equals(transLog.getTransType())) {
                Integer totalAmt = 0;
                for (RepayReq.StagePlanBo stagePlanBo : repayReq.getStagePlans()) {
                    Integer principal = stagePlanBo.getPrincipal() == null ? 0 : stagePlanBo.getPrincipal();
                    Integer interest = stagePlanBo.getFee() == null ? 0 : stagePlanBo.getFee();
                    Integer prePaymentFee = stagePlanBo.getPrePaymentFee() == null ? 0 : stagePlanBo.getPrePaymentFee();
                    totalAmt += principal + interest + prePaymentFee;
                }
                if (totalAmt > trialAmount) {
                    return totalAmt - trialAmount;
                } else {
                    return 0;
                }
            }
        }

        return repayReq.getRepayTotal() - trialAmount;
    }

    private Integer getShuheAmt(RepayReq repayReq, Integer repayAmount, Integer bankAmount) {
        if (repayReq != null) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
            if (stageOrder != null && !CollectionUtils.isEmpty(repayReq.getStagePlans()) && StringUtils.isNotBlank(repayReq.getBizSerial()) && FMBANK_36_ASSETIDS.contains(stageOrder.getAssetId())) {
                TransLog transLog = transLogService.findTransLogByBizSerial(repayReq.getBizSerial());
                if (transLog != null && TransType.INCOME.toString().equals(transLog.getTransType())) {
                    return 0;
                }
            }
        }
        return repayAmount - bankAmount;
    }

    /**
     * 灵活还款处理当期和之后其次的还款计划，覆盖下父类方法，调用父类的灵活还款处理方法
     *
     * @param assetPlans
     * @param stageList
     * @return
     * @author bazhandao
     * @date 2023-07-19
     */
    @Override
    protected List<RepayPlanStoreResult.RepayPlan> filterAssetPlans(List<RepayPlanStoreResult.RepayPlan> assetPlans, List<Integer> stageList) {
        log.info("fmbank灵活还款filterAssetPlans, assetPlants={}, stageList={}", JSON.toJSONString(assetPlans), JSON.toJSONString(stageList));
        if (org.springframework.util.CollectionUtils.isEmpty(stageList)) {
            return assetPlans;
        }
        // 灵活还款，大于等于当前期次的都返回进行处理，更新stage_plan应还金额
        return assetPlans.stream().filter(repayPlan -> repayPlan.getStageNo() >= stageList.get(0)).collect(Collectors.toList());
    }

}
