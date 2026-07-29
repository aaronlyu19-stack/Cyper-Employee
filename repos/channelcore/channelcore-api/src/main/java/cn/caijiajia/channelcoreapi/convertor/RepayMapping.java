package cn.caijiajia.channelcoreapi.convertor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;

import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayMultipleOrderSubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayPlanQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayQueryResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepaySubmitResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.repay.RepayTrialResp;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.card.SecondBindCardMode;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.domain.card.ReBindCardCheckBO;
import cn.caijiajia.channelcoreapi.domain.loan.StageOrderBO;
import cn.caijiajia.channelcoreapi.domain.loan.StagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayApplyResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckPlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import cn.caijiajia.channelcoreapi.domain.repay.RepayIncomeDetailBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayMultipleOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayMultipleSubmitBO.RepayOrderStagePlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeSendBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanQueryBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayQueryResultBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayRecordBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayResultNotifyBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepaySubmitBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialOrderBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialPlanBO;
import cn.caijiajia.channelcoreapi.domain.repay.RepayTrialRecordBO;
import cn.caijiajia.channelcoreapi.processor.repay.RepaySubmitContext;
import cn.caijiajia.channelcoreapi.processor.repay.multiple.RepayMultipleSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.RepayRecord;
import cn.caijiajia.channelcoreapi.repository.po.RepayTrialRecord;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import cn.hutool.core.util.StrUtil;

