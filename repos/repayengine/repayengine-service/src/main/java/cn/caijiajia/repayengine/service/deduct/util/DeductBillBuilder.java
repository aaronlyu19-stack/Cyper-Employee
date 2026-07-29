package cn.caijiajia.repayengine.service.deduct.util;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.resp.RepayTotalComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayTotalComponent;
import cn.caijiajia.repayengine.common.vo.DeductDetailInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.DeductBillStageOrderComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillComposeStorage;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2021/1/6
 */
@Slf4j
public class DeductBillBuilder {

    private static final RELog RE_LOG = RELog.of(log);

    private DeductBillBuilder() {
    }

    /**
     * 根据参数构建DeductBill
     */
    @Deprecated
    public static BaseDeductBill assembleDeductBillComposeStorage(DeductBillComposeStorage deductBillComposeStorage, BaseDeductBill baseDeductBill) {
        DeductBillDefinition deductBillDefinition = deductBillComposeStorage.getDeductBillDefinition();

        DeductBillExtInfo deductBillExtInfo = baseDeductBill.fetchExtInfo();
        deductBillExtInfo.setRepayChannel(deductBillDefinition.getRepayChannel());
        deductBillExtInfo.setBizCode(deductBillDefinition.getBizCode());
        deductBillExtInfo.setMultiShare(deductBillDefinition.getThreeSplitAccount());
        deductBillExtInfo.setPaymentDeductForFailed(deductBillDefinition.getPaymentDeductForFailed());
        deductBillExtInfo.setCanSplit(deductBillDefinition.getSplitAmountForPaymentLimit());
        deductBillExtInfo.setRepayStagePlanInfo(buildRepayComponent(Lists.newArrayList(deductBillComposeStorage.getStagePlanRepayComponentMap().values())));
        deductBillExtInfo.setComponentsEnumList(deductBillDefinition.getComponentsEnumList());
        if(PayType.ALIPAY_SDK == baseDeductBill.getPayType() || PayType.ALIPAY_API == baseDeductBill.getPayType()){
            deductBillExtInfo.setCanSplit(Boolean.FALSE);
        }
        baseDeductBill.setPayChannel(getPayChannelByPayType(baseDeductBill.getPayType(), deductBillExtInfo));

        return baseDeductBill;
    }

    public static BaseDeductBill assembleDcpDeductBillComposeStorage(DeductBillComposeStorage deductBillComposeStorage, BaseDeductBill baseDeductBill) {
        DeductBillDefinition deductBillDefinition = deductBillComposeStorage.getDeductBillDefinition();

        DeductBillExtInfo deductBillExtInfo = baseDeductBill.fetchExtInfo();
        deductBillExtInfo.setRepayChannel(deductBillDefinition.getRepayChannel());
        deductBillExtInfo.setBizCode(deductBillDefinition.getBizCode());
        deductBillExtInfo.setDdkBizCode(deductBillDefinition.getDdkBizCode());
        deductBillExtInfo.setMultiShare(deductBillDefinition.getThreeSplitAccount());
        deductBillExtInfo.setSplitProfitsType(deductBillDefinition.getSplitProfitsType());
        deductBillExtInfo.setSplitBizType(deductBillDefinition.getSplitBizType());
        deductBillExtInfo.setPaymentDeductForFailed(deductBillDefinition.getPaymentDeductForFailed());
        deductBillExtInfo.setRepayStagePlanInfo(buildRepayComponent(Lists.newArrayList(deductBillComposeStorage.getStagePlanRepayComponentMap().values())));
        deductBillExtInfo.setComponentsEnumList(deductBillDefinition.getComponentsEnumList());
        if(deductBillDefinition.getSplitAmountForPaymentLimit() != null){
            //如策略输出则以策略输出为准
            deductBillExtInfo.setCanSplit(deductBillDefinition.getSplitAmountForPaymentLimit());
        }
        if(deductBillDefinition.getBottomSplitAmountForPaymentLimit() != null){
            //如策略输出则以策略输出为准
            deductBillExtInfo.setBottomCanSplit(deductBillDefinition.getBottomSplitAmountForPaymentLimit());
        }
        if(PayType.ALIPAY_SDK == baseDeductBill.getPayType() || PayType.ALIPAY_API == baseDeductBill.getPayType()){
            deductBillExtInfo.setCanSplit(Boolean.FALSE);
        }
        baseDeductBill.setPayChannel(getPayChannelByPayType(baseDeductBill.getPayType(), deductBillExtInfo));

        return baseDeductBill;
    }

