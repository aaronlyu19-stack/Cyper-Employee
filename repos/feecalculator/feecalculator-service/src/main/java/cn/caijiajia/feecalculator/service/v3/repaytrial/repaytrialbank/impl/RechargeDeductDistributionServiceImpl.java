package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bo.*;
import cn.caijiajia.feecalculator.service.v3.repaytrial.BuildIncomeTrialFeign;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.DeductDistributionService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialTypeEnum;
import cn.caijiajia.productconfig.common.bo.OrderedItem;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tfc.IncomePlanTrialFeign;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2021-04-14.
 */
@Service
public class RechargeDeductDistributionServiceImpl implements DeductDistributionService {

    public static final String DEDUCT_DISTRIBUTION = "deductDistribution";

    @Override
    public String getRepayTrialType() {
        return RepayTrialTypeEnum.RETURN_BANK.name().concat("_").concat(DEDUCT_DISTRIBUTION);
    }

    @Override
    public IncomeOrderTrialFeign getIncomeAdjustAmountInfoMap(OrderBo orderBo, TrialDeductBo trialDeductBo, List<ComponentsEnum> repayComponents, List<ComponentsEnum> notRepayComponents) {
        int repayAmount = trialDeductBo.getTrialAmount();
        repayComponents = repayComponentSort(repayComponents, orderBo.getRepayTrialOrderConfigs().getIncomeOrder());
        //分期入账明细
        List<IncomePlanTrialFeign> incomePlanTrialList = Lists.newArrayList();
        Map<Integer,BankStagePlan> bankStagePlanMap = orderBo.getBankRepayPlans().stream().collect(Collectors.toMap(BankStagePlan::getStageNo,stagePlan -> stagePlan, (key1, key2) -> key2));
        for (StagePlanBo stagePlanBo : orderBo.getRepayStagePlanList()) {
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlanBo.getAdjustAmountInfoBo();
            Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap = Maps.newHashMap();
            //获取资方回灌计划
            BankStagePlan bankStagePlan = bankStagePlanMap.get(stagePlanBo.getStageNo());
            if (bankStagePlan != null) {
                Map<ComponentsEnum, BankComponentAmount> bankComponentAmountMap = bankStagePlan.getComponentAmountMap();

                for (ComponentsEnum componentsEnum : repayComponents) {
                    AdjustAmountInfoBo componentAmountInfo = adjustAmountInfoBo.get(componentsEnum);
                    BankComponentAmount bankComponentAmount = bankComponentAmountMap.get(componentsEnum);
                    if (componentAmountInfo == null || bankComponentAmount == null) {
                        continue;
                    }

                    //有变动成分，还款金额为零时也继续分配金额
                    if (repayAmount == 0 && !componentHadChange(componentAmountInfo)) {
                        continue;
                    }

                    //当前分期对应成分剩余金额
                    int componentLeftAmount = Math.max(bankComponentAmount.getRepayAmount(), 0);
                    //分期成分本次入账金额
                    int componentIncomeAmount = Math.min(componentLeftAmount, repayAmount);
                    //减少入账总金额
                    repayAmount -= componentIncomeAmount;

                    AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(componentAmountInfo, 0, 0, componentIncomeAmount);
                    if (componentHadChange(amountInfoBo)) {
                        AdjustAmountInfoBoFeign amountInfoBoFeign = BeanCopyUtil.depthCopy(amountInfoBo, AdjustAmountInfoBoFeign.class);
                        incomeAdjustAmountInfoMap.put(componentsEnum.toString(), amountInfoBoFeign);
                    }
                }
            }

            if (incomeAdjustAmountInfoMap.isEmpty()) {
                continue;
            }

            trialDeductBo.setTrialAmount(repayAmount);
            IncomePlanTrialFeign incomePlanTrialFeign = BuildIncomeTrialFeign.buildIncomePlanTrialFeign(stagePlanBo, incomeAdjustAmountInfoMap);
            incomePlanTrialList.add(incomePlanTrialFeign);
        }
        if (CollectionUtils.isEmpty(incomePlanTrialList)) {
            return null;
        }

        return BuildIncomeTrialFeign.buildIncomeOrderTrialFeign(orderBo.getOrderNo(), incomePlanTrialList, orderBo);
    }

    private List<ComponentsEnum> repayComponentSort(List<ComponentsEnum> repayComponents, List<OrderedItem<ComponentsEnum>> incomeOrder) {
        List<ComponentsEnum> incomeComponentOrder = incomeOrder.stream()
                .sorted(Comparator.comparing(OrderedItem::getOrder))
                .collect(Collectors.toList())
                .stream()
                .map(OrderedItem::getElement)
                .collect(Collectors.toList());

        List<ComponentsEnum> repayComponentOrder = Lists.newArrayList();

        incomeComponentOrder.forEach(componentsEnum -> {
            if (repayComponents.contains(componentsEnum)) {
                repayComponentOrder.add(componentsEnum);
            }
        });

        return repayComponentOrder;
    }

    private boolean componentHadChange(AdjustAmountInfoBo infoBo) {
        if (infoBo.getRepayCouponDownValue() == 0 && infoBo.getRepayCouponReverseValue() == 0
                && infoBo.getReduceValue() == 0 && infoBo.getRepayValue() == 0) {
            return false;
        }
        return true;
    }

}
