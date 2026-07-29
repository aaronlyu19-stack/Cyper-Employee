package cn.caijiajia.fundcore.service.fundcore.clearing.queryplan;

import cn.caijiajia.fundcore.bo.clearing.ClearingQueryAssetPlanContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ComponentsEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/9/17 
 * @desc 压缩期数 获取二清还款计划
 **/
@Slf4j
@Component
public class CompressStageClearingFetchRepayPlanHandler extends AbstractClearingFetchRepayPlanHandler{

    @Autowired
    private IObtainDataService obtainDataService;

    @Override
    public RepayPlanStoreResult queryAssetRepayPlan(ClearingQueryAssetPlanContext context) {
        StageOrder stageOrder = context.getStageOrder();
        RepayPlanStoreResult repayPlanStoreResult =  super.queryAssetRepayPlan(context);
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        if (repayPlanStoreResult != null
                && StatusEnum.SUCCESS == repayPlanStoreResult.getStatus()
                && CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())) {
            List<Integer> planNos = Lists.transform(stagePlans, StagePlan::getStageNo);
            Map<Integer, StagePlan> stagePlanMap = stagePlans.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
            Map<Integer, RepayPlanStoreResult.RepayPlan> repayPlanMap = repayPlanStoreResult.getPlans().stream()
                    .collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));
            Integer maxStage = repayPlanMap.keySet().stream().max(Integer::compareTo).orElse(stagePlans.size());
            RepayPlanStoreResult.RepayPlan lastRepayPlan = repayPlanMap.get(maxStage);
            List<RepayPlanStoreResult.RepayPlan> repayPlanList = planNos.stream().map(planNo -> {
                        if (repayPlanMap.containsKey(planNo)) {
                            RepayPlanStoreResult.RepayPlan repayPlan = repayPlanMap.get(planNo);
                            repayPlan.setPrincipal(stagePlanMap.get(planNo).getPrincipal());
                            buildRealComponent(stagePlanMap.get(planNo),repayPlan, lastRepayPlan);
                            return repayPlan;
                        } else {
                            //缩期处理
                            RepayPlanStoreResult.RepayPlan repayPlan = compressStagePlan(stagePlanMap.get(planNo), lastRepayPlan);
                            buildRealComponent(stagePlanMap.get(planNo),repayPlan, lastRepayPlan);
                            return repayPlan;
                        }
                    }
            ).collect(Collectors.toList());
            repayPlanStoreResult.setPlans(repayPlanList);
        }
        log.info("缩期处理的还款计划：{}", JSON.toJSONString(repayPlanStoreResult));
        return repayPlanStoreResult;
    }

    private void buildRealComponent(StagePlan stagePlan, RepayPlanStoreResult.RepayPlan repayPlan, RepayPlanStoreResult.RepayPlan lastRepayPlan) {
        if (CollectionUtils.isNotEmpty(lastRepayPlan.getRealComponents())) {
            log.info("获取到实还成分");
            List<BankStagePlanBo.BalanceItem> realComponents;
            if (lastRepayPlan.getStageNo() == stagePlan.getTotalStage().intValue()) {
                if (CollectionUtils.isEmpty(repayPlan.getRealComponents())) {
                    return;
                }
                realComponents = repayPlan.getRealComponents();
                BankStagePlanBo.BalanceItem balanceItem = realComponents.stream()
                        .filter(item -> item != null && item.getAmount() > 0).findFirst()
                        .orElse(null);
                if (balanceItem != null) {
                    return;
                }
                repayPlan.setRealComponents(null);
                return;
            }
            if(CollectionUtils.isEmpty(repayPlan.getRealComponents())) {
                realComponents = new ArrayList<>();
                BankStagePlanBo.BalanceItem balanceItem = new BankStagePlanBo.BalanceItem();
                balanceItem.setType(ComponentsEnum.PRINCIPAL.name());
                balanceItem.setAmount(stagePlan.getPrincipal());
                realComponents.add(balanceItem);
            } else {
                realComponents = repayPlan.getRealComponents();
                realComponents.stream().filter(item -> item != null && ComponentsEnum.PRINCIPAL.name().equals(item.getType())).findFirst().ifPresent( item -> {
                    item.setAmount(stagePlan.getPrincipal());
                });
            }

            repayPlan.setRealComponents(realComponents);
        }
    }

    private RepayPlanStoreResult.RepayPlan compressStagePlan(StagePlan stagePlan, RepayPlanStoreResult.RepayPlan lastRepayPlan) {
        RepayPlanStoreResult.RepayPlan repayPlan = new RepayPlanStoreResult.RepayPlan();
        repayPlan.setStageNo(stagePlan.getStageNo());
        repayPlan.setTotalStage(stagePlan.getTotalStage());
        repayPlan.setRepayDate(stagePlan.getRepayDate());
        repayPlan.setPrincipal(stagePlan.getPrincipal());
        repayPlan.setTotalAmount(stagePlan.getTotalAmount());
        repayPlan.setLoanNo(lastRepayPlan.getLoanNo());
        repayPlan.setRepaySuccessDate(lastRepayPlan.getRepaySuccessDate());
        return repayPlan;
    }

    @Override
    protected void buildParam(ClearingRepayPlanBo repayPlanBo, ClearingQueryAssetPlanContext context) {
        StageOrder stageOrder = context.getStageOrder();
        String bank = repayPlanBo.getBank();
        Map dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
        dataJson = Optional.ofNullable(dataJson).orElse(new HashMap());
        dataJson.put(GwParamKeyConstant.ID_CARD_NO, repayPlanBo.getIdNo());
        dataJson.put(GwParamKeyConstant.CHANNEL, configs.getChannel().get(bank));
        dataJson.put(GwParamKeyConstant.CREDIT_NO, repayPlanBo.getCreditNo());
        dataJson.put(GwParamKeyConstant.CREDIT_INFO, repayPlanBo.getCreditInfo());
        dataJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
        repayPlanBo.setDataJson(dataJson);

    }

    @Override
    public List<String> supportBanks() {
        return clearingConfigs.getCompressStageFetchRepayPlanBank();
    }
}