    /**
     * 根据参数构建DeductBill
     *
     * @param payToolItem 仅用于支付工具本身信息的获取，不应与单据信息过多关联
     */
    public static DeductBill buildDeductBill(DeductBillComposeStorage deductBillComposeStorage, BaseRepaymentBill repaymentBill, PayToolItem payToolItem) {
        DeductBillDefinition deductBillDefinition = deductBillComposeStorage.getDeductBillDefinition();
        int repayAmount = deductBillComposeStorage.getStagePlanRepayComponentMap().values().stream()
                .map(StagePlanRepayTotalComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .mapToInt(RepayTotalComponentInfo::getRepayAmount)
                .sum();

        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
        deductBillExtInfo.setRepayChannel(deductBillDefinition.getRepayChannel());
        deductBillExtInfo.setBizCode(deductBillDefinition.getBizCode());
        deductBillExtInfo.setMultiShare(deductBillDefinition.getThreeSplitAccount());
        deductBillExtInfo.setPaymentDeductForFailed(deductBillDefinition.getPaymentDeductForFailed());
        deductBillExtInfo.setSplitProfitsType(deductBillDefinition.getSplitProfitsType());
        deductBillExtInfo.setSplitBizType(deductBillDefinition.getSplitBizType());
        deductBillExtInfo.setCanSplit(deductBillDefinition.getSplitAmountForPaymentLimit());
        deductBillExtInfo.setBottomCanSplit(deductBillDefinition.getBottomSplitAmountForPaymentLimit());
        deductBillExtInfo.setRepayStagePlanInfo(buildRepayComponent(Lists.newArrayList(deductBillComposeStorage.getStagePlanRepayComponentMap().values())));
        deductBillExtInfo.setComponentsEnumList(deductBillDefinition.getComponentsEnumList());
        deductBillExtInfo.setNeedFundCheckDeduct(deductBillDefinition.getNeedFundCheckDeduct());
        deductBillExtInfo.setDdkBizCode(deductBillDefinition.getDdkBizCode());
        deductBillExtInfo.setLoanSubject(CommonConst.LOAN_SUBJECT_DEFAULT);

        DeductBill deductBill = DeductBill.builder()
                .uid(repaymentBill.getUid())
                .deductBillNo(getDeductBillNoByPayType(payToolItem))
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .deductStatus(DeductStatus.INIT)
                .deductBillType(deductBillDefinition.getDeductBillType() == null ? DeductBillType.NORMAL : deductBillDefinition.getDeductBillType())
                .assetBank(repaymentBill.getAssetBank())
                .payChannel(getPayChannelByPayType(payToolItem.getPayType(), deductBillExtInfo))
                .realDeductAmount(0)
                .deductAmount(repayAmount)
                .payType(payToolItem.getPayType())
                .payInstrumentNo(payToolItem.getPayNo())
                .deductSeqNo(deductBillDefinition.getDeductSeqNo())
                .extInfo(deductBillExtInfo)
                .build();

        deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
        return deductBill;
    }



    /**
     * 根据参数构建DeductBill
     *
     * @param payToolItem 仅用于支付工具本身信息的获取，不应与单据信息过多关联
     */
    public static DeductBill buildDeductBill(DeductStrategyOutputBo deductStrategyOutputBo, BaseRepaymentBill repaymentBill, PayToolItem payToolItem,List<StagePlanRepayComponent> stagePlanRepayComponentList) {

        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
        deductBillExtInfo.setBizCode(deductStrategyOutputBo.getDeductBizCode());
        deductBillExtInfo.setMultiShare(deductStrategyOutputBo.getIsThreeSplitAccount());
        deductBillExtInfo.setPaymentDeductForFailed(deductStrategyOutputBo.getIsPaymentDeductForFailed());
        deductBillExtInfo.setSplitProfitsType(deductStrategyOutputBo.getSplitProfitsType());
        deductBillExtInfo.setSplitBizType(deductStrategyOutputBo.getSplitBizType());
        deductBillExtInfo.setCanSplit(deductStrategyOutputBo.getCanSplit());
        deductBillExtInfo.setBottomCanSplit(deductStrategyOutputBo.getCanSplit());
        deductBillExtInfo.setRepayStagePlanInfo(buildRepayPlanComponent(stagePlanRepayComponentList));
        deductBillExtInfo.setDeductAmtType(deductStrategyOutputBo.getDeductAmtType());
        deductBillExtInfo.setNeedFundCheckDeduct(deductStrategyOutputBo.getNeedFundCheckDeduct());
        deductBillExtInfo.setDdkBizCode(deductStrategyOutputBo.getDdkBizCode());
        deductBillExtInfo.setRepayChannel(deductStrategyOutputBo.getDeductChannel());
        deductBillExtInfo.setBankSerial(deductStrategyOutputBo.getBankSerial());
        deductBillExtInfo.setChargeUpChannel(deductStrategyOutputBo.getChargeUpChannel());
        deductBillExtInfo.setChargeUpChannelType(deductStrategyOutputBo.getChargeUpChannelType());

        DeductBill deductBill = DeductBill.builder()
                .uid(repaymentBill.getUid())
                .deductBillNo(StringUtils.isNotBlank(deductStrategyOutputBo.getDeductSerial()) ? deductStrategyOutputBo.getDeductSerial() : calDeductBillNoByPayType(payToolItem))
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .deductStatus(DeductStatus.INIT)
                .deductBillType(DeductBillType.NORMAL)
                .assetBank(repaymentBill.getAssetBank())
                .payChannel(getPayChannelByPayType(payToolItem.getPayType(), deductBillExtInfo))
                .realDeductAmount(0)
                .deductAmount(deductStrategyOutputBo.getDeductAmount())
                .payType(payToolItem.getPayType())
                .payInstrumentNo(StringUtils.isNotBlank(payToolItem.getPayNo()) ? payToolItem.getPayNo() : payToolItem.getPayInstrumentNo())
                .deductSeqNo(deductStrategyOutputBo.getDeductSeqNo())
                .extInfo(deductBillExtInfo)
                .build();

        deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
        return deductBill;
    }


    private static List<DeductBillStageOrderComponent> buildRepayPlanComponent(List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        Map<String, List<StagePlanRepayComponent>> map = stagePlanRepayComponentList.stream()
                .filter(item -> StringUtils.isNotBlank(item.getStageOrderNo()))
                .collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo, Collectors.toList()));
        List<DeductBillStageOrderComponent> deductBillStageOrderComponentList = Lists.newArrayList();
        map.forEach((orderNo,repayComponentList) -> {
            deductBillStageOrderComponentList.add(DeductBillStageOrderComponent.builder()
                    .stageOrderNo(orderNo)
                    .stagePlanList(repayComponentList.stream().map(DeductBillBuilder::buildRepayPlanInfo).collect(Collectors.toList()))
                    .build());
        });
        return deductBillStageOrderComponentList;
    }

    private static DeductBillStageOrderComponent.StagePlanInfo buildRepayPlanInfo(StagePlanRepayComponent component) {
        return DeductBillStageOrderComponent.StagePlanInfo.builder()
                .stagePlanNo(component.getStagePlanNo())
                .stageNo(component.getStageNo())
                .build();
    }

    private static List<DeductBillStageOrderComponent> buildRepayComponent(List<StagePlanRepayTotalComponent> stagePlanRepayComponentList) {
        Map<String, List<StagePlanRepayTotalComponent>> map = stagePlanRepayComponentList.stream()
                .filter(item -> StringUtils.isNotBlank(item.getStageOrderNo()))
                .collect(Collectors.groupingBy(StagePlanRepayTotalComponent::getStageOrderNo, Collectors.toList()));
        List<DeductBillStageOrderComponent> deductBillStageOrderComponentList = Lists.newArrayList();
        map.forEach((stageOrderNo, stagePlanRepayComponentListByStageOrderNo) ->
                deductBillStageOrderComponentList.add(DeductBillStageOrderComponent.builder()
                        .stageOrderNo(stageOrderNo)
                        .stagePlanList(stagePlanRepayComponentListByStageOrderNo.stream().map(DeductBillBuilder::buildStagePlanInfo).collect(Collectors.toList()))
                        .build()));
        return deductBillStageOrderComponentList;
    }

    private static DeductBillStageOrderComponent.StagePlanInfo buildStagePlanInfo(StagePlanRepayTotalComponent stagePlanRepayComponentByStageOrderNo) {
        return DeductBillStageOrderComponent.StagePlanInfo.builder()
                .stagePlanNo(stagePlanRepayComponentByStageOrderNo.getStagePlanNo())
                .stageNo(stagePlanRepayComponentByStageOrderNo.getStageNo())
                .componentInfoList(stagePlanRepayComponentByStageOrderNo.getRepayComponentInfoList().stream()
                        .filter(item -> item.getComponentsEnum() != null && item.getComponentsEnum().getLevel() == 0)//过滤掉子成分
                        .map(DeductBillBuilder::buildComponentInfo).collect(Collectors.toList()))
                .build();
    }

    private static DeductBillStageOrderComponent.ComponentInfo buildComponentInfo(RepayTotalComponentInfo repayComponentInfo) {
        return DeductBillStageOrderComponent.ComponentInfo.builder()
                .componentsEnum(ComponentsEnum.valueOf(repayComponentInfo.getComponentsEnum().name()))
                .amount(repayComponentInfo.getRepayAmount())
                .build();
    }

    private static String getDeductBillNoByPayType(PayToolItem payToolItem) {
        switch (payToolItem.getPayType()) {
            case WECHAT_PAY:
            case AO_OFFLINE_PAY:
            case ZHONGYUAN_PAY:
            case HAIER_PAY:
            case MEITUAN_PAY:
            case ZA_PAY:
            case XYXJ_PAY:
            case XWBANK_PAY:
            case FMFR_PAY:
                return payToolItem.getPayInstrumentNo();
            default:
                return IDUtils.genUUID();
        }
    }

    public static PayChannel getPayChannelByPayType(PayType payType, DeductBillExtInfo deductBillExtInfo) {
        switch (payType) {
            case DEBIT_CARD:
            case ZHONGYUAN_PAY:
            case MEITUAN_PAY:
            case HAIER_PAY:
            case ZA_PAY:
            case XYXJ_PAY:
            case XWBANK_PAY:
            case FMFR_PAY:
                return convertToPayChannel(deductBillExtInfo.getRepayChannel());
            case WECHAT_PAY:
            case AO_OFFLINE_PAY:
            case ALIPAY_SDK:
            case ALIPAY_API:
            case OVER_PAY:
                return PayChannel.PAYMENT;
            default:
                throw REExceptionUtils.newClientException(ErrorCode.REPAY_METHOD_NOT_FOUND, payType);
        }
    }

    private static PayChannel convertToPayChannel(String repayChannel) {
        if (PayChannel.PAYMENT.name().equals(repayChannel)) {
            return PayChannel.PAYMENT;
        }
        if (PayChannel.GUARANTEE.name().equals(repayChannel)) {
            return PayChannel.GUARANTEE;
        }
        if (PayChannel.PARTNER.name().equals(repayChannel)) {
            return PayChannel.PARTNER;
        }
        if (PayChannel.SYSTEM.name().equals(repayChannel)) {
            return PayChannel.SYSTEM;
        }
        return PayChannel.DOCKING;
    }

    /**
     * 根据参数构建DeductBill
     *
     * @param payToolItem 仅用于支付工具本身信息的获取，不应与单据信息过多关联
     */
    public static DeductBill buildDeductBillV4(DeductBillComposeStorage deductBillComposeStorage, BaseRepaymentBill repaymentBill, PayToolItem payToolItem) {
        DeductBillDefinition deductBillDefinition = deductBillComposeStorage.getDeductBillDefinition();
        int repayAmount = deductBillComposeStorage.getStagePlanRepayComponentMap().values().stream()
                .map(StagePlanRepayTotalComponent::getRepayComponentInfoList)
                .flatMap(Collection::stream)
                .mapToInt(RepayTotalComponentInfo::getRepayAmount)
                .sum();

        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
        deductBillExtInfo.setRepayChannel(deductBillDefinition.getRepayChannel());
        deductBillExtInfo.setBizCode(deductBillDefinition.getBizCode());
        deductBillExtInfo.setMultiShare(deductBillDefinition.getThreeSplitAccount());
        deductBillExtInfo.setPaymentDeductForFailed(deductBillDefinition.getPaymentDeductForFailed());
        deductBillExtInfo.setSplitProfitsType(deductBillDefinition.getSplitProfitsType());
        deductBillExtInfo.setCanSplit(deductBillDefinition.getSplitAmountForPaymentLimit());
        deductBillExtInfo.setBottomCanSplit(deductBillDefinition.getBottomSplitAmountForPaymentLimit());
        deductBillExtInfo.setRepayStagePlanInfo(buildRepayComponentV4(Lists.newArrayList(deductBillComposeStorage.getStagePlanRepayComponentMap().values())));
        deductBillExtInfo.setComponentsEnumList(deductBillDefinition.getComponentsEnumList());
        deductBillExtInfo.setNeedFundCheckDeduct(deductBillDefinition.getNeedFundCheckDeduct());
        deductBillExtInfo.setDdkBizCode(deductBillDefinition.getDdkBizCode());

        DeductBill deductBill = DeductBill.builder()
                .uid(repaymentBill.getUid())
                .deductBillNo(calDeductBillNoByPayType(payToolItem))
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .deductStatus(DeductStatus.INIT)
                .deductBillType(deductBillDefinition.getDeductBillType() == null ? DeductBillType.NORMAL : deductBillDefinition.getDeductBillType())
                .assetBank(repaymentBill.getAssetBank())
                .payChannel(getPayChannelByPayType(payToolItem.getPayType(), deductBillExtInfo))
                .realDeductAmount(0)
                .deductAmount(repayAmount)
                .payType(payToolItem.getPayType())
                .payInstrumentNo(payToolItem.getPayNo())
                .deductSeqNo(deductBillDefinition.getDeductSeqNo())
                .extInfo(deductBillExtInfo)
                .build();

        deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
        return deductBill;
    }

    private static List<DeductBillStageOrderComponent> buildRepayComponentV4(List<StagePlanRepayTotalComponent> stagePlanRepayComponentList) {
        Map<String, List<StagePlanRepayTotalComponent>> map = stagePlanRepayComponentList.stream()
                .filter(item -> StringUtils.isNotBlank(item.getStageOrderNo()))
                .collect(Collectors.groupingBy(StagePlanRepayTotalComponent::getStageOrderNo, Collectors.toList()));
        List<DeductBillStageOrderComponent> deductBillStageOrderComponentList = Lists.newArrayList();
        map.forEach((stageOrderNo, stagePlanRepayComponentListByStageOrderNo) ->
                deductBillStageOrderComponentList.add(DeductBillStageOrderComponent.builder()
                        .stageOrderNo(stageOrderNo)
                        .stagePlanList(stagePlanRepayComponentListByStageOrderNo.stream().map(DeductBillBuilder::buildStagePlanInfoV4).collect(Collectors.toList()))
                        .build()));
        return deductBillStageOrderComponentList;
    }

    private static DeductBillStageOrderComponent.StagePlanInfo buildStagePlanInfoV4(StagePlanRepayTotalComponent stagePlanRepayComponentByStageOrderNo) {
        return DeductBillStageOrderComponent.StagePlanInfo.builder()
                .stagePlanNo(stagePlanRepayComponentByStageOrderNo.getStagePlanNo())
                .stageNo(stagePlanRepayComponentByStageOrderNo.getStageNo())
                .componentInfoList(stagePlanRepayComponentByStageOrderNo.getRepayComponentInfoList().stream()
                        .filter(item -> item.getComponentsEnum() != null && item.getComponentsEnum().getLevel() == 0)//过滤掉子成分
                        .map(DeductBillBuilder::buildComponentInfo).collect(Collectors.toList()))
                .build();
    }

    private static String calDeductBillNoByPayType(PayToolItem payToolItem) {
        switch (payToolItem.getPayType()) {
            case AO_OFFLINE_PAY:
            case ZHONGYUAN_PAY:
            case HAIER_PAY:
            case MEITUAN_PAY:
            case ZA_PAY:
            case XYXJ_PAY:
            case XWBANK_PAY:
            case FMFR_PAY:
                return payToolItem.getPayInstrumentNo();
            default:
                return IDUtils.genUUID();
        }
    }


    /**
     * 根据参数构建指定的DeductBill
     * @param deductDetailInfo 扣款信息
     * @param repaymentBill 还款单
     * @param payToolItem 支付方式
     * @param stageOrderRepayComponentList 订单明细
     * @return
     */
    public static DeductBill buildSpecifyDeductBill(DeductDetailInfo deductDetailInfo, BaseRepaymentBill repaymentBill,PayToolItem payToolItem,List<RepayTrialV3Resp.StagePlanRepayComponent> stageOrderRepayComponentList) {

        List<DeductBillStageOrderComponent> deductBillStageOrderComponents = Lists.newArrayList();
        stageOrderRepayComponentList.stream().collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getStageOrderNo, Collectors.toList()))
                .forEach((orderNo,stagePlanList) -> {
                    deductBillStageOrderComponents.add(DeductBillStageOrderComponent.builder()
                            .stageOrderNo(orderNo)
                            .stagePlanList(stagePlanList.stream().map(DeductBillBuilder::buildStagePlan).collect(Collectors.toList()))
                            .build());
                });

        DeductBillExtInfo deductBillExtInfo = DeductBillExtInfo.deepClone(repaymentBill.fetchExtInfo());
        deductBillExtInfo.setRepayChannel(PayChannel.PAYMENT.name());
        deductBillExtInfo.setRepayStagePlanInfo(deductBillStageOrderComponents);
        deductBillExtInfo.setComponentsEnumList(Lists.newArrayList(ComponentInfoEnum.AMOUNT));
        deductBillExtInfo.setBankSerial(deductDetailInfo.getBankSerial());
        deductBillExtInfo.setChargeUpChannel(deductDetailInfo.getChargeUpChannel());
        deductBillExtInfo.setChargeUpChannelType(deductDetailInfo.getChargeUpChannelType());

        if(StringUtils.isBlank(deductBillExtInfo.getLoanSubject())){
            deductBillExtInfo.setLoanSubject(CommonConst.LOAN_SUBJECT_DEFAULT);
        }

        DeductBill deductBill = DeductBill.builder()
                .uid(repaymentBill.getUid())
                .deductBillNo(deductDetailInfo.getDeductSerial())
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .deductStatus(DeductStatus.INIT)
                .deductBillType(DeductBillType.NORMAL)
                .assetBank(repaymentBill.getAssetBank())
                .payChannel(PayChannel.PAYMENT)
                .realDeductAmount(0)
                .deductAmount(deductDetailInfo.getDeductAmount())
                .payType(payToolItem.getPayType())
                .payInstrumentNo(payToolItem.getPayNo())
                .deductSeqNo(deductDetailInfo.getDeductSeqNo())
                .extInfo(deductBillExtInfo)
                .build();

        deductBill.setIncomeSerialNo(deductBill.getDeductBillNo());
        return deductBill;
    }

    private static DeductBillStageOrderComponent.StagePlanInfo buildStagePlan(RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent) {
        return DeductBillStageOrderComponent.StagePlanInfo.builder().stagePlanNo(stagePlanRepayComponent.getStagePlanNo()).stageNo(stagePlanRepayComponent.getStageNo()).build();
    }
}
