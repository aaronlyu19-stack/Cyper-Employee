package cn.caijiajia.repayengine.service.clearing.util;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.feeclearing.common.constant.ClaimStatusEnum;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.SplitProfitsTrialV2Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v2.StageOrderReq;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.SplitProfitsTrialV3Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.StageOrderV3Req;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.v3.StagePlanV3Req;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.clearing.dto.ClearingReqParam;
import cn.caijiajia.repayengine.service.repaymentbill.dto.RepaymentBillSeqBo;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.util.ComponentsEnumConverter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2020/5/12
 */
@Slf4j
public class SplitProfitBuilder {

    private static final RELog RE_LOG = RELog.of(log);

    private SplitProfitBuilder() {
    }

    public static SplitProfitsTrialV2Req buildSplitProfitsTrialV2Req(RepayApplyBo repayApplyBo, BaseRepaymentBill repaymentBill, ClearingReqParam reqParam) {
        List<RepayTrialResp.OrderRepayTrial> orderRepayTrialList = repaymentBill.fetchExtInfo().getOrderRepayTrialList();

        SplitProfitsTrialV2Req v2Req = SplitProfitsTrialV2Req.builder()
                .bizSerial(IDUtils.genUUID())
                .totalPayAmount(repayApplyBo.getRepayAmount())
                .bank(repaymentBill.getAssetBank().name())
                .assetId(repaymentBill.fetchExtInfo().getAssetId())
                .splitProfitsTrialOrders(Lists.newArrayList())
                .build();

        for (RepayTrialResp.OrderRepayTrial orderRepayTrial : orderRepayTrialList) {
            StageOrderReq stageOrderReq = StageOrderReq.builder()
                    .orderNo(orderRepayTrial.getStageOrderNo())
                    .totalStage(orderRepayTrial.getTotalStage())
                    .exceedStatus(orderRepayTrial.getOrderExceedStatus())
                    .claimStatus(BooleanUtils.isTrue(reqParam.getClaimed()) ? ClaimStatusEnum.CLAIMED.name() : ClaimStatusEnum.UNCLAIMED.name())
                    .label(reqParam.getSplitAmountFlag())
                    .build();
            ComponentsEnumConverter.assemble(repaymentBill.fetchExtInfo(), stageOrderReq);
            v2Req.getSplitProfitsTrialOrders().add(stageOrderReq);
        }
        return v2Req;
    }

