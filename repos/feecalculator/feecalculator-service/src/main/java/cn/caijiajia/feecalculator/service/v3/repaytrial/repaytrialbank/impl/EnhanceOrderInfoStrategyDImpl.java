package cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.impl;

import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.feecalculator.common.constant.RechargeBankStrategyEnum;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v2.bo.BankEarlySettleInfo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bo.ComponentAmount;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.domain.bo.LogMonitorBo;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.repaytrialbank.EnhanceOrderInfoStrategy;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


/**
 * <pre>
 * repayTrial接口
 * 提前结清调资方试算获取本息回灌总金额
 * </pre>
 * Created by maxinyu on 2021-11-16.
 */
@Service
public class EnhanceOrderInfoStrategyDImpl implements EnhanceOrderInfoStrategy {

    //分期锁单标示
    private static final String PLAN_PAY_FLAG = "Y";

    @Autowired
    private Configs configs;
    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public RechargeBankStrategyEnum getStrategyNum() {
        return RechargeBankStrategyEnum.STRATEGY_D_CALL_PF_REPAY_TRAIL;
    }

    @Override
    public void doStrategy(OrderInfoBo orderBo, Integer repayAmount, String trialScene) {

        OrderConfigsBo orderConfigsBo = orderBo.getRepayTrialOrderConfigs();
        if(orderConfigsBo.getBankEarlySettleInfo() == null) {
            // 特殊订单号跳过资方试算逻辑
            if(configs.getIgnoreFundTrial().contains(orderBo.getOrderNo())){
                return;
            }

            int repayPrincipalAndFee = orderBo.getRepayStagePlanList()
                    .stream()
                    .mapToInt(plan -> {
                        int principalAndFee = 0;
                        Map<ComponentsEnum, ComponentAmount> componentAmountMap = plan.getComponentAmountMap();
                        if (componentAmountMap.containsKey(ComponentsEnum.PRINCIPAL)) {
                            principalAndFee += ObjectUtils.defaultIfNull(componentAmountMap.get(ComponentsEnum.PRINCIPAL).getLeftAmount(), 0);
                        }

                        if (componentAmountMap.containsKey(ComponentsEnum.FEE)) {
                            principalAndFee += ObjectUtils.defaultIfNull(componentAmountMap.get(ComponentsEnum.FEE).getLeftAmount(), 0);
                        }
                        return principalAndFee;
                    })
                    .sum();
            if (repayPrincipalAndFee == 0) {
                return;
            }
            if (TrialSceneEnum.INCOME.name().equals(trialScene)) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_RECHARGE_INCOME_BANK_PLANS_DROP, String.format("策略：%s 未传入资方入账明细", getStrategyNum().name()), orderBo.getBank(), orderBo.getAssetId());
            }

            BankEarlySettleInfo bankEarlySettleInfo = bankTrial(orderBo);
            orderConfigsBo.setBankEarlySettleInfo(bankEarlySettleInfo);
        }

    }

    private BankEarlySettleInfo bankTrial(OrderInfoBo orderBo) {
        Integer bankRepayTrialAmount = bankGateWayClient.repayTrial(orderBo.getOrderNo(), BankEnum.valueOf(orderBo.getBank()));
        if (bankRepayTrialAmount != null) {
            int leftPrincipal = orderBo.getOriginalStagePlanList()
                    .stream()
                    .mapToInt(plan -> plan.getComponentAmountMap().get(ComponentsEnum.PRINCIPAL) == null
                            ? 0 : ObjectUtils.defaultIfNull(plan.getComponentAmountMap().get(ComponentsEnum.PRINCIPAL).getLeftAmount(), 0))
                    .sum();
            int fee = bankRepayTrialAmount - leftPrincipal;

            //payFlag为Y表示分期已经还款锁单中，只支持未锁单校验
            boolean payFlag = orderBo.getOriginalStagePlanList().stream().anyMatch(m -> PLAN_PAY_FLAG.equals(m.getPayFlag()));
            if(fee < 0 && !payFlag) {
                LogMonitorBo logMonitorBo = LogMonitorBo.builder()
                        .bizKey(LogMonitorKeyEnum.REPAY_TRIAL_BANK_TRIAL_AMOUNT_ERROR.getKey())
                        .desc(LogMonitorKeyEnum.REPAY_TRIAL_BANK_TRIAL_AMOUNT_ERROR.getDesc())
                        .bank(orderBo.getBank())
                        .assetId(orderBo.getAssetId())
                        .orderNo(orderBo.getOrderNo())
                        .ext(String.valueOf(fee))
                        .build();
                logMonitorService.logMonitor(logMonitorBo);
                throw new CjjClientException(ErrorCode.ERR_DEFAULT.getCode(), "资方试算利息为负");
            }

            BankEarlySettleInfo bankEarlySettleInfo = new BankEarlySettleInfo();
            bankEarlySettleInfo.setBankEarlySettle(true);

            Map<ComponentsEnum, Integer> bankAdjustedComponents = Maps.newConcurrentMap();
            bankAdjustedComponents.put(ComponentsEnum.FEE, fee);
            bankAdjustedComponents.put(ComponentsEnum.AMOUNT, bankRepayTrialAmount);

            bankEarlySettleInfo.setBankAdjustedComponents(bankAdjustedComponents);

            return bankEarlySettleInfo;
        }
        return null;
    }
}
