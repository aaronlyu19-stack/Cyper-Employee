package cn.caijiajia.loancore.component.mapper;


import cn.caijiajia.loancore.common.bean.LoanLogExtInfo;
import cn.caijiajia.loancore.common.type.*;
import cn.caijiajia.loancore.common.util.DateUtil;
import cn.caijiajia.loancore.component.bo.common.SelfStageExtraContent;
import cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO;
import cn.caijiajia.loancore.component.gateway.standingbook.ExtraPlanData;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.standingbook.common.req.SelfStageOrder;
import cn.caijiajia.standingbook.common.req.tradecode.TradeCodeReqWrap;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mapper(builder = @Builder(disableBuilder = true), componentModel = "spring",
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = DateBeanMapper.class)
public abstract class StandingBookMapper {
    @Mappings({
            @Mapping(target = "product", source = "loanCodeDO.productCd"),
            @Mapping(target = "uid", source = "loanCodeDO.uid"),
            @Mapping(target = "assetId", source = "loanCodeDO.assetId"),
            @Mapping(target = "channel", source = "loanCodeDO.channel"),
            @Mapping(target = "tradeCodeId", source = "loanCodeDO.loanCodeId"),
            @Mapping(target = "orderNo", source = "loanCodeDO.billNo"),
            @Mapping(target = "stage", source = "loanCodeDO.termNo"),
            @Mapping(target = "tradeCode", source = "loanCodeDO.loanCode"),
            @Mapping(target = "tradeCodeName", source = "loanCodeDO.loanCodeName"),
            @Mapping(target = "tradeAt", source = "loanCodeDO.tradeDate"),
            @Mapping(target = "handleAt", source = "loanCodeDO.incomeDate"),
            @Mapping(target = "extraInfo", expression = "java(convertLoanCodeExtraInfo(java.util.Objects.isNull(loanCodeDO.getExtraInfo()) ? null : com.alibaba.fastjson.JSONObject.parseObject(loanCodeDO.getExtraInfo(),cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO.class),loanCodeDO))"),
            @Mapping(target = "billed", source = "loanCodeDO.outAccountStatus"),
            @Mapping(target = "totalStage", source = "loan.loanTerm"),
            @Mapping(target = "bank", expression = "java(loan == null ? null : (cn.caijiajia.loancore.common.type.LoanTypeEnum.JOINT_LOAN_SUB.name().equals(loanCodeDO.getLoanType()) ? subLoanDO.getBank() : loan.getBank()))"),
            @Mapping(target = "termExceedStatus", source = "loanCodeDO.billCutDayExceedStatus"),
            @Mapping(target = "existGuarantee", expression = "java(loan == null ? null :(cn.caijiajia.loancore.common.type.GuaranteeType.UNSECURED.equals(loan.getGuarType()) ? cn.caijiajia.loancore.common.type.Indicator.N.name() : cn.caijiajia.loancore.common.type.Indicator.Y.name()))"),
            @Mapping(target = "guaranteeModel", source = "loan.guarType"),
            @Mapping(target = "guaranteeCompanyCode", source = "loan.guarPartnerCd"),
            @Mapping(target = "preBillCutDayExceedStatus", expression = "java(loanCodeDO.getExtraInfo() != null ? com.alibaba.fastjson.JSONObject.parseObject(loanCodeDO.getExtraInfo(),cn.caijiajia.loancore.component.bo.loancode.LoanCodeExtraInfoBO.class).getPreCutDayOverdueStage() : null)")
    })
    public abstract TradeCodeReqWrap.TradeCodeReq convertTradeCodeReq(LoanCodeDO loanCodeDO, LoanDO loan,SubLoanDO subLoanDO);

    @Mapping(target = "workOrderType", ignore = true)
    @Mapping(target = "deductSuccessTime", ignore = true)
    @Mapping(target = "deductShareAmount", ignore = true)
    @Mapping(target = "deductAmount", ignore = true)
    @Mapping(target = "loanType", source = "loanCodeDO.loanType")
    public abstract TradeCodeReqWrap.TradeCodeReq.ExtraInfo convertLoanCodeExtraInfo(LoanCodeExtraInfoBO extraInfoBO,LoanCodeDO loanCodeDO);


