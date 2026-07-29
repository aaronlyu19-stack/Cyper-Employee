package cn.caijiajia.repayengineapi.integration;

import cn.caijiajia.loancore.common.req.*;
import cn.caijiajia.loancore.common.req.RepayIncomeLoan;
import cn.caijiajia.loancore.common.req.RepayIncomeTerm;
import cn.caijiajia.loancore.common.resp.*;
import cn.caijiajia.loancore.common.type.DeductType;
import cn.caijiajia.loancore.common.type.DeductWayEnum;
import cn.caijiajia.loancore.common.type.RepaySceneEnum;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.DeductClient;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.LoanClient;
import cn.caijiajia.loancoreapi.feignclient.xdloancore.RepayClient;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengineapi.bo.*;
import cn.caijiajia.repayengineapi.integration.bo.*;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.repayengineapi.utils.RepayMapping;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 账务中心功能接口
 * @description: 账务中心功能接口
 * @author: wuqingwu
 * @create: 2024/09/10 15:51
 */
@Component
@Slf4j
public class LoanCoreClientService {

    public static final String RESP_CODE = "0";

    @Autowired
    private RepayClient repayClient;
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private DeductClient deductClient;

    /**
     * 还款锁单
     * @param repayApply 申请对象
     */
    public void tryRepayPlans(RepayApply repayApply){

        RepayApplyReq repayApplyReq = new RepayApplyReq();
        repayApplyReq.setUid(repayApply.getUid());
        repayApplyReq.setRepayDay(repayApply.getRepayDate());
        repayApplyReq.setRepaySerialNo(repayApply.getRepayApplyNo());
        repayApplyReq.setDeductType(buildDeductType(repayApply));
        repayApplyReq.setRepayLoanList(buildOrderInfo(repayApply.getStagePlanItemList()));
        //调用锁单
        RepayApplyResp repayApplyResp = repayClient.repayApply(repayApplyReq);
        checkResp(repayApplyResp);
    }


    /**
     * 入账
     * @param repayIncomeInfo 入账请求对象
     */
    public void repayIncome(RepayIncomeInfo repayIncomeInfo){
        //请求对象
        RepayIncomeReq repayIncomeReq = new RepayIncomeReq();
        repayIncomeReq.setRepaySerialNo(repayIncomeInfo.getRepayApplyNo());
        repayIncomeReq.setUid(repayIncomeInfo.getUid());
        repayIncomeReq.setRepayIncomeLoanList(buildIncomeOrderInfo(repayIncomeInfo.getOrderItemList()));
        repayIncomeReq.setDeductDetailList(buildDeductDetail(repayIncomeInfo.getDeductBillList()));
        //入账
        RepayIncomeResp repayIncomeResp = repayClient.repayIncome(repayIncomeReq);
        //校验响应
        checkResp(repayIncomeResp);
    }

    /**
     * 将RepayEngine的DeductWay枚举转换为LoanCore的DeductWayEnum枚举
     * @param deductWay RepayEngine的扣款方式枚举
     * @return LoanCore的扣款方式枚举，如果匹配不上则返回null
     */
    private DeductWayEnum convertDeductWayToLoanCoreEnum(DeductWay deductWay) {
        if (deductWay == null) {
            return null;
        }

        // XD_DEDUCT特殊映射为THIRD_PAY_DEDUCT
        if (DeductWay.XD_DEDUCT == deductWay) {
            return DeductWayEnum.THIRD_PAY_DEDUCT;
        }

        try {
            // 使用valueOf进行名称映射，确保LoanCore的DeductWayEnum包含对应的枚举值
            return DeductWayEnum.valueOf(deductWay.name());
        } catch (IllegalArgumentException e) {
            // 如果LoanCore的DeductWayEnum不包含对应的枚举值，记录错误并返回null
            log.error("LoanCore DeductWayEnum does not contain value: {}", deductWay.name());
            return null;
        }
    }

