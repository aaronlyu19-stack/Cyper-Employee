package cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust;

import cn.caijiajia.accountsettlement.common.constant.DeductChannelEnum;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.bo.standincomenotify.StandIncomeNotifyContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.jointloan.ClearingSubLoanRepaySuccessService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/12/13
 * @desc 二清还款业务处理
 **/
@Slf4j
@Service
public class ClearingRepayService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private ClearingSubLoanRepaySuccessService clearingSubLoanRepaySuccessService;
    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 处理 还款成功 消息
     *
     * @param repaySuccessInfo
     */
    public void handleRepaySuccessInfo(RepaySuccessInfo repaySuccessInfo) {
        try {
            if (!clearingCheckHelper.supportBank(repaySuccessInfo.getBank().name())) {
                return;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repaySuccessInfo.getOrderNo());
            String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
                if (CollectionUtils.isEmpty(repayPlanItemBos)) {
                    log.info("二清数据未同步");
                    return;
                }
                List<RepayPlanItemBo> updateRepayPlanItemBos = repayPlanItemBos.stream().filter(bo -> repaySuccessInfo.getStageList().contains(bo.getStageNo()))
                        .map(bo -> {
                            RepayPlanItemBo itemBo = new RepayPlanItemBo();
                            BeanUtils.copyProperties(bo, itemBo);
                            itemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                            itemBo.setHbRepaidTime(repaySuccessInfo.getRepayTime());
                            itemBo.setExtraComponent(buildExtraComponent(itemBo, null, null));
                            return itemBo;
                        })
                        .collect(Collectors.toList());

                if (!CollectionUtils.isEmpty(repaySuccessInfo.getStageList())) {
                    Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                    clearingRepayRepository.updateRepayPlanByDueAdjustAndNotSettle(updateRepayPlanItemBos, currRepayPlanItemBoMap);

                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.warn("二清处理还款成功消息异常,{}", JSON.toJSONString(repaySuccessInfo), e);
        }
    }

    public void changeFundStatusByIncome(List<StagePlan> needUpdatePlan, IncomeNotify incomeNotify) {
        try {

            if (CollectionUtils.isEmpty(needUpdatePlan)) {
                return;
            }
            StagePlan stagePlan = needUpdatePlan.get(0);
            Set<Integer> stageNoSet = needUpdatePlan.stream().map(StagePlan::getStageNo).collect(Collectors.toSet());
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());

            if (!clearingCheckHelper.supportBank(stageOrder.getFund())) {
                return;
            }
            String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
                if (CollectionUtils.isEmpty(repayPlanItemBos)) {
                    log.info("二清数据未同步");
                    return;
                }
                List<RepayPlanItemBo> updateRepayPlanItemBos = repayPlanItemBos.stream().filter(bo -> stageNoSet.contains(bo.getStageNo()))
                        .map(bo -> {
                            RepayPlanItemBo itemBo = new RepayPlanItemBo();
                            BeanUtils.copyProperties(bo, itemBo);
                            itemBo.setFundStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                            itemBo.setFundRepaidTime(incomeNotify.getRepaymentDate());
                            return itemBo;
                        })
                        .collect(Collectors.toList());

                if (!CollectionUtils.isEmpty(updateRepayPlanItemBos)) {
                    Map<Integer, RepayPlanItemBo> currRepayPlanItemBoMap = repayPlanItemBos.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                    clearingRepayRepository.updateRepayPlanByDueAdjustAndNotSettle(updateRepayPlanItemBos, currRepayPlanItemBoMap);

                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.warn("二清处理还款成功消息异常,{}", JSON.toJSONString(needUpdatePlan), e);
        }
    }

    private static String buildExtraComponent(RepayPlanItemBo itemBo, String deductChannel, IncomeNotify incomeNotify) {
        if (ClearingRepayPlanStatusEnum.NOT_REPAY.getCode() == itemBo.getHbStatus()) {
            return itemBo.getExtraComponent();
        }
        ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
        if (StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel()) && !StringUtils.isEmpty(deductChannel)) {
            clearingExtraComponentBo.setDeductChannel(itemBo.getFund().equals(deductChannel) ? deductChannel : DeductChannelEnum.PAYMENT.name());
        }
        if (incomeNotify != null) {
            Optional<IncomeNotify.NotifyPlan> notify = incomeNotify.getNotifyPlans().stream()
                    .min(Comparator.comparingInt(IncomeNotify.NotifyPlan::getStageNo));
            if (notify.isPresent() && (notify.get().getStageNo() == itemBo.getStageNo().intValue()) && incomeNotify.getBankAmount() != null) {
                clearingExtraComponentBo.setRepaidBankAmount(incomeNotify.getBankAmount());
                log.info(incomeNotify.getBizSerial() + "数禾扣款三方分账已分金额扩展字段前置塞值为" + incomeNotify.getBankAmount());
            }
            if (notify.isPresent() && (notify.get().getStageNo() == itemBo.getStageNo().intValue()) && incomeNotify.getShuheAmount() != null) {
                clearingExtraComponentBo.setRepaidShuHeAmount(incomeNotify.getShuheAmount());
                log.info(incomeNotify.getBizSerial() + "数禾扣款三方分账已分数禾金额扩展字段前置塞值为" + incomeNotify.getShuheAmount());
            }
        }
        return JSON.toJSONString(clearingExtraComponentBo);
    }

    public void repayStatusAdjust(IncomeNotify incomeNotify) {
        try {
            if (!clearingCheckHelper.supportBank(incomeNotify.getBank())) {
                return;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
            String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());

            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> origRepayPlanItemBoList = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
                if (CollectionUtils.isEmpty(origRepayPlanItemBoList)) {
                    log.info("二清数据未同步");
                    return;
                }
                Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = origRepayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                if (!CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                    List<RepayPlanItemBo> updateRepayPlanItemBos = incomeNotify.getNotifyPlans().stream().map(notifyPlan -> {
                        RepayPlanItemBo itemBo = new RepayPlanItemBo();
                        BeanUtils.copyProperties(repayPlanItemBoMap.get(notifyPlan.getStageNo()), itemBo);
                        itemBo.setHbRepaidTime(incomeNotify.getRepaymentDate());
                        if (notifyPlan.getLeftAmount() == 0 && notifyPlan.getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                            itemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                        } else {
                            itemBo.setHbStatus(ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
                        }
                        itemBo.setRepayMode(Optional.ofNullable(itemBo.getRepayMode()).orElse(getRepayMode(incomeNotify.getExt(), incomeNotify.getDeductChannel(), itemBo.getFund())));
                        itemBo.setExtraComponent(buildExtraComponent(itemBo, incomeNotify.getDeductChannel(), incomeNotify));

                        return itemBo;
                    }).collect(Collectors.toList());

                    clearingRepayRepository.updateRepayPlanByDueAdjustAndNotSettle(updateRepayPlanItemBos, repayPlanItemBoMap);
                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.warn("二清入账通知异常,{}", JSON.toJSONString(incomeNotify), e);
        }

    }

    private String getRepayMode(String ext, String deductChannel, String fund) {
        if (StringUtils.isEmpty(ext)) {
            return RepayTypeEnum.OFFLINE.name();
        }
        JSONObject jsonObject = JSONObject.parseObject(ext);
        boolean onLine = jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online");
        boolean multiShare = jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare");
        boolean fundDeduct = StringUtils.isEmpty(deductChannel) ? Boolean.FALSE : fund.equals(deductChannel);
        return (onLine && (multiShare || fundDeduct)) ? RepayTypeEnum.ONLINE.name() : RepayTypeEnum.OFFLINE.name();
    }

    public void markPreActualLabel(StagePlan stagePlan, ClearingRepayLabelEnum repayLabel) {
        markPreActualLabel(stagePlan.getFund(), stagePlan.getStageOrderNo(), Arrays.asList(stagePlan.getStageNo()), repayLabel);
    }

    /**
     * 打标
     *
     * @param bank
     * @param stageOrderNo
     * @param stageNoList
     * @param repayLabel
     */
    public void markPreActualLabel(String bank, String stageOrderNo, List<Integer> stageNoList, ClearingRepayLabelEnum repayLabel) {
        try {
            String lockKey = ClearingCommonHelper.lockKey(bank, stageOrderNo);
            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> origRepayPlanItemBoList = checkRepayPlanItem(bank, stageOrderNo);
                if (CollectionUtils.isEmpty(origRepayPlanItemBoList)) {
                    return;
                }
                Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = origRepayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                List<RepayPlanItemBo> updateRepayPlanItemBos = origRepayPlanItemBoList.stream().
                        filter(bo -> stageNoList.contains(bo.getStageNo()))
                        .map(bo -> {
                            RepayPlanItemBo itemBo = new RepayPlanItemBo();
                            BeanUtils.copyProperties(bo, itemBo);
                            ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper.getClearingExtraComponentBo(bo.getExtraComponent());
                            clearingExtraComponentBo.setPreActualLabel(repayLabel.getCode());
                            itemBo.setExtraComponent(JSONObject.toJSONString(clearingExtraComponentBo));
                            return itemBo;
                        }).collect(Collectors.toList());

                clearingRepayRepository.updateRepayPlanByDueAdjust(updateRepayPlanItemBos, repayPlanItemBoMap);
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.warn("二清打标异常，{}", stageOrderNo, e);
        }

    }

    public List<RepayPlanItemBo> checkRepayPlanItem(String bank, String stageOrderNo) {
        if (!clearingCheckHelper.supportBank(bank)) {
            return null;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        List<RepayPlanItemBo> origRepayPlanItemBoList = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
        if (CollectionUtils.isEmpty(origRepayPlanItemBoList)) {
            log.info("二清数据未同步");
            return null;
        }
        return origRepayPlanItemBoList;
    }

    /**
     * 应XX打标
     *
     * @param bank
     * @param stageOrderNo
     * @param stage
     * @param repayLabel
     */
    public void markDueLabel(String bank, String stageOrderNo, Integer stage, ClearingRepayLabelEnum repayLabel) {
        try {

            String lockKey = ClearingCommonHelper.lockKey(bank, stageOrderNo);
            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> origRepayPlanItemBoList = checkRepayPlanItem(bank, stageOrderNo);
                if (CollectionUtils.isEmpty(origRepayPlanItemBoList)) {
                    return;
                }
                Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = origRepayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                List<RepayPlanItemBo> updateRepayPlanItemBos = new ArrayList<>();
                RepayPlanItemBo itemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(repayPlanItemBoMap.get(stage), itemBo);
                if (repayLabel.getCode().equals(itemBo.getDueLabel()) || itemBo.getRepaidTotalAmount() == null) {
                    return;
                }
                itemBo.setDueLabel(repayLabel.getCode());
                updateRepayPlanItemBos.add(itemBo);

                clearingRepayRepository.updateRepayPlanBySparklingRepay(updateRepayPlanItemBos, repayPlanItemBoMap);
            } finally {
                distributedLock.unlock(lockKey);

            }
        } catch (Exception e) {
            log.warn("二清打标异常，{}", stageOrderNo, e);
        }

    }

    public void standRepayStatusAdjust(StandIncomeNotifyContext context) {
        try {
            if (!clearingCheckHelper.supportBank(context.getBank())) {
                return;
            }
            IncomeNotify incomeNotify = context.getIncomeNotify();
            StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(incomeNotify.getStageOrderNo());
            OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
            String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());

            try {
                distributedLock.lock(lockKey);
                List<RepayPlanItemBo> origRepayPlanItemBoList = repayPlanService.listRepayPlan(Long.valueOf(stageOrder.getId()));
                if (CollectionUtils.isEmpty(origRepayPlanItemBoList)) {
                    log.info("二清数据未同步");
                    return;
                }
                Map<Integer, RepayPlanItemBo> repayPlanItemBoMap = origRepayPlanItemBoList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
                Map<Integer, StandIncomeNotifyContext.StageIncomePlanBo> stageIncomePlanBoMap = context.getStageIncomeBos().stream().collect(Collectors.toMap(StandIncomeNotifyContext.StageIncomePlanBo::getStageNo, Function.identity()));
                if (!CollectionUtils.isEmpty(context.getStageIncomeBos())) {
                    List<RepayPlanItemBo> updateRepayPlanItemBos = context.getStageIncomeBos().stream().map(incomePlanBo -> {
                        IncomeNotify.NotifyPlan notifyPlan = incomePlanBo.getNotifyPlan();
                        RepayPlanItemBo itemBo = new RepayPlanItemBo();
                        BeanUtils.copyProperties(repayPlanItemBoMap.get(incomePlanBo.getStageNo()), itemBo);
                        itemBo.setHbRepaidTime(incomeNotify.getRepaymentDate());
                        if (Optional.ofNullable(notifyPlan.getRealRepayAmount()).orElse(0) > 0) {
                            itemBo.setHbStatus(ClearingRepayPlanStatusEnum.PART_REPAY.getCode());
                        }
                        if (notifyPlan.getLeftAmount() == 0 && notifyPlan.getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                            itemBo.setHbStatus(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode());
                        }
                        itemBo.setRepayMode(Optional.ofNullable(itemBo.getRepayMode()).orElse(getRepayMode(incomeNotify.getExt(), incomeNotify.getDeductChannel(), itemBo.getFund())));

                        itemBo.setExtraComponent(buildExtraComponent(itemBo, incomeNotify.getDeductChannel(), incomeNotify));

                        if (stageIncomePlanBoMap.containsKey(notifyPlan.getStageNo())) {
                            StandIncomeNotifyContext.StageIncomePlanBo stageIncomePlanBo = stageIncomePlanBoMap.get(notifyPlan.getStageNo());
                            Optional.ofNullable(stageIncomePlanBo.getDuePushDate()).ifPresent(itemBo::setDuePushDate);
                        }
                        return itemBo;
                    }).collect(Collectors.toList());

                    clearingRepayRepository.updateRepayPlanByDueAdjustAndNotSettle(updateRepayPlanItemBos, repayPlanItemBoMap);

                    // 联合贷需更新还呗子借据状态
                    if (jointLoanService.isJointLoan(orderExtendBo)) {
                        clearingSubLoanRepaySuccessService.updateSubRepayPlanByDueAdjustAndNotSettle(context, stageOrder);
                    }

                }
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.warn("二清入账通知异常,{}", JSON.toJSONString(context.getIncomeNotify()), e);
        }

    }
}
