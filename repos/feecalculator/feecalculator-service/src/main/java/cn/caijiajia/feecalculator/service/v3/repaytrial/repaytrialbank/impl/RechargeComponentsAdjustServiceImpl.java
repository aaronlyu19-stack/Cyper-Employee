package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v3.bo.OrderBo;
import cn.caijiajia.feecalculator.common.v3.bo.StagePlanBo;
import cn.caijiajia.feecalculator.service.v3.methord.EarlySettleFactory;
import cn.caijiajia.feecalculator.service.v3.repaytrial.OrderService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.ComponentsAdjustService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.RepayTrialTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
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
public class RechargeComponentsAdjustServiceImpl implements ComponentsAdjustService {

    public static final String COMPONENT_ADJUST = "componentsAdjust";

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public String getRepayTrialType() {
        return RepayTrialTypeEnum.RETURN_BANK.name().concat("_").concat(COMPONENT_ADJUST);
    }

    @Override
    public OrderBo doComponentsAdjust(OrderBo orderBo, int repayAmount, Date repayDate, boolean isBill, List<String> earlySettleOrderNo) {
        Map<Integer, BankStagePlan> bankPlanMap = orderBo.getBankRepayPlans().stream()
                .collect(Collectors.toMap(BankStagePlan::getStageNo, stagePlan -> stagePlan, (key1, key2) -> key2));

        List<StagePlanBo> repayStagePlanList = orderBo.getRepayStagePlanList();
        for(StagePlanBo repayStagePlan : repayStagePlanList){
            BankStagePlan bankStagePlan = bankPlanMap.get(repayStagePlan.getStageNo());
            //提前结清会缩期
            Map<ComponentsEnum, BankComponentAmount> bankMap = bankStagePlan.getComponentAmountMap();
            Map<ComponentsEnum, AdjustAmountInfoBo> repayMap = repayStagePlan.getAdjustAmountInfoBo();

            for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : repayMap.entrySet()) {
                ComponentsEnum componentsEnum = entry.getKey();
                BankComponentAmount bankAmountInfo = bankMap.get(componentsEnum);
                AdjustAmountInfoBo repayAmountInfo = entry.getValue();
                if(bankAmountInfo != null) {
                    Integer schdAmt = bankAmountInfo.getAmount();
                    Integer preValue = repayAmountInfo.getPreValue();
                    int reduceValue = preValue - schdAmt;
                    AdjustAmountInfoBo adjustAmountInfo = OrderService.buildAdjustAmountInfo(repayAmountInfo,0,reduceValue,0);
                    repayMap.put(componentsEnum, adjustAmountInfo);
                }
            }
        }

        //订单调整后待还金额
        int needRepayAmount = orderBo.getRepayStagePlanList()
                .stream()
                .mapToInt(planBo -> planBo.getAdjustAmountInfoBo()
                        .values()
                        .stream()
                        .mapToInt(AdjustAmountInfoBo::getPostLeftValue)
                        .sum())
                .sum();

        orderBo.setNeedRepayAmount(needRepayAmount);
        earlySettleOrderNo.add(orderBo.getOrderNo());

        if (EarlySettleFactory.isEarlySettleOrder(orderBo, repayDate)) {
            if(repayAmount >= needRepayAmount) {
                orderBo.setEarlySettleType(EarlySettleTypeEnum.ALL_EARLY_SETTLE);
            }
        }