    @Mapping(target = "totalStage", source = "loanLog.initTerm")
    @Mapping(target = "product", source = "loanLog.productCd")
    @Mapping(target = "uid", source = "loanLog.uid")
    @Mapping(target = "bank", source = "loanLog.bank")
    @Mapping(target = "principal", source = "loanLog.loanPrin")
    @Mapping(target = "preRepaymentStatus", expression = "java(getLoanStatus(loanLog.getPreLoanStatus()))")
    @Mapping(target = "preCutDayExceedStatus", source = "loanLog.preCutdayExceedStatus")
    @Mapping(target = "postRepaymentStatus", expression = "java(getLoanStatus(loanLog.getPostLoanStatus()))")
    @Mapping(target = "postCutDayExceedStatus", source = "loanLog.postCutdayExceedStatus")
    @Mapping(target = "orderNo", source = "loanLog.billNo")
    @Mapping(target = "orderFeeRate", source = "loanLog.intRate")
    @Mapping(target = "occurrTime", source = "loanLog.createdAt")
    @Mapping(target = "lendDate", source = "loanLog.lendingDate")
    @Mapping(target = "extraContent", expression = "java(getExtraContent(loanLog,loanDO))")
    @Mapping(target = "earlyPayOff", expression = "java(getEarlyPayOff(loanLog,loanLogs))")
    @Mapping(target = "stagePlans", expression = "java(convertSelfStagePlanDataList(loanLogs))")
    @Mapping(target = "assetType", ignore = true)
    public abstract SelfStageOrder convertSelfStageOrder(LoanLogDO loanLog, List<TermLogDO> loanLogs,LoanDO loanDO);

    public List<SelfStageOrder> convertSelfStageOrderList(List<LoanLogDO> loanLogs, Map<String, List<TermLogDO>> termLogMap,Map<String,LoanDO> loanDOMap) {
        if (CollectionUtils.isEmpty(loanLogs)) {
            return null;
        }
        return loanLogs.stream()
                .map(loanLogDO -> convertSelfStageOrder(loanLogDO, termLogMap.get(loanLogDO.getLogUnionId()), loanDOMap.get(loanLogDO.getBillNo())))
                .collect(Collectors.toList());

    }

    @Mapping(target = "eventId", source = "subLoanLogDO.eventId")
    @Mapping(target = "adjustType", source = "subLoanLogDO.adjustType")
    @Mapping(target = "bank", source = "subLoanLogDO.bank")
    @Mapping(target = "uid", source = "subLoanLogDO.uid")
    @Mapping(target = "totalStage", source = "subLoanDO.loanTerm")
    @Mapping(target = "product", source = "loanLog.productCd")
    @Mapping(target = "principal", source = "subLoanDO.loanPrin")
    @Mapping(target = "preRepaymentStatus", expression = "java(getLoanStatus(subLoanLogDO.getPreLoanStatus()))")
    @Mapping(target = "preCutDayExceedStatus", source = "loanLog.preCutdayExceedStatus")
    @Mapping(target = "postRepaymentStatus", expression = "java(getLoanStatus(subLoanLogDO.getPostLoanStatus()))")
    @Mapping(target = "postCutDayExceedStatus", source = "loanLog.postCutdayExceedStatus")
    @Mapping(target = "orderNo", source = "subLoanLogDO.billNo")
    @Mapping(target = "orderFeeRate", source = "loanLog.intRate")
    @Mapping(target = "occurrTime", source = "subLoanLogDO.createdAt")
    @Mapping(target = "lendDate", source = "loanLog.lendingDate")
    @Mapping(target = "extraContent", expression = "java(getExtraContent(subLoanLogDO,loanLog))")
    @Mapping(target = "earlyPayOff", expression = "java(getEarlyPayOff(loanLog,mainTermLogs))")
    @Mapping(target = "stagePlans", expression = "java(convertSelfStagePlanDataList(subTermLogs,subLoanDO,mainTermLogs))")
    @Mapping(target = "assetType", ignore = true)
    public abstract SelfStageOrder convertSelfStageOrder(SubLoanLogDO subLoanLogDO, List<SubTermLogDO> subTermLogs,
                                                         LoanLogDO loanLog,SubLoanDO subLoanDO,List<TermLogDO> mainTermLogs);

    /**
     * 批量转换
     *
     * @param subLoanLogDOS 子借据日志
     * @param subTermLogMap 子期供日志
     * @param loanLogs 主借据日志
     * @param subLoanMap 子借据
     * @param mainTermLogMap 主期供日志
     * @return SelfStageOrder列表
     */
    public List<SelfStageOrder> convertSelfStageOrderList(List<SubLoanLogDO> subLoanLogDOS,Map<String, List<SubTermLogDO>> subTermLogMap,
                                                          Map<String, LoanLogDO> loanLogs,Map<String, SubLoanDO> subLoanMap,
                                                          Map<String,List<TermLogDO>> mainTermLogMap) {
        if (CollectionUtils.isEmpty(subLoanLogDOS)) {
            return null;
        }
        return subLoanLogDOS.stream()
                .map(subLoanLogDO -> {
                            SubLoanDO subLoanDO = subLoanMap.get(subLoanLogDO.getBillNo());
                            List<TermLogDO> mainTermLogDos = mainTermLogMap.get(getLoanLogMapKey(subLoanDO.getMainBillNo(), subLoanLogDO.getAdjustId()));
                            return convertSelfStageOrder(subLoanLogDO, subTermLogMap.get(subLoanLogDO.getLogUnionId()),
                            loanLogs.get(getLoanLogMapKey(subLoanDO.getMainBillNo(), subLoanLogDO.getAdjustId())),subLoanDO,mainTermLogDos);
                }
                ).collect(Collectors.toList());
    }