    public static SplitProfitsTrialV3Req buildSplitProfitsTrialV3ReqMultiOrder(List<StageOrderWrapper> stageOrderWrapperList, Map<String, StageOrderContext> stageOrderContextMap, DeductBill deductBill, List<DeductBillStageOrderComponent> stageOrderComponentList) {
        List<StageOrderV3Req> stageOrderV3ReqList = stageOrderComponentList.stream()
                .map(stageOrderComponent -> buildStagePlanV3Req(stageOrderContextMap, stageOrderComponent))
                .collect(Collectors.toList());

        String randomStageOrderNo = stageOrderComponentList.get(0).getStageOrderNo();
        StageOrderWrapper stageOrderWrapper = stageOrderWrapperList.stream()
                .filter(item -> StringUtils.equals(randomStageOrderNo, item.getStageOrderNo())).findFirst()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR));

        return SplitProfitsTrialV3Req.builder()
                .bizSerial(IDUtils.genUUID())
                .totalPayAmount(deductBill.getDeductAmount())
                .bank(stageOrderWrapper.getBank().name())
                .assetId(stageOrderWrapper.getAssetId())
                .stageOrderV3Reqs(stageOrderV3ReqList)
                .build();
    }


    public static SplitProfitsTrialV3Req buildSplitProfitsTrialV3ReqMultiOrder(RepaymentBillHandleForDcp repaymentBillHandleForDcp, Map<String, StageOrderContext> stageOrderContextMap, DeductBill deductBill, Date repayDate) {
        List<RepayTrialPlanListComponent> trialPlanListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();
        Map<String, List<StagePlanRepayComponent>> planInfoByOrderNoMap = trialPlanListComponentList.stream().map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo, Collectors.toList()));

        List<StageOrderV3Req> stageOrderV3ReqList = Lists.newArrayList();
        planInfoByOrderNoMap.forEach((orderNo,planRepayComponentList) -> {
            stageOrderV3ReqList.add(buildOrderV3Req(orderNo,planRepayComponentList,stageOrderContextMap.get(orderNo)));
        });

        return SplitProfitsTrialV3Req.builder()
                .bizSerial(IDUtils.genUUID())
                .totalPayAmount(deductBill.getDeductAmount())
                .bank(trialPlanListComponentList.get(0).getAssetBank().name())
                .assetId(trialPlanListComponentList.get(0).getAssetId())
                .stageOrderV3Reqs(stageOrderV3ReqList)
                .repayDate(repayDate)
                .build();
    }

    private static StageOrderV3Req buildOrderV3Req(String orderNo, List<StagePlanRepayComponent> planRepayComponentList, StageOrderContext stageOrderContext) {

        List<StagePlanV3Req> stagePlanV3ReqList = planRepayComponentList.stream()
                .map(stagePlanInfo -> buildStagePlanV3Req(orderNo, stagePlanInfo)).collect(Collectors.toList());
        return StageOrderV3Req.builder()
                .orderNo(orderNo)
                .orderEarlyPayOff(stageOrderContext.getEarlySettleType() == EarlySettleTypeEnum.ALL_EARLY_SETTLE)
                .stagePlanV3Reqs(stagePlanV3ReqList)
                .build();
    }

    private static StagePlanV3Req buildStagePlanV3Req(String orderNo, StagePlanRepayComponent stagePlanInfo) {
        int planAmount = stagePlanInfo.getRepayComponentInfoList().stream().mapToInt(RepayComponentInfo::getRepayAmount).sum();
        return StagePlanV3Req.builder()
                .orderNo(orderNo)
                .stage(stagePlanInfo.getStageNo())
                .planTotalPayAmount(planAmount)
                .build();
    }


    private static StageOrderV3Req buildStagePlanV3Req(Map<String, StageOrderContext> stageOrderContextMap, DeductBillStageOrderComponent stageOrderComponent) {
        String stageOrderNo = stageOrderComponent.getStageOrderNo();
        StageOrderContext stageOrderContext = stageOrderContextMap.get(stageOrderNo);

        List<StagePlanV3Req> stagePlanV3ReqList = stageOrderComponent.getStagePlanList().stream()
                .map(stagePlanInfo -> buildStagePlanV3Req(stageOrderComponent.getStageOrderNo(), stagePlanInfo)).collect(Collectors.toList());
        return StageOrderV3Req.builder()
                .orderNo(stageOrderNo)
                .orderEarlyPayOff(stageOrderContext.getEarlySettleType() == EarlySettleTypeEnum.ALL_EARLY_SETTLE)
                .stagePlanV3Reqs(stagePlanV3ReqList)
                .build();
    }

    public static SplitProfitsTrialV3Req buildSplitProfitsTrialV3Req(List<StageOrderWrapper> stageOrderWrapperList, RepayTrialBill repayTrialBill, DeductBill deductBill, List<DeductBillStageOrderComponent> stageOrderComponentList, Date repayDate) {
        Map<String, List<DeductBillStageOrderComponent.StagePlanInfo>> map = stageOrderComponentList.stream().collect(Collectors.toMap(DeductBillStageOrderComponent::getStageOrderNo, DeductBillStageOrderComponent::getStagePlanList));
        if (map.size() > 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg() + " : " + deductBill.getDeductBillNo(), map));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        if (repayTrialBill.getTrialResultAmount().intValue() != deductBill.getDeductAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg() + " : " + deductBill.getDeductBillNo(), map));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }

        String stageOrderNo = stageOrderComponentList.get(0).getStageOrderNo();

        List<StagePlanV3Req> stagePlanV3ReqList = stageOrderComponentList.stream()
                .map(DeductBillStageOrderComponent::getStagePlanList)
                .flatMap(Collection::stream)
                .map(stageOrderComponent -> buildStagePlanV3Req(stageOrderNo, stageOrderComponent)).collect(Collectors.toList());

        StageOrderWrapper stageOrderWrapper = stageOrderWrapperList.stream()
                .filter(item -> StringUtils.equals(stageOrderNo, item.getStageOrderNo())).findFirst()
                .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR));
        return SplitProfitsTrialV3Req.builder()
                .bizSerial(IDUtils.genUUID())
                .totalPayAmount(deductBill.getDeductAmount())
                .bank(stageOrderWrapper.getBank().name())
                .assetId(stageOrderWrapper.getAssetId())
                .splitProfitsType(StringUtils.isBlank(deductBill.fetchExtInfo().getSplitProfitsType()) ? null : deductBill.fetchExtInfo().getSplitProfitsType())
                .stageOrderV3Reqs(Lists.newArrayList(StageOrderV3Req.builder()
                        .orderNo(stageOrderNo)
                        .orderEarlyPayOff(repayTrialBill.getEarlySettle())
                        .stagePlanV3Reqs(stagePlanV3ReqList)
                        .build()))
                .repayDate(repayDate)
                .build();
    }

    private static StagePlanV3Req buildStagePlanV3Req(String stageOrderNo, DeductBillStageOrderComponent.StagePlanInfo stageOrderComponent) {
        int planAmount = stageOrderComponent.getComponentInfoList().stream().mapToInt(DeductBillStageOrderComponent.ComponentInfo::getAmount).sum();
        return StagePlanV3Req.builder()
                .orderNo(stageOrderNo)
                .stage(stageOrderComponent.getStageNo())
                .planTotalPayAmount(planAmount)
                .build();
    }


    public static SplitProfitsTrialV3Req buildSplitProfitsTrialV3ReqFor300(RepayTrialBill repayTrialBill, DeductBill deductBill, List<StagePlanItem> stagePlanItemList) {
        Map<String, List<StagePlanItem>> map = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        if (map.size() > 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg() + " : " + deductBill.getDeductBillNo(), map));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        if (repayTrialBill.getTrialResultAmount().intValue() != deductBill.getDeductAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg() + " : " + deductBill.getDeductBillNo(), map));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }

        StagePlanItem stagePlanItem = stagePlanItemList.get(0);

        List<StagePlanV3Req> stagePlanV3ReqList = stagePlanItemList.stream()
                .map(stageOrderComponent -> buildStagePlanV3Req(stagePlanItem.getStageOrderNo(), stageOrderComponent)).collect(Collectors.toList());

        return SplitProfitsTrialV3Req.builder()
                .bizSerial(IDUtils.genUUID())
                .totalPayAmount(deductBill.getDeductAmount())
                .bank(stagePlanItem.getAssetBank().name())
                .assetId(stagePlanItem.getAssetId())
                .splitProfitsType(deductBill.getDeductBillExtInfo() == null ? null : deductBill.getDeductBillExtInfo().getSplitProfitsType())
                .stageOrderV3Reqs(Lists.newArrayList(StageOrderV3Req.builder()
                        .orderNo(stagePlanItem.getStageOrderNo())
                        .orderEarlyPayOff(repayTrialBill.getEarlySettle() != null && repayTrialBill.getEarlySettle())
                        .stagePlanV3Reqs(stagePlanV3ReqList)
                        .build()))
                .build();
    }

    private static StagePlanV3Req buildStagePlanV3Req(String stageOrderNo, StagePlanItem stagePlanItem) {
        return StagePlanV3Req.builder()
                .orderNo(stageOrderNo)
                .stage((int) stagePlanItem.getStageNo())
                .planTotalPayAmount(stagePlanItem.getAmount())
                .build();
    }



    public static SplitProfitsTrialV3Req buildSplitProfitsTrialReq(RepayTrialBill repayTrialBill, DeductBill deductBill) {

        if (repayTrialBill.getTrialResultAmount().intValue() != deductBill.getDeductAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg(), deductBill.getDeductBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        List<RepayTrialV3Resp.StageOrderRepayComponent> stageOrderRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList();
        if (CollectionUtils.isEmpty(stageOrderRepayComponentList) || stageOrderRepayComponentList.size() > 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.MULTI_SHARE_ERROR.getMsg(), deductBill.getDeductBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.MULTI_SHARE_ERROR);
        }
        List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayCompentList = stageOrderRepayComponentList.stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream).collect(Collectors.toList());


        String stageOrderNo = stagePlanRepayCompentList.get(0).getStageOrderNo();

        List<StagePlanV3Req> stagePlanV3ReqList = stagePlanRepayCompentList.stream()
                .map(stagePlanRepayCompent -> buildStagePlanV4Req(stageOrderNo, stagePlanRepayCompent)).collect(Collectors.toList());


        return SplitProfitsTrialV3Req.builder()
                .bizSerial(IDUtils.genUUID())
                .totalPayAmount(deductBill.getDeductAmount())
                .bank(deductBill.getAssetBank().name())
                .assetId(deductBill.fetchExtInfo().getAssetId())
                .splitProfitsType(StringUtils.isBlank(deductBill.fetchExtInfo().getSplitProfitsType()) ? null : deductBill.fetchExtInfo().getSplitProfitsType())
                .stageOrderV3Reqs(Lists.newArrayList(StageOrderV3Req.builder()
                        .orderNo(stageOrderNo)
                        .orderEarlyPayOff(repayTrialBill.getEarlySettle())
                        .stagePlanV3Reqs(stagePlanV3ReqList)
                        .build()))
                .build();
    }

    private static StagePlanV3Req buildStagePlanV4Req(String stageOrderNo, RepayTrialV3Resp.StagePlanRepayComponent stagePlanComponent) {
        return StagePlanV3Req.builder()
                .orderNo(stageOrderNo)
                .stage(stagePlanComponent.getStageNo())
                .planTotalPayAmount(stagePlanComponent.getPlanRepayAmount())
                .build();
    }


}
