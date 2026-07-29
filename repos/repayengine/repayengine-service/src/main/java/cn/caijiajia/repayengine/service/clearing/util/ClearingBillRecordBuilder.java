package cn.caijiajia.repayengine.service.clearing.util;

import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.SplitProfitsTrialV2Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.StageOrderReq;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.SplitProfitsTrialV3Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.StageOrderV3Req;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.SplitAmount;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.SplitProfitsTrialV2Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v2.StageOrderResp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitAmountV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.SplitProfitsTrialV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StageOrderV3Resp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.v3.StagePlanV3Resp;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.ClearingBill;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingBillExtend;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingParam;
import cn.caijiajia.repayengine.service.clearing.repository.dto.billextend.ClearingStageOrderInfo;
import cn.caijiajia.repayengine.service.clearing.repository.util.ClearingBillUtils;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/8
 */
public class ClearingBillRecordBuilder {

    private ClearingBillRecordBuilder() {
    }

    public static List<ClearingBill> buildClearingBillV3List(DeductBill deductBill, SplitProfitsTrialV3Req v3Req, SplitProfitsTrialV3Resp v3Resp) {
        List<ClearingBill> clearingBillList = Lists.newArrayList();
        Map<String, StageOrderV3Resp> orderV3RespMap = v3Resp.getStageOrderV3Resps().stream().collect(Collectors.toMap(StageOrderV3Resp::getOrderNo, Function.identity()));
        for (StageOrderV3Req stageOrderV3Req : v3Req.getStageOrderV3Reqs()) {
            StageOrderV3Resp stageOrderV3Resp = orderV3RespMap.get(stageOrderV3Req.getOrderNo());
            clearingBillList.add(buildClearingBillV3(deductBill, v3Req, stageOrderV3Req, stageOrderV3Resp));
        }
        return clearingBillList;
    }

    public static List<ClearingBill> buildClearingBillList(BaseRepaymentBill repaymentBill, SplitProfitsTrialV2Req v2Req, SplitProfitsTrialV2Resp v2Resp) {
        Map<String, StageOrderResp> orderClearingRespMap = v2Resp.getStageOrderResps().stream().collect(Collectors.toMap(StageOrderResp::getOrderNo, Function.identity()));
        List<ClearingBill> clearingBillList = Lists.newArrayList();
        for (StageOrderReq orderClearingReq : v2Req.getSplitProfitsTrialOrders()) {
            StageOrderResp orderClearingResp = orderClearingRespMap.get(orderClearingReq.getOrderNo());
            ClearingBill clearingBill = buildClearingBill(repaymentBill, v2Req, orderClearingReq, orderClearingResp);
            if (clearingBill == null) {
                continue;
            }
            clearingBillList.add(clearingBill);
        }
        return clearingBillList;
    }

    /**
     * 构建清分单
     * @param deductBill 扣款单
     * @param trialResult 试算结果
     * @return 清分单
     */
    public static ClearingBill buildClearingBill(DeductBill deductBill, String orderNo, Map<String, Integer> trialResult) {

        return ClearingBill.builder()
                .clearingBillNo(IDUtils.genUUID())
                .uid(deductBill.getUid())
                .clearingSerial(deductBill.getRepayApplyNo())
                .repayApplyNo(deductBill.getRepayApplyNo())
                .repaymentBillNo(deductBill.getRepaymentBillNo())
                .stageOrderNo(orderNo)
                .assetBank(deductBill.getAssetBank().name())
                .assetId(deductBill.fetchExtInfo().getAssetId())
                .totalAmount(deductBill.getDeductAmount().longValue())
                .clearingAmountResult(trialResult)
                .clearingSystem(CommonConst.REPAY_ENGINE)
                .build();

    }

        private static ClearingBill buildClearingBillV3(DeductBill deductBill, SplitProfitsTrialV3Req v3Req, StageOrderV3Req stageOrderV3Req, StageOrderV3Resp stageOrderV3Resp) {
        Map<String, List<SplitAmountV3Resp>> map = stageOrderV3Resp.getStagePlanV3Resps().stream()
                .map(StagePlanV3Resp::getSplitAmounts)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(SplitAmountV3Resp::getShareCode));

        Map<String, Integer> clearingAmountResult = Maps.newHashMap();
        map.forEach((shareCode, list) -> clearingAmountResult.put(shareCode, list.stream().mapToInt(SplitAmountV3Resp::getActualAmount).sum()));

        return ClearingBill.builder()
                .clearingBillNo(IDUtils.genUUID())
                .uid(deductBill.getUid())
                .clearingSerial(v3Req.getBizSerial())
                .repayApplyNo(deductBill.getRepayApplyNo())
                .repaymentBillNo(deductBill.getRepaymentBillNo())
                .stageOrderNo(stageOrderV3Req.getOrderNo())
                .assetBank(v3Req.getBank())
                .assetId(v3Req.getAssetId())
                .totalAmount(v3Req.getTotalPayAmount().longValue())
                .clearingAmountResult(clearingAmountResult)
                .clearingParam(ClearingParam.builder().stageOrderV3Req(stageOrderV3Req).build())
                .clearingSystem("feeclearing")
                .extend(ClearingBillExtend.builder().stageOrderV3Resp(stageOrderV3Resp).build())
                .build();
    }

    private static ClearingBill buildClearingBill(BaseRepaymentBill repaymentBill, SplitProfitsTrialV2Req v2Req, StageOrderReq orderClearingReq, StageOrderResp orderClearingResp) {
        if (orderClearingResp == null || CollectionUtils.isEmpty(orderClearingResp.getSplitAmountList())) {
            return null;
        }
        Map<String, Integer> clearingAmountResult = orderClearingResp.getSplitAmountList().stream()
                .collect(Collectors.toMap(SplitAmount::getShareCode, SplitAmount::getAmount));

        ClearingParam clearingParam = ClearingParam.builder()
                .orderInfo(ClearingStageOrderInfo.builder()
                        .totalStage(orderClearingReq.getTotalStage())
                        .exceedStatus(orderClearingReq.getExceedStatus())
                        .splitAmountFlag(orderClearingReq.getLabel())
                        .claimStatus(ClearingBillUtils.convert(orderClearingReq.getClaimStatus()))
                        .componentMap(ComponentsEnumConverter.parse(orderClearingReq))
                        .build())
                .build();

        return ClearingBill.builder()
                .clearingBillNo(IDUtils.genUUID())
                .uid(repaymentBill.getUid())
                .clearingSerial(v2Req.getBizSerial())
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .stageOrderNo(orderClearingReq.getOrderNo())
                .assetBank(v2Req.getBank())
                .assetId(v2Req.getAssetId())
                .totalAmount(v2Req.getTotalPayAmount().longValue())
                .clearingAmountResult(clearingAmountResult)
                .clearingParam(clearingParam)
                .clearingSystem("feeclearing")
                .extend(new ClearingBillExtend())
                .build();
    }
}
