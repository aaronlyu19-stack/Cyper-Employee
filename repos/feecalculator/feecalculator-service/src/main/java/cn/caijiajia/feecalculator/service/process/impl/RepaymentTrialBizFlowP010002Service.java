package cn.caijiajia.feecalculator.service.process.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.IncomeTypeEnum;
import cn.caijiajia.feecalculator.common.context.RepaymentTrialContext;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialOrder;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v2.bo.PreRepaymentTrialConfigs;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepayTrialPlan;
import cn.caijiajia.feecalculator.service.Configs;
import cn.caijiajia.feecalculator.service.process.AbstractRepayBizFlowService;
import cn.caijiajia.feecalculator.service.repaytrial.EarlySettleCalculatorMethodFactory;
import cn.caijiajia.feecalculator.service.v2.repaytrial.FundCoreService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @program feecalculator-parent
 * @description:
 * @author: moruihai
 * @create: 2020/05/18 11:28
 */
@Slf4j
@Service("P010002")
public class RepaymentTrialBizFlowP010002Service extends AbstractRepayBizFlowService {

    @Autowired
    private FundCoreService fundCoreService;

    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(RepaymentTrialContext repayContext) {
        if(repayContext.getIsRepayTrial()) {
            IncomeTypeEnum incomeTypeEnum = repayContext.getIncomeTypeEnum();
            if(incomeTypeEnum == null || IncomeTypeEnum.CALCULATE_SELF == incomeTypeEnum) {
                //算费计算，调资方repayTrial查询还款本息
                repayTrial(repayContext);
            }else if(IncomeTypeEnum.SYNC_WITH_BANK == incomeTypeEnum){
                //回灌试算，调资方commonTrial试算结果
                commonTrial(repayContext);
            }
        }

        return createSuccessProcessResult();
    }