/**
 * @description: 还款参数对象转换
 * @author: wuqingwu
 * @create: 2025/02/10 16:56
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {JSONArray.class, ResponseEnum.class, SecondBindCardMode.class,
                CollectionUtils.class,
                JSON.class,
                IDUtils.class,
                DateUtil.class,
                RepayExtendInfo.class,
                RepayApplyResultBO.class,
                cn.caijiajia.repayengine.common.resp.RepayTrialResp.class},
        uses = CommonMapping.class)
public interface RepayMapping {

    RepayMapping INSTANCE = Mappers.getMapper(RepayMapping.class);

    /**
     * 还款试算请求转换
     *
     * @param repayTrialReq 还款试算请求
     * @return RepayTrialApplyBO
     */
    RepayTrialApplyBO convertRepayTrialApplyBO(RepayTrialReq repayTrialReq);

    @Mapping(target = "channelRepayTrialSerial", source = "channelRepaySerial")
    RepayTrialApplyBO convertRepayTrialApplyBO(RepaySubmitBO repaySubmitBO);

    /**
     * 还款试算结果转换
     *
     * @param repayTrialOrderBO 还款试算订单
     * @param stageOrderBo      还款订单
     * @return RepayTrialResp
     */
    @Mapping(target = "repayTrialPlanList", expression = "java(convertTrialPlans(repayTrialOrderBO,stageOrderBo))")
    RepayTrialResp convertRepayTrialResp(RepayTrialOrderBO repayTrialOrderBO, StageOrderBO stageOrderBo);

    /**
     * 还款试算分期转换
     *
     * @param repayTrialOrderBO 还款试算订单
     * @param stageOrderBo      还款订单
     * @return List<RepayTrialResp.RepayTrialPlan>
     */
    default List<RepayTrialResp.RepayTrialPlan> convertTrialPlans(RepayTrialOrderBO repayTrialOrderBO, StageOrderBO stageOrderBo) {
        if (CollectionUtils.isEmpty(repayTrialOrderBO.getRepayTrialPlanList())) {
            return null;
        }
        List<RepayTrialResp.RepayTrialPlan> repayTrialPlans = Lists.newArrayList();
        Map<Integer, StagePlanBO> stagePlanBoMap = stageOrderBo.getStagePlanBos().stream().collect(Collectors.toMap(StagePlanBO::getStageNo, stagePlanBO -> stagePlanBO));
        repayTrialOrderBO.getRepayTrialPlanList().forEach(repayTrialPlanBO -> {
            repayTrialPlans.add(repayTrialPlanBOToRepayTrialPlan(repayTrialPlanBO, stagePlanBoMap.get(repayTrialPlanBO.getStageNo())));
        });
        return repayTrialPlans;
    }

    @Mapping(target = "stageNo", expression = "java(repayTrialPlanBO.getStageNo())")
    @Mapping(target = "amount", expression = "java(stagePlanBO.getAmount())")
    @Mapping(target = "principal", expression = "java(stagePlanBO.getPrincipal())")
    @Mapping(target = "interest", expression = "java(stagePlanBO.getInterest())")
    @Mapping(target = "guaranteeFee", expression = "java(stagePlanBO.getGuaranteeFee())")
    @Mapping(target = "pen", expression = "java(stagePlanBO.getPen())")
    @Mapping(target = "preFee", expression = "java(stagePlanBO.getPreFee())")
    @Mapping(target = "repayAmount", expression = "java(repayTrialPlanBO.getRepayAmount())")
    @Mapping(target = "repayPrincipal", expression = "java(repayTrialPlanBO.getRepayPrincipal())")
    @Mapping(target = "repayInterest", expression = "java(repayTrialPlanBO.getRepayInterest())")
    @Mapping(target = "repayGuaranteeFee", expression = "java(repayTrialPlanBO.getRepayGuaranteeFee())")
    @Mapping(target = "repayPen", expression = "java(repayTrialPlanBO.getRepayPen())")
    @Mapping(target = "repayPreFee", expression = "java(repayTrialPlanBO.getRepayPreFee())")
    RepayTrialResp.RepayTrialPlan repayTrialPlanBOToRepayTrialPlan(RepayTrialPlanBO repayTrialPlanBO, StagePlanBO stagePlanBO);

    RepayPlanQueryBO convertRepayPlanQueryBO(RepayPlanQueryReq repayPlanQueryReq);

    /**
     * 还款计划查询结果转换
     *
     * @param stageOrderBo 订单
     * @return RepayPlanQueryResp.LoanInfo
     */
    @Mapping(target = "stagePlanList", source = "stagePlanBos")
    @Mapping(target = "createdAt", source = "createdAt")
    @Mapping(target = "firstInterestDateStamp", source = "firstInterestDate")
    RepayPlanQueryResp.LoanInfo convertRepayPlanLoanInfo(StageOrderBO stageOrderBo);

    /**
     * 还款计划查询结果转换
     *
     * @param stageOrderBos 订单列表
     * @return List<RepayPlanQueryResp.LoanInfo>
     */
    List<RepayPlanQueryResp.LoanInfo> convertRepayPlanLoanInfoList(List<StageOrderBO> stageOrderBos);

    /**
     * 还款计划查询结果转换
     *
     * @param stagePlanBOS 分期
     * @return RepayPlanQueryResp.StagePlan
     */
    @Mapping(source = "exceedStatus", target = "exceedStatus")
    @Mapping(source = "deductType", target = "deductType")
    RepayPlanQueryResp.StagePlan convertStagePlanInfo(StagePlanBO stagePlanBOS);

    /**
     * 还款计划查询结果转换
     *
     * @param stagePlanBOS 分期列表
     * @return List<RepayPlanQueryResp.StagePlan>
     */
    List<RepayPlanQueryResp.StagePlan> convertStagePlanInfoList(List<StagePlanBO> stagePlanBOS);

    @Mapping(target = "assetBank", source = "bank")
    @Mapping(target = "totalStage", source = "stage")
    @Mapping(target = "overDueDays", source = "exceedDay")
    @Mapping(target = "orderStatus", source = "lendStatus")
    @Mapping(target = "loanPrincipal", source = "principal")
    @Mapping(target = "paidOutDate", source = "settleDate")
    @Mapping(target = "stagePlanBos", source = "planInfoList")
    @Mapping(target = "createdAt", source = "createdAt")
    StageOrderBO convertStageOrderBO(OrdersInfo ordersInfos);

    List<StageOrderBO> convertStageOrderBOList(List<OrdersInfo> ordersInfos);

    @Mapping(target = "unpaidAmount", source = "leftAmount")
    @Mapping(target = "unpaidPrincipal", source = "leftPrincipal")
    @Mapping(target = "unpaidInterest", source = "leftFee")
    @Mapping(target = "unpaidGuaranteeFee", source = "leftWarrantyFee")
    @Mapping(target = "unpaidPen", source = "leftInterest")
    @Mapping(target = "unpaidPreFee", source = "leftPrepaymentFee")
    @Mapping(target = "paidInterest", source = "paidFee")
    @Mapping(target = "paidGuaranteeFee", source = "paidWarrantyFee")
    @Mapping(target = "paidPen", source = "paidInterest")
    @Mapping(target = "paidPreFee", source = "paidPrepaymentFee")
    @Mapping(target = "adjustInterest", source = "workOrderFeeDownAmount")
    @Mapping(target = "adjustGuaranteeFee", source = "workOrderWarrantyFeeDownAmount")
    @Mapping(target = "adjustPen", source = "workOrderInterestDownAmount")
    @Mapping(target = "interest", source = "fee")
    @Mapping(target = "guaranteeFee", source = "warrantyFee")
    @Mapping(target = "pen", source = "interest")
    @Mapping(target = "preFee", source = "prepaymentFee")
    @Mapping(target = "planStatus", source = "lendStatus")
    @Mapping(target = "paidOutTime", source = "repaidAt")
    @Mapping(target = "exceedStatus", source = "exceedStatus")
