package cn.caijiajia.fundcore.service.fundcore.sync.plan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.FundStandardRepaySuccessPersonalizedServiceFactory;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(BankEnum.FMBANK)
public class FmbankSyncPlanToLocalService implements ISyncPlanToLocalService {
    private static final String IS_SAVE_SETTLE_FEE = "isSaveSettleFee";
    private static List<String> COMPONENT_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL.name(),
            ComponentsEnum.FEE.name(),
            ComponentsEnum.INTEREST.name(),
            ComponentsEnum.AMOUNT.name());
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FundStandardRepaySuccessPersonalizedServiceFactory personalizedServiceFactory;
    @Autowired
    private Configs configs;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sysStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Integer totalRepayAmt = repayTransBo.getRepayResult().getRepayAmount().intValue();
        RepayReq repayReq = repayTransBo.getRepayReq();
        Boolean settle = Optional.of(repayReq.getExt()).map(map -> map.getBoolean("settle")).orElse(false);
        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setTotalAmount(repayPlan.getTotalAmount());
            updateStagePlan.setPrincipal(repayPlan.getPrincipal());
            updateStagePlan.setInterest(repayPlan.getInterest());
            updateStagePlan.setDamageFee(repayPlan.getDamageFee());
            updateStagePlan.setOverFee(repayPlan.getOverFee());
            updateStagePlan.setExtraParam(getExtraParm(repayPlan, plans, repayTransBo, settle));
            if (totalRepayAmt > 0 && planNos.contains(repayPlan.getStageNo())) {
                if (settle) {
                    if (repayPlan.getStageNo().equals(Collections.min(planNos))) {
                        updateStagePlan.setActualAmount(repayPlan.getPrincipal() + getInterest(plans, planNos, totalRepayAmt));
                        if (AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(stageOrder.getAssetId())) {
                            updateStagePlan.setActualAmount(repayPlan.getTotalAmount());
                        }
                    } else {
                        updateStagePlan.setActualAmount(repayPlan.getPrincipal());
                    }
                } else {
                    if (repayPlan.getStageNo().equals(planNos.get(0))) {
                        updateStagePlan.setActualAmount(getActualAmt(repayTransBo, repayPlan.getStageNo()));
                    }
                }
            }

            if (repayPlan.getCurrentStatus() != null && BankPlanStatusEnum.PAY_OFF.equals(repayPlan.getCurrentStatus())) {
                Date fundRepayTime = Optional.ofNullable(repayTransBo.getRepayResult().getRepayTime()).orElse(new Date());
                updateStagePlan.setFundStatus(BankPlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundRepaidTime(fundRepayTime);
                if (repayPlan.getStageNo().equals(stageOrder.getTotalStage())) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setId(stageOrder.getId());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                }
            }
            log.info("富民银行同步还款明细updateStagePlan：{}", JSONObject.toJSONString(updateStagePlan));
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(repayPlan.getStageNo())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        }

    }

    private Integer getInterest(List<RepayPlanStoreResult.RepayPlan> plans, List<Integer> planNos, Integer totalRepayAmt) {
        List<RepayPlanStoreResult.RepayPlan> repayPlanList = plans.stream().filter(repayPlan -> planNos.contains(repayPlan.getStageNo())).collect(Collectors.toList());
        Integer totalPrincipal = repayPlanList.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getPrincipal).sum();
        if (totalRepayAmt > totalPrincipal) {
            return totalRepayAmt - totalPrincipal;
        }
        return 0;
    }

    private String getExtraParm(RepayPlanStoreResult.RepayPlan repayPlan, List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo, Boolean settle) {
        List<Integer> planNos = Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        Integer minPlanNo = Collections.min(planNos);
        JSONObject extraParmJson = new JSONObject();
        //应还款明细
        List<BankStagePlanBo.BalanceItem> dueRepayComponent = new ArrayList<>();
        if (settle) {
            if (repayPlan.getStageNo().equals(minPlanNo)) {
                List<RepayPlanStoreResult.RepayPlan> settleRepayPlan = plans.stream().filter(fmRepayPlan -> fmRepayPlan.getStageNo() >= minPlanNo).collect(Collectors.toList());
                Integer settleTotalAmt = settleRepayPlan.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getTotalAmount).sum();
                Integer settlePrincipal = settleRepayPlan.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getPrincipal).sum();
                Integer settleDamageFee = settleRepayPlan.stream().mapToInt(RepayPlanStoreResult.RepayPlan::getDamageFee).sum();
                COMPONENT_LIST.stream().forEach(component -> {
                    if (ComponentsEnum.PRINCIPAL.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(settlePrincipal)
                                .build());
                    }
                    if (ComponentsEnum.FEE.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(settleTotalAmt - settlePrincipal)
                                .build());
                    }
                    if (ComponentsEnum.INTEREST.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(settleDamageFee)
                                .build());
                    }
                    if (ComponentsEnum.AMOUNT.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(settleTotalAmt)
                                .build());
                    }
                });
            } else {
                COMPONENT_LIST.stream().forEach(component -> {
                    if (ComponentsEnum.PRINCIPAL.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(0)
                                .build());
                    }
                    if (ComponentsEnum.FEE.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(0)
                                .build());
                    }
                    if (ComponentsEnum.INTEREST.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(0)
                                .build());
                    }
                    if (ComponentsEnum.AMOUNT.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(0)
                                .build());
                    }
                });
            }
        } else {
            COMPONENT_LIST.stream().forEach(component -> {
                if (ComponentsEnum.PRINCIPAL.name().equals(component)) {
                    dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                            .type(component).amount(ObjectUtil.defaultIfNull(repayPlan.getPrincipal(), 0))
                            .build());
                }
                if (ComponentsEnum.FEE.name().equals(component)) {
                    dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                            .type(component).amount(ObjectUtil.defaultIfNull(repayPlan.getInterest(), 0))
                            .build());
                }
                if (ComponentsEnum.INTEREST.name().equals(component)) {
                    dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                            .type(component).amount(ObjectUtil.defaultIfNull(repayPlan.getDamageFee(), 0))
                            .build());
                }
                if (ComponentsEnum.AMOUNT.name().equals(component)) {
                    dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                            .type(component).amount(ObjectUtil.defaultIfNull(repayPlan.getTotalAmount(), 0))
                            .build());
                }
            });
        }
        RepayPlanStoreResult.RepayPlan dueRepayPlan = RepayPlanStoreResult.RepayPlan.builder()
                .components(dueRepayComponent)
                .build();
        Integer actualAmount = repayPlan.getTotalAmount();
        if (repayTransBo.getRepayTrialResp() != null && repayTransBo.getRepayTrialResp().getTrialAmount() != null) {
            actualAmount = repayTransBo.getRepayTrialResp().getTrialAmount().intValue();
        }
        BigDecimal subtractAmount = new BigDecimal(actualAmount);
        if ((settle && repayPlan.getStageNo().equals(Collections.min(planNos)))
                || (planNos.size() == 1 && repayPlan.getStageNo().equals(planNos.get(0)))) {
            String extraParms = personalizedServiceFactory
                    .assembleExtraParam(repayTransBo.getBizSerial(), null,
                            getRepayTotal(repayTransBo), subtractAmount,
                            StagePlanStatusEnum.PAY_OFF, repayTransBo);
            extraParmJson.putAll(JSONObject.parseObject(extraParms));
        }
        extraParmJson.put("repayPlan", dueRepayPlan);
        return extraParmJson.toJSONString();
    }

    private Integer getActualAmt(RepayTransBo repayTransBo, Integer stageNo) {
        StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(), stageNo);
        RepayResult repayResult = repayTransBo.getRepayResult();
        if (stagePlan != null && stagePlan.getActualAmount() != null) {
            return stagePlan.getActualAmount() + repayResult.getRepayAmount().intValue();
        }
        return repayResult.getRepayAmount().intValue();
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
}