    private void commonTrial(RepaymentTrialContext repaymentTrialContext) {
        repaymentTrialContext.getRepaymentTrialReqV2().getRepayTrialOrders().forEach(repayTrialOrderV2 -> {
            if(repayTrialOrderV2.getBankRepayTrialPlans() != null) {
                return;
            }

            PreRepaymentTrialConfigs preRepaymentTrialConfigs = repaymentTrialContext.getPreRepaymentTrialConfigsMap().get(repayTrialOrderV2.getOrderNo());

            List<Integer> repayPlanStageNo = repayTrialOrderV2.getRepayStagePlans().stream().map(RepayTrialPlan::getStageNo).collect(Collectors.toList());
            // 资方还款试算
            CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                    .bank(repayTrialOrderV2.getBank())
                    .orderNo(repayTrialOrderV2.getOrderNo())
                    .stageNoList(repayPlanStageNo)
                    //回灌是单订单，直接用还款金额
                    .trialAmount(repaymentTrialContext.getRepaymentTrialReqV2().getRepayAmount())
                    .build();
            CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);

            //资方试算结果
            List<BankStagePlan> bankRepayTrialPlans = Lists.newArrayList();

            if(CollectionUtils.isNotEmpty(resp.getBalanceItemList())){
                resp.getBalanceItemList().forEach(balanceItemPlan -> {

                    Map<ComponentsEnum, BankStagePlan.ComponentAmount> componentAmountMap = Maps.newHashMap();
                    balanceItemPlan.getBalanceItems().forEach(balanceItem -> {
                        BankStagePlan.ComponentAmount componentAmount = new BankStagePlan.ComponentAmount();
                        componentAmount.setRepayAmount(balanceItem.getAmount());
                        componentAmountMap.put(ComponentsEnum.valueOf(balanceItem.getType()), componentAmount);
                    });

                    BankStagePlan bankStagePlan = BankStagePlan.builder()
                            .stageNo(balanceItemPlan.getStage())
                            .componentAmountMap(componentAmountMap)
                            .build();

                    bankRepayTrialPlans.add(bankStagePlan);
                });
            }
            repayTrialOrderV2.setBankRepayTrialPlans(bankRepayTrialPlans);

            bankPlanPayOffTrial(repayTrialOrderV2, preRepaymentTrialConfigs, repayPlanStageNo);
        });
    }

    private void bankPlanPayOffTrial(RepayTrialOrderV2 repayTrialOrderV2, PreRepaymentTrialConfigs preRepaymentTrialConfigs, List<Integer> repayPlanStageNo) {
        //待还分期剩余金额
        int leftAmount = repayTrialOrderV2.getOriginalStagePlans().stream()
                .filter(plan -> repayPlanStageNo.contains(plan.getStageNo()))
                .mapToInt(RepayStagePlanBo::getLeftAmount)
                .sum();

        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(repayTrialOrderV2.getBank())
                .orderNo(repayTrialOrderV2.getOrderNo())
                .stageNoList(repayPlanStageNo)
                //回灌是单订单，直接用还款金额
                .trialAmount(leftAmount)
                .build();
        CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);
        int bankPayOffAmount = resp.getRepayAmount();

        RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = new RepayTrialOrder.BankEarlySettleInfo();
        Map<ComponentsEnum, Integer> bankAdjustedComponents = Maps.newConcurrentMap();
        bankAdjustedComponents.put(ComponentsEnum.AMOUNT, bankPayOffAmount);
        bankEarlySettleInfo.setBankAdjustedComponents(bankAdjustedComponents);
        preRepaymentTrialConfigs.setBankEarlySettleInfo(bankEarlySettleInfo);
    }

    private void repayTrial(RepaymentTrialContext repayContext) {
        //还款日期
        Date repayDate = repayContext.getRepaymentTrialReqV2().getRepayDate();
        for (RepayTrialOrderV2 repayTrialOrderV2 : repayContext.getRepayTrialOrderV2s()) {
            RepayTrialOrder repayTrialOrder = BeanCopyUtil.depthCopy(repayTrialOrderV2, RepayTrialOrder.class);
            boolean isEarlySettle = EarlySettleCalculatorMethodFactory.isEarlySettle(repayTrialOrder, repayDate);
            if (!isEarlySettle) {
                continue;
            }
            PreRepaymentTrialConfigs preRepaymentTrialConfigs = repayContext.getPreRepaymentTrialConfigsMap().get(repayTrialOrderV2.getOrderNo());
            //调用资方试算
            if(isNeedBankGatewayTrial(repayTrialOrderV2)){
                Integer bankRepayTrialAmount = bankGateWayClient.repayTrial(repayTrialOrderV2.getOrderNo(), BankEnum.valueOf(repayTrialOrderV2.getBank()));
                if(bankRepayTrialAmount != null){
                    //订单剩余未还本金
                    int leftPrincipal = repayTrialOrderV2.getOriginalStagePlans()
                            .stream()
                            .mapToInt(RepayStagePlanBo::getLeftPrincipal)
                            .sum();
                    int fee = bankRepayTrialAmount - leftPrincipal;
                    RepayTrialOrder.BankEarlySettleInfo bankEarlySettleInfo = new RepayTrialOrder.BankEarlySettleInfo();
                    bankEarlySettleInfo.setBankEarlySettle(true);

                    Map<ComponentsEnum, Integer> bankAdjustedComponents = Maps.newConcurrentMap();
                    bankAdjustedComponents.put(ComponentsEnum.AMOUNT, bankRepayTrialAmount);
                    bankAdjustedComponents.put(ComponentsEnum.FEE, fee);

                    bankEarlySettleInfo.setBankAdjustedComponents(bankAdjustedComponents);

                    preRepaymentTrialConfigs.setBankEarlySettleInfo(bankEarlySettleInfo);
                }
            }
        }
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.P010002;
    }

    /**
     * 是否需要调用资方试算
     */
    private boolean isNeedBankGatewayTrial(RepayTrialOrderV2 repayTrialOrderV2) {
        // 特殊订单号跳过资方试算逻辑
        if(configs.getIgnoreFundTrial().contains(repayTrialOrderV2.getOrderNo())){
            return false;
        }
        List<RepayStagePlanBo> originalStagePlans = repayTrialOrderV2.getOriginalStagePlans();
        int repayPrincipalAndFee = originalStagePlans.stream()
                .mapToInt(plan -> plan.getLeftPrincipal() + plan.getLeftFee())
                .sum();

        if(repayPrincipalAndFee == 0) {
            return false;
        }

        return fundCoreService.isNeedBankGatewayTrial(repayTrialOrderV2.getBank(), repayTrialOrderV2.getAssetId());
    }

}
