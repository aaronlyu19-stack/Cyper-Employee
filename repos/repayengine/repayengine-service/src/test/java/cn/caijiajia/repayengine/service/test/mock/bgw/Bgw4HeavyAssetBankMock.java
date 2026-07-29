package cn.caijiajia.repayengine.service.test.mock.bgw;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import cn.caijiajia.repayengine.service.test.utils.DataStoreUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.mockito.Mockito;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/6
 */
@SuppressWarnings("ALL")
public class Bgw4HeavyAssetBankMock {
    private static final ThreadLocal<BankStageOrderBo> boThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<List<CommonRepayTrialResp.BalanceItemPlan>> balanceItemPlanThreadLocal = new ThreadLocal<>();

    public static void stab(BankGatewayProxyService bankGatewayProxyService) {
        defaultStab(bankGatewayProxyService);

        Mockito.doNothing().when(bankGatewayProxyService).incomeNotify(Mockito.any());
    }

    public static void stab(BankgatewayRpc bankgatewayRpc) {
        Mockito.when(bankgatewayRpc.getFundCanSettleAmount(Mockito.any()))
                .thenAnswer(mock -> {
                    FundCanSettleReq fundCanSettleReq = mock.getArgument(0);
                    return FundCanSettleResp
                            .builder()
                            .orderNo(fundCanSettleReq.getOrderNo())
                            .ext(null)
                            .stageAccountDetails(Lists.newArrayList(
                                    FundCanSettleResp.StageAccountDetail
                                            .builder()
                                            .stageNo(fundCanSettleReq.getStageNos().get(0))
                                            .totalAmount(1000)
                                            .actualAmounts(100)
                                            .canSettlement(false)
                                            .build()))
                            .build();
                });
    }


    static void defaultStab(BankGatewayProxyService bankGatewayProxyService) {
        Mockito.when(bankGatewayProxyService.preRepay(Mockito.any())).thenAnswer(mock -> PreRepayResp.builder()
                .channel(RepayChannelEnum.PAYMENT)
                .canSplit(true)
                .build());

        Mockito.when(bankGatewayProxyService.commonRepayTrial(Mockito.any())).thenAnswer(mock -> {
            CommonRepayTrialReq req = mock.getArgument(0);
            return CommonRepayTrialResp.builder()
                    .bank(req.getBank())
                    .orderNo(req.getOrderNo())
                    .repayAmount(req.getTrialAmount())
                    .balanceItemList(buildBalanceItemList(req.getTrialAmount(), req.getStageNoList()))
                    .build();
        });

        Mockito.when(bankGatewayProxyService.getStageOrder(Mockito.any())).thenAnswer(mock -> {
            GetStageOrderReq req = mock.getArgument(0);
            OrdersInfo ordersInfo = DataStoreUtil.getOrdersInfoByStageOrderNo(req.getOrderNo());
            BankStageOrderBo bo = BankStageOrderBo.builder()
                    .bank(req.getBank())
                    .assetId(req.getAssetId())
                    .uid(req.getUid())
                    .orderNo(ordersInfo.getOrderNo())
                    .stagePlans(ordersInfo.getPlanInfoList().stream()
                            .map(plan -> Bgw4HeavyAssetBankMock.buildBankStagePlanBo(plan, ordersInfo))
                            .collect(Collectors.toList()))
                    .build();
            boThreadLocal.set(bo);
            return bo;
        });

        Mockito.when(bankGatewayProxyService.repay(Mockito.any())).thenAnswer(mock -> {
            RepayResp repayResp = new RepayResp();
            repayResp.setTransResult(RepayQueryResult.RepayResult.UNKNOWN.name());
            return repayResp;
        });

        Mockito.when(bankGatewayProxyService.queryRepayStatus(Mockito.any())).thenAnswer(mock -> {
            RepayResp repayResp = new RepayResp();
            repayResp.setTransResult(RepayQueryResult.RepayResult.SUCCESS.name());
            repayResp.setChannel("testBgChannel");
            repayResp.setMessage("BG测试扣款结果描述");
            repayResp.setAmountDetailList(buildAmountDetailList(balanceItemPlanThreadLocal.get()));
            repayResp.setBankStageOrderBo(boThreadLocal.get());
            return repayResp;
        });
    }

    private static List<PreRepayResp.AmountDetail> buildAmountDetailList(List<CommonRepayTrialResp.BalanceItemPlan> bankStageOrderBo) {
        if (CollectionUtils.isEmpty(bankStageOrderBo)) {
            return null;
        }
        return bankStageOrderBo.stream().map(item -> item.getBalanceItems().stream()
                .map(componentsEnum -> PreRepayResp.AmountDetail.builder()
                        .stage(item.getStage())
                        .repayBalanceType(componentsEnum.getType())
                        .amount(componentsEnum.getAmount())
                        .build()).collect(Collectors.toList()))
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }

    private static BankStagePlanBo buildBankStagePlanBo(OrdersInfo.PlanInfo planInfo, OrdersInfo ordersInfo) {
        Map<ComponentsEnum, RepayComponentInfo> map = ComponentsEnumConverter.assembleDetailAmount(planInfo);
        return BankStagePlanBo.builder()
                .stageOrderNo(ordersInfo.getOrderNo())
                .stagePlanNo(planInfo.getStagePlanNo())
                .stageNo(planInfo.getStageNo())
                .components(map.values().stream()
                        .map(item -> BankStagePlanBo.BalanceItem.builder()
                                .type(item.getComponentsEnum().name())
                                .amount(item.getTotalAmount())
                                .build())
                        .collect(Collectors.toList()))
                .oweComponents(map.values().stream()
                        .map(item -> BankStagePlanBo.BalanceItem.builder()
                                .type(item.getComponentsEnum().name())
                                .amount(item.getLeftAmount())
                                .build())
                        .collect(Collectors.toList()))
                .totalAmount(map.get(ComponentsEnum.AMOUNT).getTotalAmount())
                .principal(map.get(ComponentsEnum.PRINCIPAL).getTotalAmount())
                .interest(map.get(ComponentsEnum.INTEREST).getTotalAmount())
                .build();
    }

    public static List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemList(Integer trialAmount, List<Integer> stageNoList) {
        stageNoList.sort(Integer::compareTo);
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = new CommonRepayTrialResp.BalanceItemPlan();
        balanceItemPlan.setStage(stageNoList.get(0));
        int principal = ThreadLocalRandom.current().nextInt(trialAmount / 2, trialAmount);
        int fee = trialAmount - principal;
        balanceItemPlan.setBalanceItems(Lists.newArrayList(
                CommonRepayTrialResp.BalanceItem.builder()
                        .type(ComponentsEnum.PRINCIPAL.name())
                        .amount(principal)
                        .build(),
                CommonRepayTrialResp.BalanceItem.builder()
                        .type(ComponentsEnum.FEE.name())
                        .amount(fee)
                        .build()));
        List<CommonRepayTrialResp.BalanceItemPlan> list = Lists.newArrayList(balanceItemPlan);
        balanceItemPlanThreadLocal.set(list);
        return list;
    }
}
