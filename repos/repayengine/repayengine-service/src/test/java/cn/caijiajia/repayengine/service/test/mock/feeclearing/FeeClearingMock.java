package cn.caijiajia.repayengine.service.test.mock.feeclearing;

import cn.caijiajia.feeclearing.common.req.splitprofitstrial.SplitProfitsTrialReq;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.SplitProfitsTrialV2Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.StageOrderReq;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.SplitProfitsTrialV3Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.StageOrderV3Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.StagePlanV3Req;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.SplitProfitsTrialResp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.SplitAmount;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.SplitProfitsTrialV2Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.StageOrderResp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitAmountV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitProfitsTrialV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StageOrderV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StagePlanV3Resp;
import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Queues;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/7/16
 */
public class FeeClearingMock {

    public static void stab(SplitProfitsTrialFeignClient feignClient) {

        Mockito.when(feignClient.splitProfitsTrial(Mockito.any())).thenAnswer(mock -> {
            SplitProfitsTrialReq req = mock.getArgument(0);
            return mockSplitProfitsTrial(req);
        });

        Mockito.when(feignClient.splitProfitsTrialV2(Mockito.any())).thenAnswer(mock -> {
            SplitProfitsTrialV2Req req = mock.getArgument(0);
            return mockSplitProfitsTrialV2(req);
        });

        Mockito.when(feignClient.splitProfitsTrialV3(Mockito.any())).thenAnswer(mock -> {
            SplitProfitsTrialV3Req req = mock.getArgument(0);
            return mockSplitProfitsTrialV3(req);
        });
    }

    private static SplitProfitsTrialResp mockSplitProfitsTrial(SplitProfitsTrialReq req) {
        List<SplitProfitsTrialResp.StageAmountDetailResp> stageAmountDetailList = Lists.newArrayList();
        req.getStageAmountDetails().stream().forEach(stageAmountDetailItem -> {
            SplitProfitsTrialResp.StageAmountDetailResp stageAmountDetailResp = SplitProfitsTrialResp.StageAmountDetailResp.builder()
                    .stageNo(stageAmountDetailItem.getStageNo())
                    .totalAmount(stageAmountDetailItem.getPayTotalAmount())
                    .fundAmount(stageAmountDetailItem.getFundCanSettleAmount())
                    .ourAmount(stageAmountDetailItem.getPayTotalAmount() - stageAmountDetailItem.getFundCanSettleAmount())
                    .extraContent(stageAmountDetailItem.getExtraContent())
                    .build();
            stageAmountDetailList.add(stageAmountDetailResp);
        });
        return SplitProfitsTrialResp.builder()
                .extraContent(req.getExtraContent())
                .orderNo(req.getOrderNo())
                .stageAmountDetails(stageAmountDetailList)
                .build();
    }

    private static SplitProfitsTrialV2Resp mockSplitProfitsTrialV2(SplitProfitsTrialV2Req req) {
        List<StageOrderResp> stageOrderResps = req.getSplitProfitsTrialOrders().stream().map(FeeClearingMock::buildResp).collect(Collectors.toList());
        Collection<SplitAmount> splitAmountList = calcSplitAmounts(stageOrderResps);
        return SplitProfitsTrialV2Resp.builder()
                .bizSerial(req.getBizSerial())
                .totalPayAmount(req.getTotalPayAmount())
                .splitAmountList(Lists.newArrayList(splitAmountList))
                .stageOrderResps(stageOrderResps)
                .build();
    }

    private static SplitProfitsTrialV3Resp mockSplitProfitsTrialV3(SplitProfitsTrialV3Req req) {
        List<StageOrderV3Resp> stageOrderV3RespList = Lists.newArrayList();
        req.getStageOrderV3Reqs().stream().forEach(stageOrderV3ReqItem -> {
            StageOrderV3Resp stageOrderV3Resp = StageOrderV3Resp.builder()
                    .orderNo(stageOrderV3ReqItem.getOrderNo())
                    .stagePlanV3Resps(buildStagePlanV3RespList(stageOrderV3ReqItem))
                    .build();

            stageOrderV3RespList.add(stageOrderV3Resp);
        });

        return SplitProfitsTrialV3Resp.builder()
                .bizSerial(req.getBizSerial())
                .totalPayAmount(req.getTotalPayAmount())
                .stageOrderV3Resps(stageOrderV3RespList)
                .build();
    }

