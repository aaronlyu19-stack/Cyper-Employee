package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.BankComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 * Created by maxinyu on 2022-01-14.
 */
@Service
public class OrderInfoEnhanceService {

    @Autowired
    private BankGateWayClient bankGateWayClient;

    /**
     * 订单属性：回灌计划增强
     * @param orderBo
     * @return
     */
    public List<BankStagePlan> bankPlanEnhance(OrderInfoBo orderBo, Integer repayAmount) {
        List<Integer> stageNos = orderBo.getRepayStagePlanList().stream().map(StagePlanInfoBo::getStageNo).collect(Collectors.toList());
        // 资方还款试算
        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(orderBo.getBank())
                .orderNo(orderBo.getOrderNo())
                .trialAmount(repayAmount)
                .stageNoList(stageNos)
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
        return bankRepayTrialPlans;
    }
}
