package cn.caijiajia.fundcore.service.fundcore.sync.plan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;


@Slf4j
@Service
@SupportBank(BankEnum.NJBANK)
public class NJBankSyncPlanToLocalService implements ISyncPlanToLocalService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    private static List<String> COMPONENT_LIST = Lists.newArrayList(ComponentsEnum.PRINCIPAL.name(),
            ComponentsEnum.FEE.name(),
            ComponentsEnum.INTEREST.name(),
            ComponentsEnum.AMOUNT.name());

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sysStagePlan(List<RepayPlanStoreResult.RepayPlan> plans, RepayTransBo repayTransBo) {
        String orderNo = repayTransBo.getOrderNo();
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

        for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setTotalAmount(repayPlan.getTotalAmount());
            updateStagePlan.setPrincipal(repayPlan.getPrincipal());
            updateStagePlan.setInterest(repayPlan.getInterest());
            updateStagePlan.setDamageFee(repayPlan.getDamageFee());
            updateStagePlan.setOverFee(repayPlan.getOverFee());
            //更新扩展字段
            if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                if (CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                    // 累计已还
                    log.info("update stage plan to local origin plan is {}", repayPlan);
                    List<BankStagePlanBo.BalanceItem> totalRealComponent = repayPlan.getRealComponents();
                    totalRealComponent.stream().forEach(balanceItem -> {
                        // 应还 = 资方还款计划成份 + 累计已还
                        COMPONENT_LIST.stream().forEach(component -> {
                            if (component.equals(balanceItem.getType())) {
                                if (ComponentsEnum.PRINCIPAL.name().equals(component)) {
                                    updateStagePlan.setPrincipal(ObjectUtil.defaultIfNull(repayPlan.getPrincipal(), 0) + ObjectUtil.defaultIfNull(balanceItem.getAmount(), 0));
                                }
                                if (ComponentsEnum.FEE.name().equals(component)) {
                                    updateStagePlan.setInterest(ObjectUtil.defaultIfNull(repayPlan.getInterest(), 0) + ObjectUtil.defaultIfNull(balanceItem.getAmount(), 0));
                                }
                                if (ComponentsEnum.INTEREST.name().equals(component)) {
                                    updateStagePlan.setDamageFee(ObjectUtil.defaultIfNull(repayPlan.getDamageFee(), 0) + ObjectUtil.defaultIfNull(balanceItem.getAmount(), 0));
                                }
                                if (ComponentsEnum.AMOUNT.name().equals(component)) {
                                    updateStagePlan.setTotalAmount(ObjectUtil.defaultIfNull(repayPlan.getTotalAmount(), 0) + ObjectUtil.defaultIfNull(balanceItem.getAmount(), 0));
                                }
                            }
                        });
                    });
                }

                List<BankStagePlanBo.BalanceItem> dueRepayComponent = new ArrayList<>();
                COMPONENT_LIST.stream().forEach(component -> {
                    if (ComponentsEnum.PRINCIPAL.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(ObjectUtil.defaultIfNull(updateStagePlan.getPrincipal(), 0))
                                .build());
                    }
                    if (ComponentsEnum.FEE.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(ObjectUtil.defaultIfNull(updateStagePlan.getInterest(), 0))
                                .build());
                    }
                    if (ComponentsEnum.INTEREST.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(ObjectUtil.defaultIfNull(updateStagePlan.getDamageFee(), 0))
                                .build());
                    }
                    if (ComponentsEnum.AMOUNT.name().equals(component)) {
                        dueRepayComponent.add(BankStagePlanBo.BalanceItem.builder()
                                .type(component).amount(ObjectUtil.defaultIfNull(updateStagePlan.getTotalAmount(), 0))
                                .build());
                    }
                });

                // 由于灵活还款会在查询还款计划后，更新应结 和 实结金额，避免重复调用后，金额被累计，所以
                updateStagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                        .components(dueRepayComponent)
                        .realComponents(repayPlan.getRealComponents())
                        .extParam(new JSONObject().fluentPut("bizFlowBizSerial",repayTransBo.getBizSerial()))
                        .build()));
            }

            // 只有当期发生过实还，才更新该字段
            List<PreRepayResp.AmountDetail> currentRealRepayComponents = Optional.ofNullable(repayTransBo.getRepayResult().getAmountDetails()).orElseGet(ArrayList::new);
            Integer actualAmount = currentRealRepayComponents.stream()
                    .filter(realPlanComponent -> realPlanComponent.getStage().equals(repayPlan.getStageNo()))
                    .filter(detail -> detail.getAmount() > 0)
                    .filter(detail -> ComponentsEnum.AMOUNT.name().equals(detail.getRepayBalanceType()))
                    .findFirst().map(PreRepayResp.AmountDetail::getAmount).orElse(0);

            if (actualAmount > 0) {
                updateStagePlan.setFundRepaidTime(new Date());
                // 更新实还，查询分期计划原 实还
                StagePlan stagePlanFromDB = stagePlanService.getStagePlansWithBlobs(repayTransBo.getOrderNo(), Lists.newArrayList(repayPlan.getStageNo())).get(0);
                // 如果已经更新过，则不需要更新
                if (!isAlreadyUpdate(stagePlanFromDB, repayTransBo.getBizSerial())) {
                    updateStagePlan.setActualAmount(ObjectUtil.defaultIfNull(stagePlanFromDB.getActualAmount(), 0) + actualAmount);
                }
            }

            if (repayPlan.getCurrentStatus() != null && BankPlanStatusEnum.PAY_OFF.equals(repayPlan.getCurrentStatus())) {
                updateStagePlan.setFundStatus(BankPlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setHbStatus(BankPlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setHbRepaidTime(new Date());

                // 如果分期都是结清，修改订单状态
                if (repayPlan.getStageNo().equals(stageOrder.getTotalStage())) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setId(stageOrder.getId());
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                }
            }
            StagePlanExample example = new StagePlanExample();
            example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoEqualTo(repayPlan.getStageNo())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        }
    }

    private boolean isAlreadyUpdate(StagePlan stagePlanFromDB, String bizSerial) {
        if (stagePlanFromDB == null) {
            return false;
        }

        if (!Strings.isNullOrEmpty(stagePlanFromDB.getExtraParam())) {
            RepayPlanStoreResult.RepayPlan planExtraParam = JSON.parseObject(stagePlanFromDB.getExtraParam(), RepayPlanStoreResult.RepayPlan.class);
            if (planExtraParam.getExtParam() != null && planExtraParam.getExtParam().containsKey("bizFlowBizSerial")) {
                return bizSerial.equals(planExtraParam.getExtParam().getString("bizFlowBizSerial"));
            }
        }
        return false;
    }
}
