package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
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
public class OrderDeductDistributionServiceImpl implements DeductDistributionService {

    public static final String DEDUCT_DISTRIBUTION = "deductDistribution";

    @Override
    public String getRepayTrialType() {
        return RepayTrialTypeEnum.INNER_COMPUTE.name().concat("_").concat(DEDUCT_DISTRIBUTION);
    }

    @Override
    public IncomeOrderTrialFeign getIncomeAdjustAmountInfoMap(OrderBo orderBo, TrialDeductBo trialDeductBo, List<ComponentsEnum> repayComponents, List<ComponentsEnum> notRepayComponents) {
        int repayAmount = trialDeductBo.getTrialAmount();
        repayComponents = repayComponentSort(repayComponents, orderBo.getRepayTrialOrderConfigs().getIncomeOrder());
        //分期入账明细
        List<IncomePlanTrialFeign> incomePlanTrialList = Lists.newArrayList();

        for (StagePlanBo stagePlanBo : orderBo.getRepayStagePlanList()) {
            //调账成分明细
            Map<ComponentsEnum, AdjustAmountInfoBo> adjustAmountInfoBo = stagePlanBo.getAdjustAmountInfoBo();
            //余额成分入账分期明细
            Map<String, AdjustAmountInfoBoFeign> incomeAdjustAmountInfoMap = Maps.newHashMap();

            for (ComponentsEnum componentsEnum : repayComponents) {
                AdjustAmountInfoBo componentAmountInfo = adjustAmountInfoBo.get(componentsEnum);

                if (componentAmountInfo == null) {
                    continue;
                }

                if (repayAmount == 0 && !componentHadChange(componentAmountInfo)) {
                    continue;
                }
                //当前分期对应成分剩余金额
                int componentLeftAmount = Math.max(componentAmountInfo.getPostLeftValue(), 0);
                //分期成分本次入账金额
                int componentIncomeAmount = Math.min(componentLeftAmount, repayAmount);
                //减少入账总金额
                repayAmount -= componentIncomeAmount;
                if (componentIncomeAmount > 0 || adjustAmountInfoBo.get(ComponentsEnum.PRINCIPAL).getPostLeftValue() == 0) {
                    AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(componentAmountInfo
                            , 0, 0, componentIncomeAmount);
                    if (componentHadChange(amountInfoBo)) {
                        AdjustAmountInfoBoFeign amountInfoBoFeign = BeanCopyUtil.depthCopy(amountInfoBo, AdjustAmountInfoBoFeign.class);
                        incomeAdjustAmountInfoMap.put(componentsEnum.toString(), amountInfoBoFeign);
                        //调账、优惠券减免入账只记录一次
                        cleanReduceComponent(componentAmountInfo);
                    }
                }

                if (isEarlySettle(orderBo) && CollectionUtils.isNotEmpty(notRepayComponents)) {
                    //提前结清减免结清的成分保留
                    for (ComponentsEnum component : notRepayComponents) {
                        AdjustAmountInfoBo notRepayComponent = adjustAmountInfoBo.get(component);
                        if (notRepayComponent != null) {
                            AdjustAmountInfoBo amountInfoBo = OrderService.buildAdjustAmountInfo(notRepayComponent
                                    , 0, 0, 0);
                            if (componentHadChange(amountInfoBo)) {
                                AdjustAmountInfoBoFeign amountInfoBoFeign = BeanCopyUtil.depthCopy(amountInfoBo, AdjustAmountInfoBoFeign.class);
                                incomeAdjustAmountInfoMap.put(component.toString(), amountInfoBoFeign);
                                //调账、优惠券减免入账只记录一次
                                cleanReduceComponent(notRepayComponent);
                            }
                        }
                    }
                }
            }

            if (incomeAdjustAmountInfoMap.isEmpty()) {
                continue;
            }

            IncomePlanTrialFeign incomePlanTrialFeign = BuildIncomeTrialFeign.buildIncomePlanTrialFeign(stagePlanBo, incomeAdjustAmountInfoMap);
            incomePlanTrialList.add(incomePlanTrialFeign);
        }
        if (CollectionUtils.isEmpty(incomePlanTrialList)) {
            return null;
        }
        trialDeductBo.setTrialAmount(repayAmount);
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

    private boolean isEarlySettle(OrderBo orderBo) {
        return orderBo.getEarlySettleType() == EarlySettleTypeEnum.ALL_EARLY_SETTLE || orderBo.getEarlySettleType() == EarlySettleTypeEnum.PRINCIPAL_AND_FEE_EARLY_SETTLE;
    }

    private boolean componentHadChange(AdjustAmountInfoBo infoBo) {
        if (infoBo.getRepayCouponDownValue() == 0 && infoBo.getRepayCouponReverseValue() == 0
                && infoBo.getReduceValue() == 0 && infoBo.getRepayValue() == 0) {
            return false;
        }
        return true;
    }

    private void cleanReduceComponent(AdjustAmountInfoBo amountInfoBo) {
        amountInfoBo.setRepayCouponDownValue(0);
        amountInfoBo.setRepayCouponReverseValue(0);
        amountInfoBo.setReduceValue(0);
        amountInfoBo.setRepayValue(0);
    }

}