    public abstract List<SelfStageOrder.SelfStagePlanData> convertSelfStagePlanDataList(List<TermLogDO> termLogDOs);

    @Mapping(target = "preRebatedWarrantyFee", ignore = true)
    @Mapping(target = "preUnpaidGuarFeeOut", ignore = true)
    @Mapping(target = "preUnpaidGuarFeeIn", ignore = true)
    @Mapping(target = "preSchdTotalGuarFeeOut", ignore = true)
    @Mapping(target = "preSchdTotalGuarFeeIn", ignore = true)
    @Mapping(target = "preMerchantFee", ignore = true)
    @Mapping(target = "preLeftMerchantFee", ignore = true)
    @Mapping(target = "preCoupGuarFeeOut", ignore = true)
    @Mapping(target = "preCoupGuarFeeIn", ignore = true)
    @Mapping(target = "postUnpaidGuarFeeOut", ignore = true)
    @Mapping(target = "postUnpaidGuarFeeIn", ignore = true)
    @Mapping(target = "postSchdTotalGuarFeeOut", ignore = true)
    @Mapping(target = "postSchdTotalGuarFeeIn", ignore = true)
    @Mapping(target = "postMerchantFee", ignore = true)
    @Mapping(target = "postLeftMerchantFee", ignore = true)
    @Mapping(target = "postCoupGuarFeeOut", ignore = true)
    @Mapping(target = "postCoupGuarFeeIn", ignore = true)
    @Mapping(target = "originWarrantyFee", ignore = true)
    @Mapping(target = "originPrincipal", ignore = true)
    @Mapping(target = "originPrepaymentFee", ignore = true)
    @Mapping(target = "originLateFee", ignore = true)
    @Mapping(target = "originInterest", ignore = true)
    @Mapping(target = "originFee", ignore = true)
    @Mapping(target = "origSchdGuarFeeOut", ignore = true)
    @Mapping(target = "origSchdGuarFeeIn", ignore = true)
    @Mapping(target = "originCompoundInterest", ignore = true)
    @Mapping(target = "couponAdjustWarrantyFee", ignore = true)
    @Mapping(target = "couponAdjustPrincipal", ignore = true)
    @Mapping(target = "couponAdjustPrepaymentFee", ignore = true)
    @Mapping(target = "couponAdjustLateFee", ignore = true)
    @Mapping(target = "couponAdjustInterest", ignore = true)
    @Mapping(target = "couponAdjustFee", ignore = true)
    @Mapping(target = "couponAdjustCompoundInterest", ignore = true)
    @Mapping(target = "coupGuarFeeOutAdj", ignore = true)
    @Mapping(target = "coupGuarFeeInAdj", ignore = true)
    @Mapping(target = "adjustWarrantyFee", ignore = true)
    @Mapping(target = "adjustRebatedWarrantyFee", ignore = true)
    @Mapping(target = "adjustRebatedPrincipal", ignore = true)
    @Mapping(target = "adjustRebatedPreFee", ignore = true)
    @Mapping(target = "adjustRebatedInterest", ignore = true)
    @Mapping(target = "adjustRebatedAmt", ignore = true)
    @Mapping(target = "adjustRebateWarrantyFee", ignore = true)
    @Mapping(target = "adjustRebatePrincipal", ignore = true)
    @Mapping(target = "adjustRebatePreFee", ignore = true)
    @Mapping(target = "adjustRebateInterest", ignore = true)
    @Mapping(target = "adjustRebateAmt", ignore = true)
    @Mapping(target = "adjustPrincipal", ignore = true)
    @Mapping(target = "adjustPrepaymentFee", ignore = true)
    @Mapping(target = "adjustMerchantFee", ignore = true)
    @Mapping(target = "adjustLeftWarrantyFee", ignore = true)
    @Mapping(target = "adjustLeftPrincipal", ignore = true)
    @Mapping(target = "adjustLeftPrepaymentFee", ignore = true)
    @Mapping(target = "adjustLeftMerchantFee", ignore = true)
    @Mapping(target = "adjustLeftLateFee", ignore = true)
    @Mapping(target = "adjustLeftInterest", ignore = true)
    @Mapping(target = "adjustLeftFee", ignore = true)
    @Mapping(target = "adjustLeftCompoundInterest", ignore = true)
    @Mapping(target = "adjustLateFee", ignore = true)
    @Mapping(target = "adjustInterest", ignore = true)
    @Mapping(target = "adjustFee", ignore = true)
    @Mapping(target = "adjustCompoundInterest", ignore = true)
    @Mapping(target = "unpaidGuarFeeOutAdj", ignore = true)
    @Mapping(target = "unpaidGuarFeeInAdj", ignore = true)
    @Mapping(target = "schdTotalGuarFeeOutAdj", ignore = true)
    @Mapping(target = "schdTotalGuarFeeInAdj", ignore = true)
    @Mapping(target = "stage", source = "termNo")
    @Mapping(target = "selfStagePlanNo", source = "termId")
    @Mapping(target = "repaymentDate", source = "pmtDueDate")
    @Mapping(target = "refundWarrantyFee", source = "refundGuarFeeAdjust")
    @Mapping(target = "refundPrincipal", source = "refundPrinAdjust")
    @Mapping(target = "refundLateFee", source = "refundLateFeeAdjust")
    @Mapping(target = "refundInterest", source = "refundPenAdjust")
    @Mapping(target = "refundFee", source = "refundIntAdjust")
    @Mapping(target = "preWarrantyFee", source = "preSchdTotalGuarFee")
    @Mapping(target = "preRepaymentStatus", expression = "java(getRepayStatus(term.getPreTermStatus()))")
    @Mapping(target = "preRebatedPrincipal", source = "preRebatedPrin")
    @Mapping(target = "preRebatedInterest", source = "preRebatedInt")
    @Mapping(target = "preRebateWarrantyFee", source = "preSchdTotalRebateGuarFee")
    @Mapping(target = "preRebatePrincipal", source = "preSchdTotalRebatePrin")
    @Mapping(target = "preRebatePreFee", source = "preSchdTotalRebatePreFee")
    @Mapping(target = "preRebateInterest", source = "preSchdTotalRebateInt")
    @Mapping(target = "preRebateAmt", source = "preSchdTotalRebateAmt")
    @Mapping(target = "prePrincipal", source = "preSchdTotalPrin")
    @Mapping(target = "prePrepaymentFee", source = "preSchdTotalPreFee")
    @Mapping(target = "preLeftWarrantyFee", source = "preUnpaidGuarFee")
    @Mapping(target = "preLeftPrincipal", source = "preUnpaidPrin")
    @Mapping(target = "preLeftPrepaymentFee", source = "preUnpaidPreFee")
    @Mapping(target = "preLeftLateFee", source = "preUnpaidLateFee")
    @Mapping(target = "preLeftInterest", source = "preUnpaidPen")
    @Mapping(target = "preLeftFee", source = "preUnpaidInt")
    @Mapping(target = "preLeftCompoundInterest", source = "preUnpaidComp")
    @Mapping(target = "preLateFee", source = "preSchdTotalLateFee")
    @Mapping(target = "preInterest", source = "preSchdTotalPen")
    @Mapping(target = "preFee", source = "preSchdTotalInt")
    @Mapping(target = "preCouponWarrantyFee", source = "preCoupGuarFee")
    @Mapping(target = "preCouponPrincipal", source = "preCoupPrin")
    @Mapping(target = "preCouponPrepaymentFee", source = "preCoupPreFee")
    @Mapping(target = "preCouponLateFee", source = "preCoupLateFee")
    @Mapping(target = "preCouponInterest", source = "preCoupPen")
    @Mapping(target = "preCouponFee", source = "preCoupInt")
    @Mapping(target = "preCouponCompoundInterest", source = "preCoupComp")
    @Mapping(target = "preCompoundInterest", source = "preSchdTotalComp")
    @Mapping(target = "postCompensateStatus", source = "postTermCompensatory")
    @Mapping(target = "preCompensateStatus", source = "preTermCompensatory")
    @Mapping(target = "postWarrantyFee", source = "postSchdTotalGuarFee")
    @Mapping(target = "postRepaymentStatus", expression = "java(getRepayStatus(term.getPostTermStatus()))")
    @Mapping(target = "postRebatedWarrantyFee", source = "postRebatedGuarFee")
    @Mapping(target = "postRebatedPrincipal", source = "postRebatedPrin")
    @Mapping(target = "postRebatedInterest", source = "postRebatedInt")
    @Mapping(target = "postRebateWarrantyFee", source = "postSchdTotalRebateGuarFee")
    @Mapping(target = "postRebatePrincipal", source = "postSchdTotalRebatePrin")
    @Mapping(target = "postRebatePreFee", source = "postSchdTotalRebatePreFee")
    @Mapping(target = "postRebateInterest", source = "postSchdTotalRebateInt")
    @Mapping(target = "postRebateAmt", source = "postSchdTotalRebateAmt")
    @Mapping(target = "postPrincipal", source = "postSchdTotalPrin")
    @Mapping(target = "postPrepaymentFee", source = "postSchdTotalPreFee")
    @Mapping(target = "postLeftWarrantyFee", source = "postUnpaidGuarFee")
    @Mapping(target = "postLeftPrincipal", source = "postUnpaidPrin")
    @Mapping(target = "postLeftPrepaymentFee", source = "postUnpaidPreFee")
    @Mapping(target = "postLeftLateFee", source = "postUnpaidLateFee")
    @Mapping(target = "postLeftInterest", source = "postUnpaidPen")
    @Mapping(target = "postLeftFee", source = "postUnpaidInt")
    @Mapping(target = "postLeftCompoundInterest", source = "postUnpaidComp")
    @Mapping(target = "postLateFee", source = "postSchdTotalLateFee")
    @Mapping(target = "postInterest", source = "postSchdTotalPen")
    @Mapping(target = "postFee", source = "postSchdTotalInt")
    @Mapping(target = "postCouponWarrantyFee", source = "postCoupGuarFee")
    @Mapping(target = "postCouponPrincipal", source = "postCoupPrin")
    @Mapping(target = "postCouponPrepaymentFee", source = "postCoupPreFee")
    @Mapping(target = "postCouponLateFee", source = "postCoupLateFee")
    @Mapping(target = "postCouponInterest", source = "postCoupPen")
    @Mapping(target = "postCouponFee", source = "postCoupInt")
    @Mapping(target = "postCouponCompoundInterest", source = "postCoupComp")
    @Mapping(target = "postCompoundInterest", source = "postSchdTotalComp")
    @Mapping(target = "overPaymentPrincipal", source = "refundDepBalAdjust")
    @Mapping(target = "extraContent", expression = "java(extraPlanData(term))")
    @Mapping(target = "billed", expression = "java(term.getPostTermOutAccount() == null ? cn.caijiajia.loancore.common.type.Indicator.N.name() : term.getPostTermOutAccount().name())")
    @Mapping(target = "ownedOrg", source = "postOwnedOrg")
    public abstract SelfStageOrder.SelfStagePlanData convertSelfStagePlanData(TermLogDO term);