    private static List<StagePlanV3Resp> buildStagePlanV3RespList(StageOrderV3Req stageOrderV3Req) {
        List<StagePlanV3Resp> stagePlanV3RespList = Lists.newArrayList();
        stageOrderV3Req.getStagePlanV3Reqs().stream().forEach(stagePlanV3Req -> {
            StagePlanV3Resp stagePlanV3Resp = StagePlanV3Resp.builder()
                    .orderNo(stageOrderV3Req.getOrderNo())
                    .stage(stagePlanV3Req.getStage())
                    .splitAmounts(buildSplitAmountV3RespList(stagePlanV3Req))
                    .build();
            stagePlanV3RespList.add(stagePlanV3Resp);
        });
        return stagePlanV3RespList;
    }


    private static List<SplitAmountV3Resp> buildSplitAmountV3RespList(StagePlanV3Req stagePlanV3Req) {
        SplitAmountV3Resp splitAmountV3Resp = new SplitAmountV3Resp();
        splitAmountV3Resp.setShareCode("THIRD_PARTY");
        splitAmountV3Resp.setActualAmount(stagePlanV3Req.getPlanTotalPayAmount());
        splitAmountV3Resp.setDueAmount(stagePlanV3Req.getPlanTotalPayAmount());
        return Lists.newArrayList(splitAmountV3Resp);
    }

    private static Collection<SplitAmount> calcSplitAmounts(List<StageOrderResp> stageOrderResps) {
        return stageOrderResps.stream()
                .map(StageOrderResp::getSplitAmountList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(SplitAmount::getShareCode, Function.identity(), (item1, item2) -> {
                    SplitAmount splitAmount = new SplitAmount();
                    splitAmount.setShareCode(item1.getShareCode());
                    splitAmount.setAmount(item1.getAmount() + item2.getAmount());
                    return splitAmount;
                })).values();
    }


    private static StageOrderResp buildResp(StageOrderReq stageOrderReq) {
        StageOrderResp resp = StageOrderResp.builder()
                .orderNo(stageOrderReq.getOrderNo())
                .totalPayAmount(sumComponentAmount(stageOrderReq))
                .build();
        resp.setSplitAmountList(buildSplitAmountList(resp.getTotalPayAmount()));
        return resp;
    }

    private static List<SplitAmount> buildSplitAmountList(int totalAmount) {
        Deque<Integer> amountDeque = Queues.newArrayDeque();
        int count = ShareCodeEnum.values().length;
        for (int i = 0; i < count - 1; i++) {
            int amountItem = ThreadLocalRandom.current().nextInt(totalAmount + 1);
            amountDeque.offer(amountItem);
            totalAmount -= amountItem;
            if (totalAmount == 0) {
                break;
            }
            if (totalAmount < 0) {
                throw new RuntimeException("内部错误");
            }
        }

        if (totalAmount > 0) {
            amountDeque.offer(totalAmount);
        }

        return Arrays.stream(ShareCodeEnum.values()).map(enumItem -> {
            SplitAmount splitAmount = new SplitAmount();
            splitAmount.setAmount(TradeUtils.nvl(amountDeque.poll(), 0));
            splitAmount.setShareCode(enumItem.name());
            return splitAmount;
        }).collect(Collectors.toList());
    }

    private static void checkReq(SplitProfitsTrialV2Req req) {
        int amount = req.getSplitProfitsTrialOrders().stream()
                .mapToInt(FeeClearingMock::sumComponentAmount)
                .sum();
        Preconditions.checkArgument(amount == req.getTotalPayAmount(), "except:" + req.getTotalPayAmount() + ", actual:" + amount);
    }

    private static int sumComponentAmount(StageOrderReq splitProfitsTrialOrder) {
        int amount = 0;
        amount += intValue(splitProfitsTrialOrder.getPrincipal());
        amount += intValue(splitProfitsTrialOrder.getFee());
        amount += intValue(splitProfitsTrialOrder.getWarrantyFee());
        amount += intValue(splitProfitsTrialOrder.getPrepaymentFee());
        amount += intValue(splitProfitsTrialOrder.getCompoundInterest());
        amount += intValue(splitProfitsTrialOrder.getInterest());
        amount += intValue(splitProfitsTrialOrder.getLateFee());
        return amount;
    }

    private static int intValue(Integer value) {
        return NumberUtils.intValue(value);
    }
}
