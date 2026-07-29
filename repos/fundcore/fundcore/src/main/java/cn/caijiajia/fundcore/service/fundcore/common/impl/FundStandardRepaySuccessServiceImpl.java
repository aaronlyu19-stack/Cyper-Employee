package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.RepayPlanMode;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.FundStandardRepaySuccessPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.fundcore.service.standard.repay.bank.NJBankEarlySettleRepaySuccessServiceImpl;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;
import static java.util.stream.Collectors.toList;


/**
 * 标准流程，还款成功处理
 *
 * @author liuchenglong
 * @date 2021/12/31 下午3:13
 */
@Service
public class FundStandardRepaySuccessServiceImpl implements IRepayLogService {
    private static final String IS_SAVE_SETTLE_FEE = "isSaveSettleFee";

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    private CommonConfigs commonConfigs;
    @Autowired
    private FundStandardRepaySuccessPersonalizedServiceFactory personalizedServiceFactory;

    @Autowired
    private NJBankEarlySettleRepaySuccessServiceImpl njBankEarlySettleRepaySuccessService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        // 1. 更新StagePlan
        String stageOrderNo = repayTransBo.getRepayReq().getOrderNo();
        Date now = new Date();
        Date hbRepayTime = Optional.ofNullable(repayTransBo.getRepayDate()).orElse(now);
        Date fundRepayTime = Optional.ofNullable(result.getRepayTime()).orElse(now);