    @Mapping(target = "preUnpaidGuarFeeOut", ignore = true)
    @Mapping(target = "preUnpaidGuarFeeIn", ignore = true)
    @Mapping(target = "preSchdTotalGuarFeeOut", ignore = true)
    @Mapping(target = "preSchdTotalGuarFeeIn", ignore = true)
    @Mapping(target = "preMerchantFee", ignore = true)
    @Mapping(target = "preLeftMerchantFee", ignore = true)
    @Mapping(target = "preCoupGuarFeeOut", ignore = true)
    @Mapping(target = "preCoupGuarFeeIn", ignore = true)
    @Mapping(target = "postUnpaidGuarFeeOut", ignore = true)
    @Mapping(target = "postUnpaidGuarFeeIn", ignore = true)
    @Mapping(target = "postSchdTotalGuarFeeOut", ignore = true)
    @Mapping(target = "postSchdTotalGuarFeeIn", ignore = true)
    @Mapping(target = "postMerchantFee", ignore = true)
    @Mapping(target = "postLeftMerchantFee", ignore = true)
    @Mapping(target = "postCoupGuarFeeOut", ignore = true)
    @Mapping(target = "postCoupGuarFeeIn", ignore = true)
    @Mapping(target = "originWarrantyFee", ignore = true)
    @Mapping(target = "originPrincipal", ignore = true)
    @Mapping(target = "originPrepaymentFee", ignore = true)
    @Mapping(target = "originLateFee", ignore = true)
    @Mapping(target = "originInterest", ignore = true)
    @Mapping(target = "originFee", ignore = true)
    @Mapping(target = "origSchdGuarFeeOut", ignore = true)
    @Mapping(target = "origSchdGuarFeeIn", ignore = true)
    @Mapping(target = "originCompoundInterest", ignore = true)
    @Mapping(target = "couponAdjustWarrantyFee", ignore = true)
    @Mapping(target = "couponAdjustPrincipal", ignore = true)
    @Mapping(target = "couponAdjustPrepaymentFee", ignore = true)
    @Mapping(target = "couponAdjustLateFee", ignore = true)
    @Mapping(target = "couponAdjustInterest", ignore = true)
    @Mapping(target = "couponAdjustFee", ignore = true)
    @Mapping(target = "couponAdjustCompoundInterest", ignore = true)
    @Mapping(target = "coupGuarFeeOutAdj", ignore = true)
    @Mapping(target = "coupGuarFeeInAdj", ignore = true)
    @Mapping(target = "adjustWarrantyFee", ignore = true)
    @Mapping(target = "adjustRebatedWarrantyFee", ignore = true)
    @Mapping(target = "adjustRebatedPrincipal", ignore = true)
    @Mapping(target = "adjustRebatedPreFee", ignore = true)
    @Mapping(target = "adjustRebatedInterest", ignore = true)
    @Mapping(target = "adjustRebatedAmt", ignore = true)
    @Mapping(target = "adjustRebateWarrantyFee", ignore = true)
    @Mapping(target = "adjustRebatePrincipal", ignore = true)
    @Mapping(target = "adjustRebatePreFee", ignore = true)
    @Mapping(target = "adjustRebateInterest", ignore = true)
    @Mapping(target = "adjustRebateAmt", ignore = true)
    @Mapping(target = "adjustPrincipal", ignore = true)
    @Mapping(target = "adjustPrepaymentFee", ignore = true)
    @Mapping(target = "adjustMerchantFee", ignore = true)
    @Mapping(target = "adjustLeftWarrantyFee", ignore = true)
    @Mapping(target = "adjustLeftPrincipal", ignore = true)
    @Mapping(target = "adjustLeftPrepaymentFee", ignore = true)
    @Mapping(target = "adjustLeftMerchantFee", ignore = true)
    @Mapping(target = "adjustLeftLateFee", ignore = true)
    @Mapping(target = "adjustLeftInterest", ignore = true)
    @Mapping(target = "adjustLeftFee", ignore = true)
    @Mapping(target = "adjustLeftCompoundInterest", ignore = true)
    @Mapping(target = "adjustLateFee", ignore = true)
    @Mapping(target = "adjustInterest", ignore = true)
    @Mapping(target = "adjustFee", ignore = true)
    @Mapping(target = "adjustCompoundInterest", ignore = true)
    @Mapping(target = "unpaidGuarFeeOutAdj", ignore = true)
    @Mapping(target = "unpaidGuarFeeInAdj", ignore = true)
    @Mapping(target = "schdTotalGuarFeeOutAdj", ignore = true)
    @Mapping(target = "schdTotalGuarFeeInAdj", ignore = true)
    @Mapping(target = "stage", source = "term.termNo")
    @Mapping(target = "selfStagePlanNo", source = "term.termId")
    @Mapping(target = "adjustType", source = "term.adjustType")
    @Mapping(target = "repaymentDate", source = "term.pmtDueDate")
    @Mapping(target = "refundWarrantyFee", source = "term.refundGuarFeeAdjust")
    @Mapping(target = "refundPrincipal", source = "term.refundPrinAdjust")
    @Mapping(target = "refundLateFee", ignore = true)
    @Mapping(target = "refundInterest", ignore = true)
    @Mapping(target = "refundFee", source = "term.refundIntAdjust")
    @Mapping(target = "preWarrantyFee", source = "term.preSchdTotalGuarFee")
    @Mapping(target = "preRepaymentStatus", expression = "java(getRepayStatus(term.getPreTermStatus()))")
    @Mapping(target = "preRebatedWarrantyFee", ignore = true)
    @Mapping(target = "preRebatedPrincipal", ignore = true)
    @Mapping(target = "preRebatedInterest", ignore = true)
    @Mapping(target = "preRebateWarrantyFee", ignore = true)
    @Mapping(target = "preRebatePrincipal", ignore = true)
    @Mapping(target = "preRebatePreFee", ignore = true)
    @Mapping(target = "preRebateInterest", ignore = true)
    @Mapping(target = "preRebateAmt", ignore = true)
    @Mapping(target = "prePrincipal", source = "term.preSchdTotalPrin")
    @Mapping(target = "prePrepaymentFee", source = "term.preSchdTotalPreFee")
    @Mapping(target = "preLeftWarrantyFee", source = "term.preUnpaidGuarFee")
    @Mapping(target = "preLeftPrincipal", source = "term.preUnpaidPrin")
    @Mapping(target = "preLeftPrepaymentFee", source = "term.preUnpaidPreFee")
    @Mapping(target = "preLeftLateFee", ignore = true)
    @Mapping(target = "preLeftInterest", source = "term.preUnpaidPen")
    @Mapping(target = "preLeftFee", source = "term.preUnpaidInt")
    @Mapping(target = "preLeftCompoundInterest", ignore = true)
    @Mapping(target = "preLateFee", ignore = true)
    @Mapping(target = "preInterest", source = "term.preSchdTotalPen")
    @Mapping(target = "preFee", source = "term.preSchdTotalInt")
    @Mapping(target = "preCouponWarrantyFee", source = "term.preCoupGuarFee")
    @Mapping(target = "preCouponPrincipal", source = "term.preCoupPrin")
    @Mapping(target = "preCouponPrepaymentFee", source = "term.preCoupPreFee")
    @Mapping(target = "preCouponLateFee", ignore = true)
    @Mapping(target = "preCouponInterest", source = "term.preCoupPen")
    @Mapping(target = "preCouponFee", source = "term.preCoupInt")
    @Mapping(target = "preCouponCompoundInterest",ignore = true)
    @Mapping(target = "preCompoundInterest", ignore = true)
    @Mapping(target = "postCompensateStatus", source = "term.postTermCompensatory")
    @Mapping(target = "preCompensateStatus", source = "term.preTermCompensatory")
    @Mapping(target = "postWarrantyFee", source = "term.postSchdTotalGuarFee")
    @Mapping(target = "postRepaymentStatus", expression = "java(getRepayStatus(term.getPostTermStatus()))")
    @Mapping(target = "postRebatedWarrantyFee",ignore = true)
    @Mapping(target = "postRebatedPrincipal", ignore = true)
    @Mapping(target = "postRebatedInterest", ignore = true)
    @Mapping(target = "postRebateWarrantyFee", ignore = true)
    @Mapping(target = "postRebatePrincipal", ignore = true)
    @Mapping(target = "postRebatePreFee", ignore = true)
    @Mapping(target = "postRebateInterest", ignore = true)
    @Mapping(target = "postRebateAmt", ignore = true)
    @Mapping(target = "postPrincipal", source = "term.postSchdTotalPrin")
    @Mapping(target = "postPrepaymentFee", source = "term.postSchdTotalPreFee")
    @Mapping(target = "postLeftWarrantyFee", source = "term.postUnpaidGuarFee")
    @Mapping(target = "postLeftPrincipal", source = "term.postUnpaidPrin")
    @Mapping(target = "postLeftPrepaymentFee", source = "term.postUnpaidPreFee")
    @Mapping(target = "postLeftLateFee", ignore = true)
    @Mapping(target = "postLeftInterest", source = "term.postUnpaidPen")
    @Mapping(target = "postLeftFee", source = "term.postUnpaidInt")
    @Mapping(target = "postLeftCompoundInterest", ignore = true)
    @Mapping(target = "postLateFee", ignore = true)
    @Mapping(target = "postInterest", source = "term.postSchdTotalPen")
    @Mapping(target = "postFee", source = "term.postSchdTotalInt")
    @Mapping(target = "postCouponWarrantyFee", source = "term.postCoupGuarFee")
    @Mapping(target = "postCouponPrincipal", source = "term.postCoupPrin")
    @Mapping(target = "postCouponPrepaymentFee", source = "term.postCoupPreFee")
    @Mapping(target = "postCouponLateFee", ignore = true)
    @Mapping(target = "postCouponInterest", source = "term.postCoupPen")
    @Mapping(target = "postCouponFee", source = "term.postCoupInt")
    @Mapping(target = "postCouponCompoundInterest", ignore = true)
    @Mapping(target = "postCompoundInterest", ignore = true)
    @Mapping(target = "overPaymentPrincipal", source = "term.refundDepBalAdjust")
    @Mapping(target = "adjustCouponFeeReverse", source = "term.adjustCouponFeeReverse")
    @Mapping(target = "adjustCouponWarrantyFeeReverse", source = "term.adjustCouponWarrantyFeeReverse")
    @Mapping(target = "extraContent", ignore = true)
    @Mapping(target = "billed", expression = "java(term.getPostTermOutAccount() == null ? cn.caijiajia.loancore.common.type.Indicator.N.name() : term.getPostTermOutAccount().name())")
    public abstract SelfStageOrder.SelfStagePlanData convertSelfStagePlanData(SubTermLogDO term,TermLogDO mainTerm);