//    @Mapping(target = "overdueDays", source = "repaidAt")
    @Mapping(target = "deductType", source = "deductType")
    StagePlanBO convertStagePlanBO(OrdersInfo.PlanInfo planInfos);

    List<StagePlanBO> convertStagePlanBOList(List<OrdersInfo.PlanInfo> planInfos);

    // TODO 字段待处理
    RepayCheckOrderBO convertRepayCheckOrderBO(StageOrderBO stageOrderBo);

    RepayCheckPlanBO convertRepayCheckPlanBO(StagePlanBO stagePlanBo);

    /**
     * 还款提交转换
     *
     * @param repaySubmitReq 还款提交请求
     * @return RepaySubmitContext
     */
    @Mapping(target = "repaySubmitBO", source = "repaySubmitReq")
    @Mapping(target = "repayCardBo", source = "repaySubmitReq")
    @Mapping(target = "repaySerial", expression = "java(IDUtils.genUUID())")
    RepaySubmitContext convertRepaySubmitContext(RepaySubmitReq repaySubmitReq);
    /**
     * 还款提交转换
     *
     * @param repayMultipleOrderSubmitReq 还款提交请求
     * @return RepaySubmitContext
     */
    @Mapping(target = "repayMultipleSubmitBO", source = "repayMultipleOrderSubmitReq")
    @Mapping(target = "repayCardBo", source = "repayMultipleOrderSubmitReq")
    @Mapping(target = "repaySerial", expression = "java(IDUtils.genUUID())")
    RepayMultipleSubmitContext convertRepayMultipleOrderSubmitContext(RepayMultipleOrderSubmitReq repayMultipleOrderSubmitReq);

    @Mapping(target = "repayStatus", source = "repayStatus.repayStatus")
    RepaySubmitResp convertRepaySubmitResponse(RepaySubmitBO repaySubmitBO);

    @Mapping(target = "repayStatus", source = "repayStatus.repayStatus")
    RepaySubmitResp convertRepayMultipSubmitResponse(RepayMultipleSubmitBO repayMultipleSubmitBO);


    /**
     * 还款记录转换
     *
     * @param repaySubmitBO 还款提交结果
     * @return RepayRecordBO
     */
    @Mapping(target = "repayInfo", source = "extendInfo")
    @Mapping(target = "message", source = "msg")
    RepayRecordBO convertRepayRecordBO(RepaySubmitBO repaySubmitBO);

    @Mapping(target = "repayInfo", source = "extendInfo")
    @Mapping(target = "message", source = "msg")
    RepayRecordBO convertRepayMultipleSubmitBO2RepayRecordBO(RepayMultipleSubmitBO repayMultipleSubmitBO);

    /**
     * 还款记录转换
     *
     * @param repayRecordBO 还款记录
     * @return RepaySubmitBO
     */
    @Mapping(target = "extendInfo", source = "repayInfo")
    @Mapping(target = "msg", source = "message")
    RepaySubmitBO convertRepaySubmitBO(RepayRecordBO repayRecordBO);

    /**
     * 还款试算结果影响
     *
     * @param repayTrialResp 还款试算结果
     * @return RepayTrialOrderBO
     */
    @Mapping(target = "orderNo", expression = "java(CollectionUtils.isNotEmpty(repayTrialResp.getOrderRepayTrialList()) ? repayTrialResp.getOrderRepayTrialList().get(0).getStageOrderNo() : null)")
    @Mapping(target = "repayPrincipal", source = "repayTotPrincipal")
    @Mapping(target = "repayInterest", source = "repayTotFee")
    @Mapping(target = "repayGuaranteeFee", source = "repayTotWarrantyFee")
    @Mapping(target = "repayPen", source = "repayTotInterest")
    @Mapping(target = "repayPreFee", source = "repayTotEarlySettleFee")
    @Mapping(target = "repayLateFee", source = "repayTotLateFee")
    @Mapping(target = "repayTrialPlanList", source = "planRepayTrialList")
    RepayTrialOrderBO convertRepayTrialOrderBO(cn.caijiajia.repayengine.common.resp.RepayTrialResp repayTrialResp);

    @Mapping(target = "repayAmount", source = "planRepayAmount")
    @Mapping(target = "repayPrincipal", source = "principal")
    @Mapping(target = "repayInterest", source = "fee")
    @Mapping(target = "repayGuaranteeFee", source = "warrantyFee")
    @Mapping(target = "repayPen", source = "interest")
    @Mapping(target = "repayPreFee", source = "earlySettleFee")
    @Mapping(target = "repayLateFee", source = "lateFee")
    RepayTrialPlanBO convertRepayTrialPlanBO(cn.caijiajia.repayengine.common.resp.RepayTrialResp.StageRepayTrial stageRepayTrial);

    @Mapping(target = "repayStatus", expression = "java(repayStatusDeal(applySubmitResp.getStatus()))")
    RepayApplyResultBO convertRepaySubmitResultBO(RepayApplySubmitResp applySubmitResp);

    /**
     * 还款结果映射
     *
     * @param applyResultResp 还款结果
     * @return RepayQueryResultBO
     */
    @Mapping(target = "repayStatus", expression = "java(repayStatusDeal(applyResultResp.getStatus()))")
    @Mapping(target = "partDeduct", expression = "java(checkPartSuccess(applyResultResp.getStatus()))")
    @Mapping(target = "repaySerial", source = "repayApplyNo")
    @Mapping(target = "repaySuccessAmount", source = "successAmount")
    @Mapping(target = "repayFailedAmount", source = "failureAmount")
    @Mapping(target = "repayDetailList", source = "applyResultResp", qualifiedByName = "repayDetailDeal")
    @Mapping(target = "repayDesc", expression = "java(repayDescDeal(applyResultResp.getStandardMessageList()))")
    RepayQueryResultBO convertRepayQueryResultBO(RepayApplyResultResp applyResultResp);

    /**
     * 还款结果映射
     *
     * @param repayQueryResultBO 还款查询结果
     * @return 还款结果
     */
    @Mapping(target = "bizSeries", source = "repaySerial")
    @Mapping(target = "repayApplyNo", source = "repaySerial")
    @Mapping(target = "desc", source = "repayDesc")
    RepayApplyResultBO convertRepayApplyResultBO(RepayQueryResultBO repayQueryResultBO);

    /**
     * 还款结果明细处理
     *
     * @param applyResultResp 还款计划详情
     * @return List<RepayIncomeDetailBO>
     */
    @Named("repayDetailDeal")
    default List<RepayIncomeDetailBO> repayDetailDeal(RepayApplyResultResp applyResultResp) {
        if (applyResultResp == null || CollectionUtils.isEmpty(applyResultResp.getRepayDetailList())) {
            return null;
        }
        final List<StagePlanVo> repayDetailList = applyResultResp.getRepayDetailList();
        Map<String, List<StagePlanVo>> detailByPlanNoMap = repayDetailList.stream()
                .filter(stagePlanVo -> DeductStatus.RECORD_SUCCESS.equals(stagePlanVo.getDeductStatus()))
                .collect(Collectors.groupingBy(StagePlanVo::getStagePlanNo, Collectors.toList()));
        List<RepayIncomeDetailBO> repayIncomeDetailBos = Lists.newArrayList();
        detailByPlanNoMap.forEach((planNo, planDetails) -> repayIncomeDetailBos.add(new RepayIncomeDetailBO()
                .setOrderNo(planDetails.get(0).getOrderNo())
                .setStagePlanNo(planNo)
                .setStageNo(Integer.parseInt(planNo.substring(planNo.length() - 2)) + 1)
                .setRepayAmount(planDetails.stream().mapToInt(StagePlanVo::getRepayAmount).sum())
                .setRepayGuaranteeFee(planDetails.stream().mapToInt(StagePlanVo::getWarrantyFee).sum())
                .setRepayInterest(planDetails.stream().mapToInt(StagePlanVo::getFee).sum())
                .setRepayPen(planDetails.stream().mapToInt(StagePlanVo::getInterest).sum())
                .setRepayPrepaymentFee(planDetails.stream().mapToInt(StagePlanVo::getEarlySettleFee).sum())
                .setRepayPrincipal(planDetails.stream().mapToInt(StagePlanVo::getPrinciple).sum())
                .setRepayDate(applyResultResp.getUpdateAt())
                .setRepayDateStamp(applyResultResp.getUpdateAt().getTime())
                .setChangePrinciple(planDetails.stream().mapToInt(it -> it.getChangePrinciple() == null ? 0 : it.getChangePrinciple()).sum())
                .setChangeInterest(planDetails.stream().mapToInt(it -> it.getChangeFee() == null ? 0 : it.getChangeFee()).sum())
                .setChangePen(planDetails.stream().mapToInt(it -> it.getChangeInterest() == null ? 0 : it.getChangeInterest()).sum())
                .setChangeGuaranteeFee(planDetails.stream().mapToInt(it -> it.getChangeWarrantyFee() == null ? 0 : it.getChangeWarrantyFee()).sum())
                .setChangeEarlySettleFee(planDetails.stream().mapToInt(it -> it.getChangeEarlySettleFee() == null ? 0 : it.getChangeEarlySettleFee()).sum())
        ));
        return repayIncomeDetailBos.stream().sorted(Comparator.comparingInt(RepayIncomeDetailBO::getStageNo)).collect(Collectors.toList());
    }

    /**
     * 转换多期还款BO
     *
     * @param repayRecordBOList 还款记录BO
     * @return RepayMultipleSubmitBO
     */
    default RepayMultipleSubmitBO convertRepayRecordBOList2RepayMultipleSubmitBO (List<RepayRecordBO> repayRecordBOList) {
        RepayMultipleSubmitBO bo = new RepayMultipleSubmitBO();
        if (CollectionUtils.isEmpty(repayRecordBOList)) return bo;
        RepayRecordBO first = repayRecordBOList.get(0);
        bo = JSON.parseObject(first.getRepayInfoStr(),RepayMultipleSubmitBO.class)
        .setCuid(first.getCuid()).setUid(first.getUid()).setChannel(first.getChannel()).setChannelRepaySerial(first.getChannelRepaySerial())
        .setRepaySerial(first.getRepaySerial()).setRepayWay(first.getRepayWay()).setExtendInfo(first.getRepayInfo()).setRequestSource(first.getRequestSource())
        ;
        bo.setRepayMultipleOrder(repayRecordBOList.stream().map(record->{
            RepayMultipleOrderBO order = new RepayMultipleOrderBO();
            order.setExtendInfo(record.getRepayInfo()).setChannelLoanId(record.getChannelLoanId())
            .setOrderNo(record.getOrderNo()).setRepayAmount(record.getRepayAmount()).setIncomeAmount(record.getIncomeAmount());
            List<Integer> stages = record.getStages();
            if (CollectionUtils.isNotEmpty(stages)) {
                order.setStages(stages.stream().map(stageList->{
                    RepayOrderStagePlanBO plan = new RepayOrderStagePlanBO();
                    plan.setStageNo(stageList);
                    return plan;
                }).collect(Collectors.toList()));
            }
            return order;
        }).collect(Collectors.toList()));
        return bo;
    }

    /**
     * 转换BO2还款计划BO
     *
     * @param repayMultipleSubmitBO repayMultipleSubmitBO
     * @return List<RepayRecordBO>
     */
    default List<RepayRecordBO> convertRepayMultipleSubmitBO2RepayRecordBOList(RepayMultipleSubmitBO repayMultipleSubmitBO){
        List<RepayRecordBO> repayRecordList = new ArrayList<RepayRecordBO>();
        if (repayMultipleSubmitBO == null) {
            return repayRecordList;
        }
        List<RepayMultipleOrderBO> repayMultipleOrder = repayMultipleSubmitBO.getRepayMultipleOrder();
        if (CollectionUtils.isEmpty(repayMultipleOrder)) {
            return repayRecordList;
        }
        repayRecordList = repayMultipleOrder.stream().map(order->{
            RepayRecordBO bo = new RepayRecordBO();
            List<Integer> stagees = new ArrayList<Integer>();
            List<RepayOrderStagePlanBO> stagesBO = order.getStages();
            if (CollectionUtils.isNotEmpty(stagesBO)) {
                stagees = stagesBO.stream().filter(stagesPa -> stagesPa.getStageNo() != null).map(stagesPa -> {
                    return stagesPa.getStageNo();
                }).collect(Collectors.toList());
            }
            bo.setChannelRepaySerial(repayMultipleSubmitBO.getChannelRepaySerial())
            .setRepaySerial(repayMultipleSubmitBO.getRepaySerial()).setChannel(repayMultipleSubmitBO.getChannel())
            .setCuid(repayMultipleSubmitBO.getCuid()).setUid(repayMultipleSubmitBO.getUid())
            .setChannelLoanId(order.getChannelLoanId()).setOrderNo(order.getOrderNo()).setStages(stagees)
            .setRepayAmount(order.getRepayAmount()).setIncomeAmount(order.getIncomeAmount())
            .setRepayWay(repayMultipleSubmitBO.getRepayWay()).setRequestSource(repayMultipleSubmitBO.getRequestSource())
            .setRepayStatus(repayMultipleSubmitBO.getRepayStatus()).setRepayInfo(order.getExtendInfo())
            ;
            return bo;
        }).collect(Collectors.toList());

        return repayRecordList;
    }

    /**
     * 转换BO2还款计划PO
     *
     * @param repayMultipleSubmitBO repayMultipleSubmitBO
     * @return List<RepayRecordBO>
     */
    default List<RepayRecord> convertRepayMultipleSubmitBO2RepayRecordPOList(RepayMultipleSubmitBO repayMultipleSubmitBO){
        List<RepayRecord> repayRecordList = new ArrayList<RepayRecord>();
        if (repayMultipleSubmitBO == null) {
            return repayRecordList;
        }
        List<RepayMultipleOrderBO> repayMultipleOrder = repayMultipleSubmitBO.getRepayMultipleOrder();
        if (CollectionUtils.isEmpty(repayMultipleOrder)) {
            return repayRecordList;
        }
        repayRecordList = repayMultipleOrder.stream().map(order->{
            RepayRecord po = new RepayRecord();
            List<Integer> stagees = new ArrayList<Integer>();
            List<RepayOrderStagePlanBO> stagesBO = order.getStages();
            if (CollectionUtils.isNotEmpty(stagesBO)) {
                stagees = stagesBO.stream().filter(stagesPa -> stagesPa.getStageNo() != null).map(stagesPa -> {
                    return stagesPa.getStageNo();
                }).collect(Collectors.toList());
            }
            po.setChannelRepaySerial(repayMultipleSubmitBO.getChannelRepaySerial())
            .setRepaySerial(repayMultipleSubmitBO.getRepaySerial()).setChannel(repayMultipleSubmitBO.getChannel())
            .setCuid(repayMultipleSubmitBO.getCuid()).setUid(repayMultipleSubmitBO.getUid())
            .setChannelLoanId(order.getChannelLoanId()).setOrderNo(order.getOrderNo()).setStages(JSON.toJSONString(stagees))
            .setRepayAmount(order.getRepayAmount()).setIncomeAmount(order.getIncomeAmount())
            .setRepayWay(repayMultipleSubmitBO.getRepayWay()).setRequestSource(repayMultipleSubmitBO.getRequestSource())
            .setRepayStatus(repayMultipleSubmitBO.getRepayStatus()).setRepayInfo(JSON.toJSONString(repayMultipleSubmitBO))
            ;
            return po;
        }).collect(Collectors.toList());

        return repayRecordList;
    }

    /**
     * 多笔订单还款 repay_info 存的是 RepayMultipleSubmitBO
     *
     * @param repayRecord 还款记录
     * @return RepayRecordBO
     */
   @Mapping(target = "repayInfoStr", expression = "java(repayRecord.getRepayInfo())")
   @Mapping(target = "stages", expression = "java(JSONArray.parseArray(repayRecord.getStages(),Integer.class))")
   @Mapping(target = "repayResult", expression = "java(repayRecord.getRepayResult() == null ? null : JSON.parseObject(repayRecord.getRepayResult(),RepayApplyResultBO.class))")
   @Mapping(target = "repayInfo", expression = "java(convertRepayMultipleSubmitBO2RepayInfo(repayRecord.getRepayInfo(),repayRecord.getChannelLoanId()))")
   RepayRecordBO convertRepayMultipleRecordPO2RepayRecordBO(RepayRecord repayRecord,String channelLoanId);
    /**
     * 这个方法主要将RepayMultipleSubmitBO转RepayExtendInfo
     *
     * @param repayInfo JSON
     * @param channelLoanId 渠道订单号
     * @return RepayExtendInfo
     */
    @Named("convertRepayMultipleSubmitBO2RepayInfo")
    default RepayExtendInfo convertRepayMultipleSubmitBO2RepayInfo(String repayInfo, String channelLoanId) {
        try {
            RepayMultipleSubmitBO bo = JSON.parseObject(repayInfo, RepayMultipleSubmitBO.class);
            RepayMultipleOrderBO orderBO = bo.getRepayMultipleOrder().stream()
                    .filter(order -> order.getChannelLoanId().equals(channelLoanId)).findFirst()
                    .orElse(new RepayMultipleOrderBO());
            return orderBO.getExtendInfo();
        } catch (Exception e) {
            return null;
        }
    }


    @Mapping(target = "repayPrincipal", source = "principle")
    @Mapping(target = "repayInterest", source = "fee")
    @Mapping(target = "repayGuaranteeFee", source = "warrantyFee")
    @Mapping(target = "repayPen", source = "interest")
    @Mapping(target = "repayPrepaymentFee", source = "earlySettleFee")
    @Mapping(target = "stageNo", expression = "java(Integer.parseInt(stagePlanVo.getStagePlanNo().substring(stagePlanVo.getStagePlanNo().length() - 2)) + 1)")
    RepayIncomeDetailBO stagePlanVoToRepayIncomeDetailBO(StagePlanVo stagePlanVo);


    default RepayStatusEnum repayStatusDeal(RepayStatus repayStatus) {
        switch (repayStatus) {
            case PART_SUCCESS:
            case SUCCESS:
            case PROCESSING:
            case INIT:
                return RepayStatusEnum.valueOf(repayStatus.name());
            case INIT_ABORT:
                return RepayStatusEnum.SUBMIT_FAILED;
            case FAILURE:
                return RepayStatusEnum.FAILED;
            default:
                return RepayStatusEnum.PROCESSING;
        }
    }

    default String checkPartSuccess(RepayStatus repayStatus) {
        if (RepayStatus.PART_SUCCESS.equals(repayStatus)) {
            return Indicator.Y.name();
        }
        return Indicator.N.name();
    }

    /**
     * 还款结果查询映射
     *
     * @param repayRecordBO 还款记录
     * @return RepayQueryResultBO
     */
    @Mapping(target = "repayDesc", source = "message")
    RepayQueryResultBO convertRepayQueryResultBO(RepayRecordBO repayRecordBO);


    @Mapping(target = "repayStatus", expression = "java(repayQueryResultBO.getRepayStatus() == null ? null : repayQueryResultBO.getRepayStatus().getRepayStatus())")
    @Mapping(target = "channelRepaySerial", source = "channelRepaySerial")
    RepayQueryResp convertRepayQueryResp(RepayQueryResultBO repayQueryResultBO, String channelRepaySerial);

    @Mapping(target = "stages", expression = "java(JSONArray.parseArray(repayTrialRecord.getStages(),Integer.class))")
    RepayTrialRecordBO convertRepayTrialRecordBO(RepayTrialRecord repayTrialRecord);


    @Mapping(target = "stages", expression = "java(JSONArray.toJSONString(repayTrialRecordBO.getStages()))")
    RepayTrialRecord convertRepayTrialRecord(RepayTrialRecordBO repayTrialRecordBO);

    /**
     * 还款记录映射
     *
     * @param repayRecord 还款记录
     * @return RepayRecordBO
     */
    @Mapping(target = "stages", expression = "java(JSONArray.parseArray(repayRecord.getStages(),Integer.class))")
    @Mapping(target = "repayResult", expression = "java(repayRecord.getRepayResult() == null ? null : JSON.parseObject(repayRecord.getRepayResult(),RepayApplyResultBO.class))")
    @Mapping(target = "repayInfo", expression = "java(JSON.parseObject(repayRecord.getRepayInfo(),RepayExtendInfo.class))")
    RepayRecordBO convertRepayRecordBO(RepayRecord repayRecord);

    /**
     * 还款记录映射
     *
     * @param repayRecord   还款记录
     * @param repayRecordBO 还款记录
     * @return RepayRecord
     */
    @Mapping(target = "stages", expression = "java(repayRecordBO.getStages() == null ? null : JSONArray.toJSONString(repayRecordBO.getStages()))")
    @Mapping(target = "repayResult", expression = "java(repayRecordBO.getRepayResult() == null ? null : JSON.toJSONString(repayRecordBO.getRepayResult()))")
    @Mapping(target = "repayInfo", expression = "java(repayRecordBO.getRepayInfo() == null ? null: JSON.toJSONString(repayRecordBO.getRepayInfo()))")
    void updateRepayRecord(@MappingTarget RepayRecord repayRecord, RepayRecordBO repayRecordBO);

    /**
     * 还款记录映射
     *
     * @param repayRecordBO 还款记录
     * @return RepayRecord
     */
    @Mapping(target = "stages", expression = "java(repayRecordBO.getStages() == null ? null : JSONArray.toJSONString(repayRecordBO.getStages()))")
    @Mapping(target = "repayResult", expression = "java(repayRecordBO.getRepayResult() == null ? null : JSON.toJSONString(repayRecordBO.getRepayResult()))")
    @Mapping(target = "repayInfo", expression = "java(repayRecordBO.getRepayInfo() == null ? \"{}\" : JSON.toJSONString(repayRecordBO.getRepayInfo()))")
    RepayRecord convertRepayRecord(RepayRecordBO repayRecordBO);

    /**
     * 还款记录映射
     *
     * @param repayRecords 还款记录列表
     * @return List<RepayRecordBO>
     */
    List<RepayRecordBO> convertRepayRecordBOList(List<RepayRecord> repayRecords);

    /**
     * 还款记录映射
     *
     * @param insertList 还款记录列表
     * @return List<RepayRecord>
     */
    List<RepayRecord> convertRepayRecordList(List<RepayRecordBO> insertList);

    @Mapping(target = "channel", source = "repaySubmitBO.channel")
    @Mapping(target = "uid", source = "repaySubmitBO.uid")
    @Mapping(target = "bank", source = "repaySubmitBO.assetBank")
    @Mapping(target = "assetId", source = "repaySubmitBO.assetId")
    @Mapping(target = "bankCardNo", source = "repaySubmitBO.bankCardNo")
    @Mapping(target = "secondBindCardMode", expression = "java(SecondBindCardMode.getByName(secondBindCardMode))")
    @Mapping(target = "bindScene", constant = "REPAY")
    ReBindCardCheckBO convertReBindCardCheckBO(RepaySubmitBO repaySubmitBO, String secondBindCardMode);

    RepayPlanNoticeBO convertRepayPlanNoticeBO(RepayRecordBO repayRecord);

    @Mapping(target = "stageOrder", source = "stageOrderBO")
    RepayPlanNoticeSendBO convertToRepayPlanNoticeSendBO(StageOrderBO stageOrderBO);

    RepayPlanNoticeSendBO.StageOrderSendBO convertToStageOrderSendBO(StageOrderBO stageOrderBO);

    RepayPlanNoticeSendBO.StagePlanSendBO convertToStagePlanSendBO(StagePlanBO stagePlanBO);

    @Mapping(target = "repayStatus", expression = "java(repayQueryResultBO.getRepayStatus() == null ? null : repayQueryResultBO.getRepayStatus().getRepayStatus())")
    @Mapping(target = "updatedAt", source = "updatedAt")
    RepayResultNotifyBO convertRepayResultNotifyBO(RepayQueryResultBO repayQueryResultBO);

    /**
     * 转换还款试算结果
     *
     * @param repayCheckResultBO 还款试算校验对象
     * @return RepayTrialOrderBO
     */
    RepayTrialOrderBO convertRepayTrialOrderBO(RepayCheckResultBO repayCheckResultBO);


    /**
     * 获取还款描述
     * 取最后一笔失败的扣款单上的失败原因
     * <a href="https://wiki.caijj.net/pages/viewpage.action?pageId=369205775">...</a>
     */
    default String repayDescDeal(List<String> standardMessageList) {
        return standardMessageList.stream()
                .filter(StringUtils::isNotBlank)
                .reduce((first, second) -> second)
                .orElse(null);
    }
}