        return orderBo;
    }

    /**
     * 成分调整
     * @param repayStagePlan
     * @param bankStagePlan
     */
    private void componentsAdjust(StagePlanBo repayStagePlan,BankStagePlan bankStagePlan) {
        Map<ComponentsEnum, BankComponentAmount> bankMap = bankStagePlan.getComponentAmountMap();
        Map<ComponentsEnum, AdjustAmountInfoBo> repayMap = repayStagePlan.getAdjustAmountInfoBo();

        for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : repayMap.entrySet()) {
            ComponentsEnum componentsEnum = entry.getKey();
            BankComponentAmount bankAmountInfo = bankMap.get(componentsEnum);
            AdjustAmountInfoBo repayAmountInfo = entry.getValue();
            if(bankAmountInfo != null) {
                Integer schdAmt = bankAmountInfo.getAmount();
                Integer preValue = repayAmountInfo.getPreValue();
                int reduceValue = preValue - schdAmt;
                AdjustAmountInfoBo adjustAmountInfo = OrderService.buildAdjustAmountInfo(repayAmountInfo,0,reduceValue,0);
                repayMap.put(componentsEnum, adjustAmountInfo);
            }
        }
    }

    /**
     * 缩期逻辑
     * @param repayStagePlan
     * @param originalPlan
     */
    private void contractePeriod(StagePlanBo repayStagePlan,StagePlanBo originalPlan){
        Map<ComponentsEnum, AdjustAmountInfoBo> originComponentMap = originalPlan.getAdjustAmountInfoBo();
        Map<ComponentsEnum, AdjustAmountInfoBo> repayComponentMap = repayStagePlan.getAdjustAmountInfoBo();
        for (Map.Entry<ComponentsEnum, AdjustAmountInfoBo> entry : repayComponentMap.entrySet()) {
            ComponentsEnum componentsEnum = entry.getKey();
            AdjustAmountInfoBo originAmountInfo = originComponentMap.get(componentsEnum);
            AdjustAmountInfoBo adjustAmountInfoBo = getAdjustAmountInfoBo(originAmountInfo.getPreValue(),originAmountInfo.getPreLeftValue(),originAmountInfo.getPreLeftValue());
            repayComponentMap.put(componentsEnum,adjustAmountInfoBo);
        }
        repayStagePlan.setAdjustAmountInfoBo(repayComponentMap);
    }

    /**
     * 缩期成分变动
     * @param preValue
     * @param preLeftValue
     * @param reduceValue
     * @return
     */
    private AdjustAmountInfoBo getAdjustAmountInfoBo(Integer preValue, Integer preLeftValue,int reduceValue) {
        AdjustAmountInfoBo adjustAmountInfoBo = new AdjustAmountInfoBo();
        adjustAmountInfoBo.setPreValue(preValue);
        adjustAmountInfoBo.setPostValue(0);
        adjustAmountInfoBo.setChangeValue(adjustAmountInfoBo.getPostValue() - preValue);

        adjustAmountInfoBo.setPreLeftValue(preLeftValue);
        adjustAmountInfoBo.setPostLeftValue(0);
        adjustAmountInfoBo.setChangeLeftValue(adjustAmountInfoBo.getPostLeftValue() - preLeftValue);

        adjustAmountInfoBo.setRepayCouponDownValue(0);
        adjustAmountInfoBo.setRepayCouponReverseValue(0);

        adjustAmountInfoBo.setReduceValue(reduceValue);
        adjustAmountInfoBo.setRepayValue(0);
        return adjustAmountInfoBo;
    }

    /**
     * 订单增强，获取资方回灌计划
     * @param orderBo
     */
    public void enhanceOrderInfo(OrderBo orderBo) {
        if(CollectionUtils.isEmpty(orderBo.getBankRepayPlans())){
            Integer repayAmount = orderBo.getRepayStagePlanList().stream()
                    .mapToInt(planBo -> planBo.getAdjustAmountInfoBo()
                            .values()
                            .stream()
                            .mapToInt(AdjustAmountInfoBo::getPostLeftValue)
                            .sum()).sum();

            List<Integer> stageNos = orderBo.getRepayStagePlanList().stream().map(StagePlanBo::getStageNo).collect(Collectors.toList());
            // 资方还款试算
            CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                    .bank(orderBo.getBank())
                    .orderNo(orderBo.getOrderNo())
                    .stageNoList(stageNos)
                    .trialAmount(repayAmount)
                    .build();
            CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);

            //资方试算结果
            List<BankStagePlan> bankRepayTrialPlans = Lists.newArrayList();

            if(CollectionUtils.isNotEmpty(resp.getBalanceItemList())){
                resp.getBalanceItemList().forEach(balanceItemPlan -> {
                    Map<ComponentsEnum, BankComponentAmount> componentAmountMap = Maps.newHashMap();
                    balanceItemPlan.getBalanceItems().forEach(balance -> {
                        BankComponentAmount componentAmount = new BankComponentAmount();
                        //应还金额
                        Integer schdAmt = balanceItemPlan.getCurrentItems().stream()
                                .filter(f->f.getType().equals(balance.getType()))
                                .mapToInt(CommonRepayTrialResp.BalanceItem::getAmount).sum();
                        componentAmount.setAmount(schdAmt);
                        //实还金额
                        componentAmount.setRepayAmount(balance.getAmount());
                        componentAmountMap.put(ComponentsEnum.valueOf(balance.getType()), componentAmount);
                    });

                    BankStagePlan bankStagePlan = BankStagePlan.builder()
                            .stageNo(balanceItemPlan.getStage())
                            .componentAmountMap(componentAmountMap)
                            .build();
                    bankRepayTrialPlans.add(bankStagePlan);
                });
            }
            orderBo.setBankRepayPlans(bankRepayTrialPlans);
        }
    }
}