    /**
     * 转换分期计划数据列表
     *
     * @param subTermLogDOs   子分期日志
     * @param mainTermLogs  主分期日志
     * @param subLoanDO  子借据信息
     * @return 分期计划数据列表
     */
    public List<SelfStageOrder.SelfStagePlanData> convertSelfStagePlanDataList(List<SubTermLogDO> subTermLogDOs,SubLoanDO subLoanDO,List<TermLogDO> mainTermLogs){
        if(CollectionUtils.isEmpty(subTermLogDOs)){
            return null;
        }
        Map<Integer, TermLogDO> mainTermLogMap = mainTermLogs.stream().collect(Collectors.toMap(TermLogDO::getTermNo, Function.identity()));
        return subTermLogDOs.stream().map(
                subTermLog -> convertSelfStagePlanData(subTermLog, mainTermLogMap.get(subTermLog.getTermNo()))
        ).collect(Collectors.toList());
    }
    /**
     * 更新提前结清标记
     *
     * @param loanLog    借据日志
     * @param termLogDOS 分期日志
     * @return 提前结清标记
     */
    protected static String getEarlyPayOff(LoanLogDO loanLog, List<TermLogDO> termLogDOS) {
        // ~ 更新提前结清标记
        int lastStageNo = loanLog.getInitTerm();
        Optional<TermLogDO> first = termLogDOS.stream().filter(termLogDO -> termLogDO.getTermNo().equals(lastStageNo)).findFirst();
        if (first.isPresent() && RepaySceneEnum.EARLY_SETTLE.name().equals(first.get().getRepayScene())) {
            return Indicator.Y.name();
        }
        return Indicator.N.name();
    }