        List<Integer> payOffPlanNoList = repayTransBo.getRepayReq().getStagePlans().stream()
                .map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        // 部分还款的期数
        List<Integer> partRepayPlanNoList = repayTransBo.getRepayReq().getStagePlans().stream()
                .filter(v -> Objects.equals(v.getStagePlanMode(), RepayPlanMode.PART_REPAY.name()))
                .map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());

        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId()) && BankEnum.FMBANK.name().equals(repayTransBo.getBank())) {
            return;
        }
        // 去除部分还款，得到最终PAY_OFF的期次
        payOffPlanNoList.removeAll(partRepayPlanNoList);
        if (CollectionUtils.isNotEmpty(payOffPlanNoList)) {
            updateStagePlan(repayTransBo, stageOrderNo, payOffPlanNoList,
                    hbRepayTime, fundRepayTime, PAY_OFF);
        }
        // 存在部分还款
        boolean existPartRepay = false;
        if (CollectionUtils.isNotEmpty(partRepayPlanNoList)) {
            // 部分还款，只更新还款时间
            updateStagePlan(repayTransBo, stageOrderNo, partRepayPlanNoList,
                    hbRepayTime, fundRepayTime, null);
            // 存在部分还款，则订单不会PAY_OFF，所以不用更新下面的订单状态
            existPartRepay = true;
        }
        if(TransType.REPAY.name().equals(repayTransBo.getTransType()) &&
                commonConfigs.getFundRepayNotChangeFundStatus().contains(repayTransBo.getBank())){
            return;
        }

        if(TransType.INCOME.name().equals(repayTransBo.getTransType()) &&
                configs.getBankAssetidList().containsKey("incomeNotChangeStatus") && configs.getBankAssetidList().get("incomeNotChangeStatus").contains(repayTransBo.getBank())){
            return;
        }
        // 2. 更新StageOrder
        // 最大期数
        Integer maxStageNo = payOffPlanNoList.stream().max(Integer::compareTo).orElse(0);
        Integer totalStage = repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage();
        // 如果不存在部分还款，且还款计划全部结清，则订单结清
        if (!existPartRepay
                && Objects.equals(maxStageNo, totalStage)) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(fundRepayTime);
            // 所有期hb_status结清，则订单hb_status为结清
            if (allStageIsHbPayOff(stageOrderNo)) {
                updateOrder.setHbStatus(PAY_OFF.name());
            }
            updateOrder.setFundStatus(PAY_OFF.name());
            updateOrder.setFundRepayTime(fundRepayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

    }

    private void updateStagePlan(RepayTransBo repayTransBo, String stageOrderNo,
                                 List<Integer> stagePlanNos, Date hbRepayTime,
                                 Date fundRepayTime, StagePlanStatusEnum stagePlanStatusEnum) {
        if (handleSettleFlag(repayTransBo) || isLastStage(repayTransBo)) {
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId()) && BankEnum.NJBANK.name().equals(repayTransBo.getBank())) {
                // 个性
                njBankEarlySettleRepaySuccessService.updateSettleRepay(repayTransBo, stageOrderNo, hbRepayTime, fundRepayTime, stagePlanStatusEnum);
            } else {
                updateSettleRepay(repayTransBo, stageOrderNo, hbRepayTime, fundRepayTime, stagePlanStatusEnum);
            }
            return;
        }
        updateNormalRepay(repayTransBo, stageOrderNo, stagePlanNos, hbRepayTime, fundRepayTime, stagePlanStatusEnum);
    }

    private boolean handleSettleFlag(RepayTransBo repayTransBo) {
        Map<String, Integer> resultMap = repayTransBo.getResultMap();
        Integer settle = repayTransBo.getResultMap() != null ? resultMap.get(RepayCheckEnum.SETTLE_ADVANCE.name()) : null;
        return (Objects.nonNull(settle) && settle == 1) || RepaymentTypeEnum.EARLY_SETTLE.equals(repayTransBo.getRepaymentType());
    }

    /**
     * 南京银行最后一期按提前结清流程处理
     * @param repayTransBo
     * @return
     */
    private boolean isLastStage(RepayTransBo repayTransBo) {
        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId()) && BankEnum.NJBANK.name().equals(repayTransBo.getBank())) {
            try {
                RepayReq.StagePlanBo stagePlanBo = repayTransBo.getRepayReq().getStagePlans().stream().max(Comparator.comparingInt(RepayReq.StagePlanBo::getStage)).get();
                boolean isLastStage = stagePlanBo.getStage().equals(stagePlanBo.getTotalStage());
                return isLastStage && RepaymentTypeEnum.DUE_REPAY.equals(repayTransBo.getRepaymentType());
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    /**
     * 处理正常还款
     *
     * @param repayTransBo        还款流程 bo
     * @param stageOrderNo        订单号
     * @param stagePlanNos        还款计划期次
     * @param hbRepayTime         还呗还款时间
     * @param fundRepayTime       资方还款时间
     * @param stagePlanStatusEnum 还款计划状态枚举
     */
    private void updateNormalRepay(RepayTransBo repayTransBo, String stageOrderNo,
                                   List<Integer> stagePlanNos, Date hbRepayTime,
                                   Date fundRepayTime, StagePlanStatusEnum stagePlanStatusEnum) {
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andStageNoIn(stagePlanNos)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan stagePlan = stagePlanService.getStagePlanByExample(example).get(0);
        Integer actualAmount = stagePlan.getTotalAmount();
        // 信托类的提前还当期按照资方返回的为准去更新actualAmount
        if (stagePlan.getFund().contains("TRUST") && repayTransBo.isRepayCheckGrayFlag() && repayTransBo.getRepayResult().getRepayAmount() != null) {
            actualAmount = repayTransBo.getRepayResult().getRepayAmount().intValue();
        }

        // 逾期后有的单期走了试算
        if (repayTransBo.getRepayTrialResp() != null && repayTransBo.getRepayTrialResp().getTrialAmount() != null) {
            actualAmount = repayTransBo.getRepayTrialResp().getTrialAmount().intValue();
        }

        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setId(stagePlan.getId());
        if (Objects.equals(stagePlanStatusEnum, PAY_OFF)) {
            // 灵活还款此处金额需要累加
            if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(repayTransBo.getAssetId())) {
                actualAmount += ObjectUtil.defaultIfNull(stagePlan.getActualAmount(), 0);
            }
            updateStagePlan.setActualAmount(actualAmount);
        }
        if (Objects.nonNull(stagePlanStatusEnum)) {
            updateStagePlan.setFundStatus(stagePlanStatusEnum.name());
        }
        // 看是否是代偿
        if (repayTransBo.getIsMargin() != null && repayTransBo.getIsMargin()) {
            updateStagePlan.setIsMargin(true);
        }
        updateStagePlan.setFundRepaidTime(fundRepayTime);
        updateStagePlan.setStageNo(stagePlan.getStageNo());
        BigDecimal subtractAmount = new BigDecimal(actualAmount);
        // 资方扣款，纪录拓展参数
        if (shouldUpdateShuheAmount(repayTransBo)) {
            updateStagePlan.setExtraParam(personalizedServiceFactory
                    .assembleExtraParam(repayTransBo.getBizSerial(), updateStagePlan,
                            getRepayTotal(repayTransBo), subtractAmount,
                            stagePlanStatusEnum, repayTransBo));
        }

        if(TransType.REPAY.name().equals(repayTransBo.getTransType()) &&
                commonConfigs.getFundRepayNotChangeFundStatus().contains(repayTransBo.getBank())){
            updateStagePlan.setFundStatus(null);
            updateStagePlan.setFundRepaidTime(null);
            updateStagePlan.setActualAmount(null);
        }
        if(TransType.INCOME.name().equals(repayTransBo.getTransType()) &&
                configs.getBankAssetidList().containsKey("incomeNotChangeStatus") && configs.getBankAssetidList().get("incomeNotChangeStatus").contains(repayTransBo.getBank())){
            updateStagePlan.setFundStatus(null);
            updateStagePlan.setFundRepaidTime(null);
            updateStagePlan.setActualAmount(null);
        }
        stagePlanService.updateStagePlanSelective(updateStagePlan);
    }

    /**
     * 处理提前结清
     *
     * @param repayTransBo        还款流程 bo
     * @param stageOrderNo        订单号
     * @param hbRepayTime         还呗还款时间
     * @param fundRepayTime       资方还款时间
     * @param stagePlanStatusEnum 还款计划状态枚举
     */
    protected void updateSettleRepay(RepayTransBo repayTransBo, String stageOrderNo,
                                   Date hbRepayTime, Date fundRepayTime,
                                   StagePlanStatusEnum stagePlanStatusEnum) {
        // 试算金额
        BigDecimal trialAmount = getRealRepayAmount(repayTransBo);
        // 防止上下文里的期次有的已经发生了还款，导致实扣金额不正确，重新获取资方状态是lending的订单
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        List<StagePlan> toHandlePlans = plans.stream()
                .filter(plan -> StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus()))
                .sorted(Comparator.comparing(StagePlan::getStageNo, Comparator.reverseOrder()))
                .collect(toList());
        // 反推资方扣款信息
        List<StagePlan> plansToUpdate = Lists.newArrayList();
        for (StagePlan plan : toHandlePlans) {
            BigDecimal principal = new BigDecimal(plan.getPrincipal());
            BigDecimal leftTrialAmount = trialAmount.subtract(principal);
            if (leftTrialAmount.compareTo(BigDecimal.ZERO) < 0) {
                break;
            }
            StagePlan updatePlan = new StagePlan();
            updatePlan.setId(plan.getId());
            updatePlan.setStageNo(plan.getStageNo());
            updatePlan.setActualAmount(plan.getPrincipal());
            if (Objects.equals(stagePlanStatusEnum, PAY_OFF)) {
                updatePlan.setFundStatus(PAY_OFF.name());
            }
            updatePlan.setFundRepaidTime(fundRepayTime);
            plansToUpdate.add(updatePlan);
            trialAmount = leftTrialAmount;
        }

        // 将利息金额放在最小期次中
        StagePlan planMin = plansToUpdate.stream().min(Comparator.comparingInt(StagePlan::getStageNo)).orElse(new StagePlan());
        planMin.setActualAmount(new BigDecimal(planMin.getActualAmount()).add(trialAmount).intValue());
        BigDecimal subtractAmount = getRealRepayAmount(repayTransBo);
        // 资方扣款，纪录拓展参数
       if (shouldUpdateShuheAmount(repayTransBo)) {
            planMin.setExtraParam(personalizedServiceFactory
                    .assembleExtraParam(repayTransBo.getBizSerial(), planMin,
                            getRepayTotal(repayTransBo), subtractAmount,
                            stagePlanStatusEnum, repayTransBo));
        }
        plansToUpdate.forEach(v -> {
            if(TransType.REPAY.name().equals(repayTransBo.getTransType()) &&
                    commonConfigs.getFundRepayNotChangeFundStatus().contains(repayTransBo.getBank())){
                v.setFundStatus(null);
                v.setFundRepaidTime(null);
                v.setActualAmount(null);
            }
            if(TransType.INCOME.name().equals(repayTransBo.getTransType()) &&
                    configs.getBankAssetidList().containsKey("incomeNotChangeStatus") && configs.getBankAssetidList().get("incomeNotChangeStatus").contains(repayTransBo.getBank())){
                v.setFundStatus(null);
                v.setFundRepaidTime(null);
                v.setActualAmount(null);
            }
            stagePlanService.updateStagePlanSelective(v);
        });
    }

    /**
     * 获取真实的结清总金额
     * 当不走试算的时候，直接拿还款申请提交的或者还款查询返回的还款总金额
     * @param repayTransBo
     * @return
     */
    private BigDecimal getRealRepayAmount(RepayTransBo repayTransBo) {
        if (repayTransBo.getRepayTrialResp() != null) {
            return repayTransBo.getRepayTrialResp().getTrialAmount();
        }
        return new BigDecimal(repayTransBo.getRepayResult().getRepayAmount());
    }

    private boolean allStageIsHbPayOff(String stageOrderNo) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return false;
        }
        long payOffCount = stagePlans.stream().filter(v -> Objects.equals(v.getHbStatus(), PAY_OFF.name())).count();
        // 所有期数hb_status都已结清
        return payOffCount == stagePlans.get(0).getTotalStage();
    }

    private Integer getRepayTotal(RepayTransBo repayTransBo) {
        Map<String, Object> bankProperties = configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal());
        if (bankProperties != null && bankProperties.containsKey(IS_SAVE_SETTLE_FEE)) {
            if (repayTransBo.getRepayResult() != null && repayTransBo.getRepayResult().getRepayAmount() != null) {
                return repayTransBo.getRepayResult().getRepayAmount().intValue();
            }
        }
        return repayTransBo.getRepayReq().getRepayTotal();
    }

    // 方法用于判断是否需要更新 shuheAmount
    private boolean shouldUpdateShuheAmount(RepayTransBo repayTransBo) {
        return !(BankEnum.JSBANK.name().equals(repayTransBo.getBank()) &&
                repayTransBo.getBizSerial().contains("-income"));
    }


    @Override
    public String getBank() {
        return "DEFAULT";
    }
}