    /**
     * 构建入账扣款明细
     * @param deductBillList 扣款单
     * @return 入账扣款明细
     */
    private List<DeductInfo> buildDeductDetail(List<DeductBill> deductBillList) {
        return deductBillList.stream().map(deductBill -> {
            DeductWay deductWayEnum = deductBill.fetchExtInfo().getDeductWayEnum();
            DeductInfo deductInfo = new DeductInfo();

            // 使用单独的方法处理枚举转换
            DeductWayEnum loanCoreDeductWayEnum = convertDeductWayToLoanCoreEnum(deductWayEnum);
            deductInfo.setDeductWayEnum(loanCoreDeductWayEnum);

            deductInfo.setDeductChannel(deductBill.fetchExtInfo().getDeductChannel());
            deductInfo.setDeductBizSerialNo(deductBill.getDeductBillNo());

            deductInfo.setDeductMerchantNo(deductBill.fetchExtInfo().getDeductMerchantNo());
            deductInfo.setDeductSuccessTime(deductBill.fetchExtInfo().getDeductSuccessTime() == null ? deductBill.getCreatedAt() : deductBill.fetchExtInfo().getDeductSuccessTime());
            deductInfo.setDeductAmount(deductBill.getRealDeductAmount());
            deductInfo.setDeductShareAmount(deductBill.fetchExtInfo().getShareAmount());
            deductInfo.setDeductShareSubject(deductBill.fetchExtInfo().getDeductShareSubject());
            deductInfo.setOrder(deductBill.getDeductSeqNo());
            return deductInfo;
        }).collect(Collectors.toList());
    }

    /**
     * 订单解锁
     * @param uid 用户标识
     * @param repayApplyNo 锁单流水号
     */
    public void cancelRepayPlans(String uid,String repayApplyNo){
        RepayClearReq repayClearReq = new RepayClearReq();
        repayClearReq.setRepaySerialNo(repayApplyNo);
        repayClearReq.setUid(uid);
        RepayClearResp repayClearResp = repayClient.repayClear(repayClearReq);
        checkResp(repayClearResp);
    }


