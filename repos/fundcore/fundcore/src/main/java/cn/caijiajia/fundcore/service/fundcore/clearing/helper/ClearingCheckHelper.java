package cn.caijiajia.fundcore.service.fundcore.clearing.helper;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.RepayPlanSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 二清公共 助手
 **/
@Slf4j
@Component
public class ClearingCheckHelper {

    @Autowired
    private ClearingConfigs clearingConfigs;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 二清是否支持该资方
     *
     * @param bank
     * @return
     */
    public boolean supportBank(String bank) {
        return clearingConfigs.getClearingBank().contains(bank);
    }

    /**
     * 校验是否是轻资产
     *
     * @param stageOrder
     * @return
     */
    public boolean ifLightAsset(StageOrder stageOrder) {
        String bank = stageOrder.getFund();
        String assetId = stageOrder.getAssetId();
        return fundConfigService.ifLightAsset(bank, assetId);
    }


    /**
     * 校验是否是轻资产
     *
     * @param stageOrder
     * @return
     */
    public boolean ifHeavyAsset(StageOrder stageOrder) {
        try {
            String bank = stageOrder.getFund();
            String assetId = stageOrder.getAssetId();
            return fundConfigService.ifHeavyAsset(bank, assetId);
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * 支持接口结算
     *
     * @param stageOrder
     * @return
     */
    public boolean supportInterfaceSettlement(StageOrder stageOrder) {
        boolean ifLight = ifLightAsset(stageOrder);
        boolean supportSettlement = clearingConfigs.getSupportInterfaceSettlementAssetIds().contains(stageOrder.getAssetId());
        return ifLight || supportSettlement;
    }


    /**
     * 检查是否提前还款
     *
     * @param stageOrder
     * @param repayPlanItemBo
     * @return
     */
    public boolean checkEarlyRepay(StageOrder stageOrder, StagePlan lastStagePlan, RepayPlanItemBo repayPlanItemBo) {
        return (lastStagePlan != null && lastStagePlan.getStageNo().equals(stageOrder.getTotalStage()) && stagePlanService.isRepayAdvance(lastStagePlan, stageOrder.getFund())) || (StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus())
                && repayPlanItemBo.getHbRepaidTime() != null
                && stageOrder.getSettleUpAt() != null
                && DateUtils.compareDateByMonth(repayPlanItemBo.getHbRepaidTime(), stageOrder.getSettleUpAt())
                && repayPlanItemBo.getAgreedRepayDate().compareTo(DateUtils.getStartTimeOfDay(repayPlanItemBo.getHbRepaidTime())) >= 0);
    }

    public static Integer checkOrDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }


    public void checkRepaySnapshot(RepayPlanSnapshot repayPlanSnapshot) {
        dueAdjustEventValidate(repayPlanSnapshot);
        settleEventValidate(repayPlanSnapshot);
    }

    private void dueAdjustEventValidate(RepayPlanSnapshot repayPlanSnapshot) {
        if (ClearingChangeSceneEnum.DUE_ADJUST.getCode().equals(repayPlanSnapshot.getRsv3())) {
            List<String> errorCheck = new ArrayList<>(5);
            if (!Objects.equals(repayPlanSnapshot.getRepaidTotalAmount(), repayPlanSnapshot.getPreRepaidTotalAmount())) {
                errorCheck.add("应结金额变更");
            }
            if (!Objects.equals(repayPlanSnapshot.getDueLabel(), repayPlanSnapshot.getPreDueLabel())) {
                errorCheck.add("应打标变更");
            }
            if (!Objects.equals(repayPlanSnapshot.getActualLabel(), repayPlanSnapshot.getPreActualLabel())) {
                errorCheck.add("实打标变更");
            }
            if (!Objects.equals(repayPlanSnapshot.getActualRepaidTotalAmount(), repayPlanSnapshot.getPreActualRepaidTotalAmount())) {
                errorCheck.add("实结金额变更");
            }
            if (CollectionUtils.isEmpty(errorCheck)) {
                return;
            }
            log.warn(String.format("二清应值调整事件，校验异常,%s,数据 %s", JSON.toJSONString(errorCheck), JSON.toJSONString(repayPlanSnapshot)));
        }
    }

    private void settleEventValidate(RepayPlanSnapshot repayPlanSnapshot) {
        if (ClearingChangeSceneEnum.SETTLEMENT.getCode().equals(repayPlanSnapshot.getRsv3())) {
            List<String> errorCheck = new ArrayList<>(10);
            if (Objects.isNull(repayPlanSnapshot.getDueTotalAmount())) {
                errorCheck.add("应还总额为空");
            }
            if (Objects.isNull(repayPlanSnapshot.getActualRepaidTotalAmount())) {
                errorCheck.add("实还总额为空");
            }
            if (Objects.isNull(repayPlanSnapshot.getActualLabel())) {
                errorCheck.add("实打标为空");
            }
            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(repayPlanSnapshot.getExtraComponent());
            if (ClearingRepayLabelEnum.BENEFIT.getCode().equals(repayPlanSnapshot.getActualLabel()) && StringUtils.isBlank(clearingExtraComponentBo.getDeductChannel())) {
                errorCheck.add("分润还款扣款渠道为空");
            }
            if (Objects.isNull(repayPlanSnapshot.getLastActualRepaidDate())) {
                errorCheck.add("结算日期为空");
            }
            if (!Objects.equals(repayPlanSnapshot.getRepaidTotalAmount(), repayPlanSnapshot.getPreRepaidTotalAmount())) {
                errorCheck.add("应还总额变更");
            }
            if (!Objects.equals(repayPlanSnapshot.getDueLabel(), repayPlanSnapshot.getPreDueLabel())) {
                errorCheck.add("应打标变更");
            }
            if (CollectionUtils.isEmpty(errorCheck)) {
                return;
            }
            log.warn(String.format("二清实结算事件，校验异常,%s,数据 %s", JSON.toJSONString(errorCheck), JSON.toJSONString(repayPlanSnapshot)));
        }
    }

    public boolean ifFetchLocalPlan(String bank, String assetId) {
        if (fundConfigService.ifLightAsset(bank, assetId)) {
            return false;
        }
        if (clearingConfigs.getSupportInterfaceSettlementAssetIds().contains(assetId)) {
            return false;
        }
        return true;
    }


    public boolean ifStandardBenefitBanks(String bank) {
        return clearingConfigs.getStandardBenefitBanks().contains(bank)
                ||
                clearingConfigs.getStandardBenefitBanks().contains(bank + "&" + TransType.REPAY.name());
    }
    public boolean ifStandardBenefitNotifyBanks(String bank) {
        return clearingConfigs.getStandardBenefitBanks().contains(bank) ||
                clearingConfigs.getStandardBenefitBanks().contains(bank + "&" + TransType.BATCH_DEDUCT.name());
    }
}