    /**
     * 订单拓展信息请求报文
     *
     * @param log loanlog
     * @param loanDO loanDO
     * @return 订单扩展信息
     */
    public JSONObject getExtraContent(LoanLogDO log,LoanDO loanDO) {
        SelfStageExtraContent extraContent = new SelfStageExtraContent();
        extraContent.setAssetId(log.getAssetId());// 资金包（创建事件必传）
        extraContent.setLendFundCode(log.getLendFundId());
        extraContent.setOrderCreateTime(log.getOrderCreateTime() == null ? null : DateUtil.toDate(log.getOrderCreateTime()));// 订单创建时间
        extraContent.setFirstInterestDate(log.getLendingDate() == null ? null : DateUtil.toDate(log.getLendingDate()));// 首息日
        extraContent.setIncomeSerial(log.getInComeserial());
        extraContent.setChannel(log.getChannel());
        extraContent.setAdjustId(log.getAdjustId());
        extraContent.setRefundChannel(log.getRefundChannel());
        extraContent.setWorkOrderType(log.getWorkOrderType());
        extraContent.setCoupon(log.getCoupInfo());
        extraContent.setTransSerial(log.getAdjustId());
        extraContent.setLoanType((loanDO.getIsJointLoan() == null || Indicator.N.name().equals(loanDO.getIsJointLoan().name())) ? LoanTypeEnum.NORMAL : LoanTypeEnum.JOINT_LOAN_MAIN);
        if (StringUtils.isNotBlank(log.getExtInfo()) && log.getAdjustType() == LoanEventEnum.REFUND) {
            LoanLogExtInfo logExtJson = JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class);
            extraContent.setRefundType(logExtJson.getRefundType());
        }
        extraContent.setPaidOutType(Optional
                .ofNullable(log.getPaidOutType())
                .map(PaidOutType::name)
                .orElse(null)
        );
        // 应退事件
        Optional.of(LoanEventEnum.REFUND_AMOUNT.equals(log.getAdjustType()))
                .ifPresent(act -> {
                    extraContent.setRefundAmount(log.getRefundedAmount());
                    extraContent.setRefundType(log.getRefundType());
                });
        // 实退事件
        Optional.of(LoanEventEnum.REFUNDED_AMOUNT.equals(log.getAdjustType()))
                .ifPresent(act -> {
                    extraContent.setRefundedAmount(log.getRefundedAmount());
                    extraContent.setRefundType(log.getRefundType());
                });
        return JSONObject.parseObject(JSON.toJSONString(extraContent));
    }


    /**
     * 订单拓展信息请求报文
     * * @param log            日志
     *
     * @return 订单扩展信息
     */
    public JSONObject getExtraContent(SubLoanLogDO log,LoanLogDO loanLogDO) {
        SelfStageExtraContent extraContent = new SelfStageExtraContent();
        extraContent.setAssetId(log.getAssetId());// 资金包（创建事件必传）
        extraContent.setLendFundCode(loanLogDO.getLendFundId());
        extraContent.setOrderCreateTime(loanLogDO.getOrderCreateTime() == null ? null : DateUtil.toDate(loanLogDO.getOrderCreateTime()));// 订单创建时间
        extraContent.setFirstInterestDate(loanLogDO.getLendingDate() == null ? null : DateUtil.toDate(loanLogDO.getLendingDate()));// 首息日
        extraContent.setIncomeSerial(loanLogDO.getInComeserial());
        extraContent.setChannel(log.getChannel());
        extraContent.setAdjustId(log.getAdjustId());
        extraContent.setRefundChannel(loanLogDO.getRefundChannel());
        extraContent.setWorkOrderType(loanLogDO.getWorkOrderType());
        extraContent.setCoupon(loanLogDO.getCoupInfo());
        extraContent.setTransSerial(log.getAdjustId());
        extraContent.setLoanType(log.getLoanType());
        extraContent.setMainOrderNo(loanLogDO.getBillNo());
        if (StringUtils.isNotBlank(log.getExtInfo()) && log.getAdjustType() == LoanEventEnum.REFUND) {
            LoanLogExtInfo logExtJson = JSONObject.parseObject(log.getExtInfo(), LoanLogExtInfo.class);
            extraContent.setRefundType(logExtJson.getRefundType());

        }
        return JSONObject.parseObject(JSON.toJSONString(extraContent));
    }

    protected String getLoanStatus(LoanStatus loanStatus) {
        if (Objects.isNull(loanStatus)) {
            return null;
        }
        switch (loanStatus) {
            case N:
            case W:
            case I:
                return "LENDING";
            case O:
                return "EXCEED";
            case S:
            case A:
                return "PAY_OFF";
            case R:
                return "LEND_FAIL";
            case E:
                return "SOLD";
        }
        return null;
    }

    protected JSONObject extraPlanData(TermLogDO term) {
        ExtraPlanData cont = new ExtraPlanData();
        cont.setAmount(term.getTermRepayAmt() == null ? null : term.getTermRepayAmt().toString());
        cont.setTagType(term.getTagType());
        cont.setTagTime(term.getTagTime());
        if (null != term.getTagContent()) {
            cont.setTagContent(JSONObject.parseObject(term.getTagContent()));
        } else {
            cont.setTagContent(new JSONObject());
        }
        return (JSONObject) JSONObject.toJSON(cont);
    }


    // 获取还款状态
    protected String getRepayStatus(TermStatus loanStatus) {
        if (loanStatus == null) {
            return null;
        }
        switch (loanStatus) {
            case U:
            case X:
                return "LENDING";
            case S:
            case A:
                return "PAY_OFF";
            case R:
                return "LEND_FAIL";
            case O:
                return "EXCEED";
        }
        return null;
    }

    /**
     * 获取子期供key
     * @param billNo 主订单号
     * @param adjustId 调账编号
     * @return map key
     */
    public String getLoanLogMapKey(String billNo, String adjustId){
        return billNo + adjustId;
    }

}