    /**
     * 还款试算
     * @param repayTrialReqBo 请求对象
     * @return 试算结果
     */
    public List<RepayTrialRespBo> repayTrial(RepayTrialReqBo repayTrialReqBo){
        //请求对象
        RepayTrialReq trialReq = new RepayTrialReq();
        trialReq.setRepaySerialNo(StringUtils.isNotBlank(repayTrialReqBo.getBizSerial()) ? repayTrialReqBo.getBizSerial() : IDUtils.genUUID());
        trialReq.setUid(repayTrialReqBo.getUid());
        trialReq.setRepayAmount(repayTrialReqBo.getRepayAmount());
        trialReq.setInputAmount(repayTrialReqBo.getInputAmount());
        trialReq.setRepayDay(repayTrialReqBo.getRepayDay());
        trialReq.setRepayLoanList(buildOrderInfo(repayTrialReqBo.getStagePlanItemList()));
        //试算
        RepayTrialResp repayTrialResp = repayClient.repayTrial(trialReq);
        //校验响应
        checkResp(repayTrialResp);
        //试算结果
        List<RepayTrialLoan> repayTrialLoanList = repayTrialResp.getRepayTrialLoanList();

        if(CollectionUtils.isEmpty(repayTrialLoanList)){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_TRIAL_ERROR,"返回信息缺失");
        }
        //校验联合贷订单必须有子订单试算金额
        List<RepayTrialLoan> jionLoans = repayTrialLoanList.stream().filter(item -> CommonConst.FLAG_Y.equals(item.getJointLoan())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(jionLoans)){
            if(jionLoans.stream().anyMatch(item -> CollectionUtils.isEmpty(item.getSubRepayTrialLoanList()))){
                throw REExceptionUtil.newServerException(ErrorCode.REPAY_TRIAL_ERROR,"缺失子订单试算金额");
            }
            //校验联合贷订单子订单总金额必须等于主订单金额
            jionLoans.forEach(repayTrialLoan -> {
                int subLoanAmount = repayTrialLoan.getSubRepayTrialLoanList().stream().mapToInt(SubRepayTrialLoan::getRepayAmount).sum();
                if(subLoanAmount != repayTrialLoan.getRepayAmount()){
                    throw REExceptionUtil.newServerException(ErrorCode.REPAY_TRIAL_ERROR,String.format("联合贷订单金额不恒等:%s",repayTrialLoan.getBillNo()));
                }
            });
        }
        //转换内部对象
        List<RepayTrialRespBo> repayTrialRespBoList = Lists.newArrayList();
        repayTrialLoanList.forEach(repayTrialLoan -> {
            RepayTrialRespBo trialRespBo = RepayTrialRespBo.builder()
                    .repayAmount(repayTrialLoan.getRepayAmount())
                    .stageOrderNo(repayTrialLoan.getBillNo())
                    .jointLoan(repayTrialLoan.getJointLoan())
                    .stagePlanTrialResultList(buildPlanTrial(repayTrialLoan.getBillNo(), repayTrialLoan.getRepayTrialTermList()))
                    .subOrderResultList(RepayMapping.INSTANCE.convertSubOrderResultList(repayTrialLoan.getSubRepayTrialLoanList()))
                    .build();
            repayTrialRespBoList.add(trialRespBo);
        });
        return repayTrialRespBoList;
    }

    /**
     * 构建试算结果分期明细
     * @param orderNo 订单号
     * @param repayTrialTermList 试算结果
     * @return 试算分期明细
     */
    private List<RepayTrialRespBo.StagePlanTrialResult> buildPlanTrial(String orderNo, List<RepayTrialTerm> repayTrialTermList) {

        List<RepayTrialRespBo.StagePlanTrialResult> stagePlanTrialResultList = Lists.newArrayList();
        repayTrialTermList.forEach(repayTrialTerm -> {
            RepayTrialRespBo.StagePlanTrialResult planTrialResult = RepayTrialRespBo.StagePlanTrialResult.builder()
                    .stageOrderNo(orderNo)
                    .stagePlanNo(repayTrialTerm.getTermId())
                    .stageNo(repayTrialTerm.getTermNo())
                    .repayAmount(repayTrialTerm.getRepayAmount())
                    .repayScene(repayTrialTerm.getRepayScene())
                    .build();
            //各成分明细-本次实还
            List<PlanComponentInfo> planComponentList = Lists.newArrayList();
            planComponentList.add(calComponentAmt(TermComponentType.PRINCIPAL,repayTrialTerm.getRepayPrincipal(),repayTrialTerm.getScheduledPrincipal()));
            planComponentList.add(calComponentAmt(TermComponentType.INTEREST,repayTrialTerm.getRepayInterest(),repayTrialTerm.getScheduledInterest()));
            planComponentList.add(calComponentAmt(TermComponentType.PENALTY,repayTrialTerm.getRepayPen(),repayTrialTerm.getScheduledPen()));
            planComponentList.add(calComponentAmt(TermComponentType.COMPOUND,repayTrialTerm.getRepayCompFee(),repayTrialTerm.getScheduledCompFee()));
            planComponentList.add(calComponentAmt(TermComponentType.LATE_FEE,repayTrialTerm.getRepayLateFee(),repayTrialTerm.getScheduledLateFee()));
            planComponentList.add(calComponentAmt(TermComponentType.ADV_SETTLE_FEE,repayTrialTerm.getRepayPreFee(),repayTrialTerm.getScheduledPreFee()));
            planComponentList.add(calComponentAmt(TermComponentType.GUARANTEE_FEE,repayTrialTerm.getRepayGuaranteeFee(),repayTrialTerm.getScheduledGuaranteeFee()));

            planTrialResult.setPlanComponentList(planComponentList);
            stagePlanTrialResultList.add(planTrialResult);
        });
        return stagePlanTrialResultList;
    }

    /**
     * 构建成分金额
     * @param componentType 成分枚举
     * @param repayAmt 还款金额
     * @param scheduledAmt 应还金额
     * @return 成分金额对象
     */
    private PlanComponentInfo calComponentAmt(TermComponentType componentType, Integer repayAmt, Integer scheduledAmt) {
        return PlanComponentInfo.builder().componentsEnum(componentType).repayAmount(repayAmt).scheduledAmount(scheduledAmt).build();
    }

    /**
     * 查询订单信息,并进行相关校验
     * @param repayApply 申请单
     * @return 订单信息
     */
    public List<RepayOrderBo> getStageOrderAndCheck(RepayApply repayApply){
        //订单号列表
        List<String> stageOrderNoList = repayApply.getStagePlanItemList().stream().map(RepayApplyStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        //转换为key:orderNo,value:planNoList
        Map<String, List<String>> planNoListByOrderNoMap = repayApply.getStagePlanItemList().stream().collect(Collectors.groupingBy(RepayApplyStagePlanItem::getStageOrderNo, Collectors.mapping(RepayApplyStagePlanItem::getStagePlanNo, Collectors.toList())));

        //获取核心订单明细
        List<RepayOrderBo> repayOrderBoList = getStageOrderInfo(repayApply.getUid(),planNoListByOrderNoMap,null);

        //校验订单信息
        checkStageOrderWrapper(Sets.newHashSet(stageOrderNoList), repayOrderBoList);

        return repayOrderBoList;
    }



    /**
     * 查询订单信息
     * @param uid 用户表示 必传
     * @param planNoListByOrderNoMap key:订单号，value:分期号列表，
     * @param statusList  状态列表 可空
     * @return 订单信息
     */
    public List<RepayOrderBo> getStageOrderInfo(String uid, Map<String,List<String>> planNoListByOrderNoMap, List<String> statusList) {
        TnqLoanQueryReq tnqLoanQueryReq = new TnqLoanQueryReq();
        tnqLoanQueryReq.setUid(uid);
        tnqLoanQueryReq.setLoanTermInfoList(buildTermInfo(planNoListByOrderNoMap));
        tnqLoanQueryReq.setLoanStatusList(statusList);
        TnqLoanQueryResp tnqLoanQueryResp = loanClient.lentLoanQuery(tnqLoanQueryReq);
        //校验响应
        checkResp(tnqLoanQueryResp);
        if(CollectionUtils.isEmpty(tnqLoanQueryResp.getLoanList())){
            throw REExceptionUtil.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }

        List<RepayOrderBo> repayOrderBoList = Lists.newArrayList();
        tnqLoanQueryResp.getLoanList().forEach(loanItem -> {
            RepayOrderBo repayOrderBo = RepayOrderBo.builder()
                    .uid(loanItem.getUid())
                    .stageOrderNo(loanItem.getBillNo())
                    .totalStage(loanItem.getLoanTerm())
                    .orderAmount(loanItem.getScheduledAmount())
                    .orderStatus(loanItem.getLoanStatus())
                    .orderExceedStatus(loanItem.getExceedStatus())
                    .guaranteeCompany(loanItem.getGuaranteeCompany())
//                    .firstInterestDate(loanItem.getApplyTime())
                    .payOffDate(loanItem.getPaidOutDate())
                    .productCd(loanItem.getProductCd())
                    .bank(loanItem.getBank())
                    .assetId(loanItem.getAssetId())
                    .channel(loanItem.getChannel())
                    .collaborativeEntity(loanItem.getCollaborativeEntity())
                    .jointLoan(loanItem.getJointLoan())
                    .build();

            repayOrderBo.setStagePlanList(buildPlanInfo(repayOrderBo,loanItem.getTermList()));
            repayOrderBoList.add(repayOrderBo);
        });
        return repayOrderBoList;
    }

    /**
     * 构建查询订单明细
     * @param planNoListByOrderNoMap 原始订单明细
     * @return 订单明细
     */
    private List<TnqLoanTermInfo> buildTermInfo(Map<String, List<String>> planNoListByOrderNoMap) {
        List<TnqLoanTermInfo> loanTermInfoList = Lists.newArrayList();
        planNoListByOrderNoMap.forEach((orderNo,planNoList) -> {
            TnqLoanTermInfo loanTermInfo = new TnqLoanTermInfo();
            loanTermInfo.setBillNo(orderNo);
            loanTermInfo.setTermIdList(planNoList);
            loanTermInfoList.add(loanTermInfo);
        });
        return loanTermInfoList;
    }

    /**
     * 构建分期信息
     * @param repayOrderBo 订单
     * @param termList 分期集合
     * @return 分期信息
     */
    private List<RepayOrderBo.StagePlan> buildPlanInfo(RepayOrderBo repayOrderBo, List<TermItem> termList) {

        List<RepayOrderBo.StagePlan> planList = Lists.newArrayList();
        termList.forEach(termItem -> {
            planList.add(RepayOrderBo.StagePlan.builder()
                    .stagePlanNo(termItem.getTermId())
                    .stageOrderNo(repayOrderBo.getStageOrderNo())
                    .stageNo(termItem.getTermNo())
                    .totalNo(repayOrderBo.getTotalStage())
                    .bank(repayOrderBo.getBank())
                    .assetId(repayOrderBo.getAssetId())
                    .lendStatus(termItem.getTermStatus())
                    .exceedStatus(termItem.getExceedStatus())
                    .repaymentDate(termItem.getRepaymentDate())
//                    .repaidAt(termItem.getPaidOutDate())
                    .amount(termItem.getScheduledAmount())
                    .leftAmount(termItem.getUnpaidAmount())
                    .principal(termItem.getScheduledPrincipal())
                    .leftPrincipal(termItem.getUnpaidPrincipal())
                    .interest(termItem.getScheduledInterest())
                    .leftInterest(termItem.getUnpaidInterest())
                    .guaranteeFee(termItem.getScheduledGuaranteeFee())
                    .leftGuaranteeFee(termItem.getUnpaidGuaranteeFee())
                    .pen(termItem.getScheduledPen())
                    .leftPen(termItem.getUnpaidPen())
                    .lateFee(termItem.getScheduledLateFee())
                    .leftLateFee(termItem.getUnpaidLateFee())
                    .preFee(termItem.getScheduledPreFee())
                    .leftPreFee(termItem.getUnpaidPreFee())
                    .build());
        });
        //如传入分期号，过滤出指定分期
        return planList;
    }


    /**
     * 订单信息校验
     * @param stageOrderNoSet 还款提交订单号
     * @param repayOrderBoList 核心返回信息信息
     */
    private void checkStageOrderWrapper(Set<String> stageOrderNoSet, List<RepayOrderBo> repayOrderBoList) {
        //空值校验
        if (CollectionUtils.isEmpty(repayOrderBoList) || stageOrderNoSet.size() != repayOrderBoList.size()) {
            throw REExceptionUtil.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        for (RepayOrderBo repayOrderBo : repayOrderBoList) {
            stageOrderNoSet.remove(repayOrderBo.getStageOrderNo());
        }
        if (CollectionUtils.isNotEmpty(stageOrderNoSet)) {
            throw REExceptionUtil.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
    }


    /**
     * 查询入账明细
     * @param uid 用户标识
     * @param repayApplyNo 还款申请流水号
     * @return 入账明细
     */
    @Deprecated
    public List<RepayIncomeDetail> getIncomeDetail(String uid,String repayApplyNo){
        RepayIncomeQueryReq repayIncomeQueryReq = new RepayIncomeQueryReq();
        repayIncomeQueryReq.setUid(uid);
        repayIncomeQueryReq.setRepaySerialNo(repayApplyNo);
        //查询
        RepayIncomeQueryResp repayIncomeQueryResp = repayClient.repayIncomeQuery(repayIncomeQueryReq);
        //响应校验
        checkResp(repayIncomeQueryResp);
        if(MapUtils.isEmpty(repayIncomeQueryResp.getRepayIncomeLoanMap())){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,repayApplyNo);
        }
        //入账明细转换
        List<RepayIncomeDetail> repayIncomeDetailList = Lists.newArrayList();
        repayIncomeQueryResp.getRepayIncomeLoanMap().forEach((deductBillNo,incomeLoanDetailList) -> {
            incomeLoanDetailList.forEach(loanDetailItem -> {
                loanDetailItem.getRepayIncomeTermList().forEach(planItem -> {
                    //各成分金额
                    List<PlanComponentInfo> planComponentList = Lists.newArrayList();
                    planComponentList.add(calComponentAmt(TermComponentType.PRINCIPAL,planItem.getRepayPrincipal(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.INTEREST,planItem.getRepayInterest(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.PENALTY,planItem.getRepayPen(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.COMPOUND,planItem.getRepayCompFee(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.LATE_FEE,planItem.getRepayLateFee(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.ADV_SETTLE_FEE,planItem.getRepayPreFee(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.GUARANTEE_FEE,planItem.getRepayGuaranteeFee(),null));

                    //入账明细
                    RepayIncomeDetail repayIncomeDetail = RepayIncomeDetail.builder()
                            .deductBillNo(deductBillNo)
                            .stageOrderNo(loanDetailItem.getBillNo())
                            .stagePlanNo(planItem.getTermId())
                            .stageNo(planItem.getTermNo())
                            .planComponentInfoList(planComponentList)
                            .build();
                    repayIncomeDetailList.add(repayIncomeDetail);
                });
            });
        });
        return repayIncomeDetailList;
    }

    /**
     * 构建订单信息
     * @param orderItemBoList 原始订单明细
     * @return 订单信息
     */
    private List<RepayIncomeLoan> buildIncomeOrderInfo(List<OrderItemBo> orderItemBoList) {
        List<RepayIncomeLoan> repayLoanList = Lists.newArrayList();
        orderItemBoList.forEach(orderItemBo -> {
            RepayIncomeLoan repayLoan = new RepayIncomeLoan();
            repayLoan.setBillNo(orderItemBo.getOrderNo());
            repayLoan.setRepayIncomeTermList(buildIncomePlanList(orderItemBo.getPlanItemBoList()));
            repayLoanList.add(repayLoan);
        });
        return repayLoanList;
    }

    /**
     * 构建分期信息
     * @param planItemList 原始分期明细
     * @return 分期信息
     */
    private List<RepayIncomeTerm> buildIncomePlanList(List<PlanItemBo> planItemList) {
        return planItemList.stream().map(item -> {
            RepayIncomeTerm repayTerm = new RepayIncomeTerm();
            repayTerm.setTermId(item.getPlanNo());
            repayTerm.setRepaySceneEnum(RepaySceneEnum.valueOf(item.getRepayScene()));
            return repayTerm;
        }).collect(Collectors.toList());
    }

    /**
     * 构建订单信息
     * @param stagePlanItemList 原始订单明细
     * @return 订单信息
     */
    private List<RepayLoan> buildOrderInfo(List<RepayApplyStagePlanItem> stagePlanItemList) {
        Map<String, List<RepayApplyStagePlanItem>> orderMap = stagePlanItemList.stream().collect(Collectors.groupingBy(RepayApplyStagePlanItem::getStageOrderNo));
        List<RepayLoan> repayLoanList = Lists.newArrayList();
        orderMap.forEach((orderNo,planItemList) -> {
            RepayLoan repayLoan = new RepayLoan();
            repayLoan.setBillNo(orderNo);
            repayLoan.setRepayTermList(buildPlanList(planItemList));
            repayLoanList.add(repayLoan);
        });
        return repayLoanList;
    }

    /**
     * 构建分期信息
     * @param planItemList 原始分期明细
     * @return 分期信息
     */
    private List<RepayTerm> buildPlanList(List<RepayApplyStagePlanItem> planItemList) {
        return planItemList.stream().map(item -> {
            RepayTerm repayTerm = new RepayTerm();
            repayTerm.setTermId(item.getStagePlanNo());
            return repayTerm;
        }).collect(Collectors.toList());
    }

    /**
     * 构建扣款类型
     * @param repayApply 还款申请
     * @return 扣款类型
     */
    private String buildDeductType(RepayApply repayApply) {
        if(RepayWay.isManualRepay(repayApply.getRepayWay())){
            return DeductType.MANUAL_REPAY.name();
        }
        return DeductType.OFFLINE_REPAY.name();
    }


    /**
     * 响应结果检验
     * @param resp 响应对象
     */
    private void checkResp(BaseResp resp) {
        if(resp == null || StringUtils.isBlank(resp.getRespCode())){
            throw REExceptionUtil.newServerException(ErrorCode.RPC_RESPONSE_ERROR,"返回信息缺失");
        }
        if(!RESP_CODE.equals(resp.getRespCode())){
            throw REExceptionUtil.newServerException(ErrorCode.RPC_RESPONSE_ERROR,resp.getRespDesc());
        }
    }

    /**
     * TC 记账
     * @param uid 用户表示
     * @param deductBillList 扣款单信息
     */
    public void deductIncome(String uid, List<DeductBill> deductBillList){
        //入参对象装换
        DeductReq deductReq = new DeductReq();
        deductReq.setUid(uid);
        deductReq.setDeductInfoList(buildDeductDetail(deductBillList));
        //通知记账
        DeductResp deductResp = deductClient.deductIncome(deductReq);
        //响应校验
        checkResp(deductResp);
    }



    /**
     * 查询入账明细
     * @param uid 用户标识
     * @param repayApplyNo 还款申请流水号
     * @param repayOrderBoList 订单信息
     * @return 入账明细
     */
    public List<IncomeOrderDetail> getIncomeDetail(String uid, String repayApplyNo, List<RepayOrderBo> repayOrderBoList) {
        RepayIncomeQueryReq repayIncomeQueryReq = new RepayIncomeQueryReq();
        repayIncomeQueryReq.setUid(uid);
        repayIncomeQueryReq.setRepaySerialNo(repayApplyNo);
        //查询
        RepayIncomeQueryResp repayIncomeQueryResp = repayClient.repayIncomeQuery(repayIncomeQueryReq);
        //响应校验
        checkResp(repayIncomeQueryResp);
        if(MapUtils.isEmpty(repayIncomeQueryResp.getRepayIncomeLoanMap())){
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,repayApplyNo);
        }
        Map<String, String> joinByOrderNoMap = repayOrderBoList.stream().collect(Collectors.toMap(RepayOrderBo::getStageOrderNo, RepayOrderBo::getJointLoan));
        //入账明细转换
        List<IncomeOrderDetail> repayIncomeDetailList = Lists.newArrayList();
        repayIncomeQueryResp.getRepayIncomeLoanMap().forEach((deductBillNo,incomeLoanDetailList) -> {
            incomeLoanDetailList.forEach(loanDetailItem -> {

                List<IncomePlanDetail> planDetailList = Lists.newArrayList();

                loanDetailItem.getRepayIncomeTermList().forEach(planItem -> {
                    //各成分金额
                    List<PlanComponentInfo> planComponentList = Lists.newArrayList();
                    planComponentList.add(calComponentAmt(TermComponentType.PRINCIPAL,planItem.getRepayPrincipal(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.INTEREST,planItem.getRepayInterest(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.PENALTY,planItem.getRepayPen(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.COMPOUND,planItem.getRepayCompFee(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.LATE_FEE,planItem.getRepayLateFee(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.ADV_SETTLE_FEE,planItem.getRepayPreFee(),null));
                    planComponentList.add(calComponentAmt(TermComponentType.GUARANTEE_FEE,planItem.getRepayGuaranteeFee(),null));

                    planDetailList.add(IncomePlanDetail.builder().stagePlanNo(planItem.getTermId()).stageNo(planItem.getTermNo()).planComponentInfoList(planComponentList).build());
                });
                String joinLoanTag = joinByOrderNoMap.get(loanDetailItem.getBillNo());

                //入账明细
                IncomeOrderDetail repayIncomeDetail = IncomeOrderDetail.builder()
                        .deductBillNo(deductBillNo)
                        .stageOrderNo(loanDetailItem.getBillNo())
                        .planDetailList(planDetailList)
                        .jointLoan(joinLoanTag)
                        .build();
                //联合贷订单加载子订单入账明细
                if(CommonConst.FLAG_Y.equals(joinLoanTag)){
                    repayIncomeDetail.setSubOrderDetailList(RepayMapping.INSTANCE.convertSubOrderDetails(loanDetailItem.getJointRepayIncomeLoanDetails()));
                }
                repayIncomeDetailList.add(repayIncomeDetail);
            });
        });
        return repayIncomeDetailList;
    }

}
