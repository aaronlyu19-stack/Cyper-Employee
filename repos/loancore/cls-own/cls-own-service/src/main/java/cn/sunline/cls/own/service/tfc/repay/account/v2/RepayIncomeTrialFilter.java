package cn.sunline.cls.own.service.tfc.repay.account.v2;

import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.v3.bo.OrderConfigsBo;
import cn.caijiajia.feecalculator.common.v3.bo.OverPay;
import cn.caijiajia.feecalculator.common.v3.req.*;
import cn.caijiajia.feecalculator.common.v3.resp.*;
import cn.sunline.cls.base.facility.context.IncomeInfo;
import cn.sunline.cls.base.facility.context.RepayClsLoanInfo;
import cn.sunline.cls.base.facility.logmonitor.LogMonitorUtils;
import cn.sunline.cls.base.facility.util.BeanCopyUtil;
import cn.sunline.cls.base.service.tfc.RepayIncomeService;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsStmt;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.AdjustAmountInfoBo;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomeOrderTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.IncomePlanTrial;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.*;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.v2.RepayLoanInfo.RepayTermInfo;
import cn.sunline.cls.param.constants.BucketConstants;
import cn.sunline.cls.param.constants.ShuHeBucketConstants;
import cn.sunline.cls.param.enums.LogMonitorKey;
import cn.sunline.cls.param.enums.RepayExtraKey;
import cn.sunline.common.StringUtils;
import cn.sunline.feignclient.config.LoanCoreClientConfig;
import cn.sunline.yer.dictionary.enums.SuccessType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import cn.sunline.cls.base.service.context.repay.ClsRepayContext;
import cn.sunline.cls.own.service.delegator.FeecalculatorEnhanceDelegator;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款入账试算
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/10
 */
public class RepayIncomeTrialFilter extends AbstractProcessFilter<ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp>> {

    private Logger log = LoggerFactory.getLogger(RepayIncomeTrialFilter.class);

    @Autowired
    private FeecalculatorEnhanceDelegator feecalculatorDelegator;
    @Autowired
    private LogMonitorUtils logMonitorUtils;
    @Autowired
    private RepayIncomeService repayIncomeService;
    @Autowired
    private LoanCoreClientConfig loanCoreClientConfig;

    private static final String INCOME = "INCOME";

    @Override
    public ExecuteStatus process(ClsRepayContext<RepayIncomeV2Req, RepayIncomeV2Resp> context) {
        RepayIncomeV2Req req = context.getReqInfo();

        try {
            List<RepaymentDetail> repaymentDetails = req.getRepaymentDetails();
            if (CollectionUtils.isEmpty(repaymentDetails)) {
                // 获取入账试算结果
                RepaymentTrialRespV3 repaymentTrialRespV3 = null;
                RepayIncomeTrial repayIncomeTrial = new RepayIncomeTrial();

                List<IncomeDetail> incomeDetails = req.getIncomeDetails();
                Boolean incomeTrial = req.getIncomeTrial();
                List<ClsStmt> repayStmts = context.getRepayStmts();
                if (CollectionUtils.isNotEmpty(repayStmts)) {
                    // 账单制试算
                    BillRepaymentTrialReq billRepaymentTrialReq = buildBillRepaymentTrialReq(req, incomeDetails, repayStmts);
                    if (incomeTrial) {
                        repayIncomeTrial.setBillRepaymentTrialReq(billRepaymentTrialReq);
                    } else {
                        billRepaymentTrialReq.setFlowScene(INCOME);
                        billRepaymentTrialReq.setBizSerialNo(req.getOrigExtBizOrderId());
                        BillRepaymentTrialResp billRepaymentTrialResp = feecalculatorDelegator.billRepayTrial(billRepaymentTrialReq);
                        if (billRepaymentTrialResp != null && CollectionUtils.isNotEmpty(billRepaymentTrialResp.getCouponRepaymentTrialResps())) {
                            repaymentTrialRespV3 = billRepaymentTrialResp.getCouponRepaymentTrialResps().stream()
                                    .filter(couponRepaymentTrialResp -> req.getRepayCoupon() == null || couponRepaymentTrialResp.getCoupon().getCouponId().equals(req.getRepayCoupon().getCouponId()))
                                    .map(CouponRepaymentTrialResp::getRepaymentTrialRespV3)
                                    .findFirst().orElse(null);
                        }
                    }
                } else {
                    // 订单制试算
                    RepaymentTrialReqV3 repaymentTrialReqV3 = buildRepaymentTrialReqV3(req, incomeDetails);
                    if (incomeTrial) {
                        repayIncomeTrial.setRepaymentTrialReqV3(repaymentTrialReqV3);
                    } else {
                        repaymentTrialReqV3.setFlowScene(INCOME);
                        repaymentTrialReqV3.setBizSerialNo(req.getOrigExtBizOrderId());
                        repaymentTrialRespV3 = feecalculatorDelegator.repayTrial(repaymentTrialReqV3);
                    }
                }
                if (incomeTrial) {
                    context.getRespInfo().setRespCode(RespCode.S_000.name());
                    context.getRespInfo().setRespDesc(RespCode.S_000.getDesc() + "[试算校验成功]");
                    context.getRespInfo().setSuccessInd(SuccessType.N.name());
                    context.getRespInfo().setRepayIncomeTrial(repayIncomeTrial);
                    return ExecuteStatus.STOP;
                }

                if (repaymentTrialRespV3 == null || CollectionUtils.isEmpty(repaymentTrialRespV3.getRepaymentDetailByDeducts())) {
                    RespCode.E_400.exception(String.format("流水号:%s,入账试算错误", req.getOrigExtBizOrderId()));
                }

                String orderResultMapLog = JSON.toJSONString(repaymentTrialRespV3.getOrderResultMap());
                log.info("repaymentTrialRespV3 orderResultMapLog:{}", orderResultMapLog);

                // 获取还款详情
                List<RepaymentDetailByDeduct> repaymentDetailByDeducts = repaymentTrialRespV3.getRepaymentDetailByDeducts();
                repaymentDetails = convertRepayDetail(repaymentDetailByDeducts);
                req.setRepaymentLoanResults(convertOrderResultMap(repaymentTrialRespV3.getOrderResultMap()));
            }
            String repaymentDetailsLog = JSON.toJSONString(repaymentDetails);
            log.info("repaymentDetails:{}", repaymentDetailsLog);
            Map<String, RepaymentDetail> repaymentDetailByDeductsGroup = repaymentDetails.stream().collect(Collectors.toMap(RepaymentDetail::getBizSerial, repaymentDetail -> repaymentDetail));
            List<IncomeInfo> incomeInfos = context.getIncomeInfos();
            if (CollectionUtils.isEmpty(incomeInfos)) {
                RespCode.E_400.exception(String.format("流水号:%s,入账信息为空", req.getOrigExtBizOrderId()));
            }
            for (IncomeInfo incomeInfo : incomeInfos) {
                if (!repaymentDetailByDeductsGroup.containsKey(incomeInfo.getExtBizOrderId())) {
                    RespCode.E_400.exception(String.format("流水号:%s,试算详情错误", req.getOrigExtBizOrderId()));
                }
                RepaymentDetail repaymentDetail = repaymentDetailByDeductsGroup.get(incomeInfo.getExtBizOrderId());
                checkRepaymentDetail(repaymentDetail);
                incomeInfo.setIncomeOrderTrials(repaymentDetail.getRepaymentOrderInfos());
            }
            //校验订单与分期应还本金是否一致
            grayCheckBillPrincipal(context.getRepayLoanInfos(), incomeInfos);
            return ExecuteStatus.CONTINUE;

        } catch (ProcessException e) {
            log.warn("RepayIncomeTrialFilter occur ProcessException", e);
            context.getRespInfo().setRespCode(e.getErrorCode());
            context.getRespInfo().setRespDesc(e.getMessage());
            context.getRespInfo().setSuccessInd(SuccessType.N.name());
            return ExecuteStatus.STOP;
        }
    }

    /**
     * 灰度校验
     * @param repayLoanInfos
     * @param incomeInfos
     */
    private void grayCheckBillPrincipal(List<RepayClsLoanInfo> repayLoanInfos, List<IncomeInfo> incomeInfos){
        if (!loanCoreClientConfig.getRepayIncomeGrayConfig().getAmountGraySwitch()){
            try {
                checkBillPrincipal(repayLoanInfos, incomeInfos);
            }catch (Exception ex){
                log.warn("grayCheckBillPrincipal ex：{}", ex.getMessage());
            }
        }else {
            checkBillPrincipal(repayLoanInfos, incomeInfos);
        }
    }

    /**
     * 校验订单与分期应还本金是否一致
     * @param repayLoanInfos
     * @param incomeInfos
     */
    private void checkBillPrincipal(List<RepayClsLoanInfo> repayLoanInfos, List<IncomeInfo> incomeInfos){
        List<List<IncomeOrderTrial>> list = incomeInfos.stream().map(IncomeInfo::getIncomeOrderTrials).collect(Collectors.toList());
        Map<String, Map<String, BigDecimal>> map = repayIncomeService.convertTermAmount(list, BucketConstants.PRINCIPAL);

        List<ClsLoan> clsLoans = repayLoanInfos.stream().map(RepayClsLoanInfo::getRepayClsLoan).collect(Collectors.toList());
        repayIncomeService.checkBillPrincipal(map, clsLoans);
    }

    /**
     * 校验试算返回金额
     * @param repaymentDetail
     */
    private void checkRepaymentDetail(RepaymentDetail repaymentDetail) {
        List<IncomeOrderTrial> repaymentOrderInfos = repaymentDetail.getRepaymentOrderInfos();
        if (CollectionUtils.isNotEmpty(repaymentOrderInfos)) {
            List<IncomePlanTrial> incomePlanTrials = repaymentOrderInfos.stream()
                    .filter(incomeOrderTrial -> CollectionUtils.isNotEmpty(incomeOrderTrial.getIncomePlanTrialList()))
                    .map(IncomeOrderTrial::getIncomePlanTrialList).flatMap(Collection::parallelStream).collect(Collectors.toList());
            boolean anyMatch = incomePlanTrials.stream()
                    .filter(incomePlanTrial -> incomePlanTrial.getAdjustAmountInfoMap() != null)
                    .map(IncomePlanTrial::getAdjustAmountInfoMap)
                    .anyMatch(this::checkAdjustAmountInfoBoMap);
            if (anyMatch) {
                logMonitorUtils.logMonitor(LogMonitorKey.REPAY_TRIAL_AMT_ERROR, "还款试算返回金额错误");
                RespCode.E_400.exception(String.format("流水号:%s,还款试算返回金额错误", repaymentDetail.getBizSerial()));
            }
        }
    }


    private boolean checkAdjustAmountInfoBoMap(Map<String, AdjustAmountInfoBo> stringAdjustAmountInfoBoMap) {
        Collection<AdjustAmountInfoBo> values = stringAdjustAmountInfoBoMap.values();
        for (AdjustAmountInfoBo adjustAmountInfo : values) {
            if (lessThanZero(adjustAmountInfo.getPostValue())
                    || lessThanZero(adjustAmountInfo.getPostLeftValue())
//                    || lessThanZero((adjustAmountInfo.getRepayCouponDownValue()))
                    || lessThanZero(adjustAmountInfo.getRepayCouponReverseValue())
                    || lessThanZero(adjustAmountInfo.getRepayValue())
                    || ObjectUtils.defaultIfNull(adjustAmountInfo.getPostRebateValue(), 0) < 0) {
                return true;
            }
        }
        return false;
    }

    private boolean lessThanZero(BigDecimal value) {
        if (value == null) {
            return false;
        }
        return value.compareTo(BigDecimal.ZERO) < 0;
    }


    /**
     * 试算RepaymentDetailByDeduct对象映射RepaymentDetail
     *
     * @param repaymentDetailByDeducts
     * @return
     */
    private List<RepaymentDetail> convertRepayDetail(List<RepaymentDetailByDeduct> repaymentDetailByDeducts) {
        Gson gson = new Gson();
        return gson.fromJson(gson.toJson(repaymentDetailByDeducts), new TypeToken<List<RepaymentDetail>>() {
        }.getType());
    }

    /**
     * 试算orderResultMap映射为repaymentLoanResultMap
     * @param orderResultMap
     * @return
     */
    private Map<String,RepaymentLoanResult> convertOrderResultMap(Map<String, RepaymentOrderResult> orderResultMap) {
        if(MapUtils.isEmpty(orderResultMap)){
            return Maps.newHashMap();
        }
        return orderResultMap.values().stream()
                .map(this::convertOrderResult)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(RepaymentLoanResult::getBillNo, Function.identity()));
    }

    /**
     * 试算orderResult映射为RepaymentLoanResult
     * @param orderResult
     * @return
     */
    private RepaymentLoanResult convertOrderResult(RepaymentOrderResult orderResult){
        if(Objects.isNull(orderResult)){
            return null;
        }
        return RepaymentLoanResult.builder()
                .billNo(orderResult.getOrderNo())
                .orderSettleRate(orderResult.getOrderSettleRate())
                .orderLimitAmt(orderResult.getOrderLimitAmt())
                .refundAmount(orderResult.getRefundAmount())
                .recalculateStagePlan(orderResult.isRecalculateStagePlan())
                .build();
    }

    /**
     * 构建订单制入账试算请求
     *
     * @param req
     * @param incomeDetails
     * @return
     */
    private RepaymentTrialReqV3 buildRepaymentTrialReqV3(RepayIncomeV2Req req, List<IncomeDetail> incomeDetails) {
        RepaymentTrialReqV3 repaymentTrialReqV3 = new RepaymentTrialReqV3();
        repaymentTrialReqV3.setRepayDate(req.getRepayDate());
        repaymentTrialReqV3.setTrialType(TrialTypeEnum.BY_AMOUNT);
        repaymentTrialReqV3.setTrialScene(TrialSceneEnum.INCOME.name());
        repaymentTrialReqV3.setTrialDeducts(convertTrialDeduct(incomeDetails));
        repaymentTrialReqV3.setRepayAmount(req.getTotalAmount());
        repaymentTrialReqV3.setUid(req.getUid());
        Map<String, OrderConfigsBo> orderConfigsBoMap = req.getOrderConfigsBoMap();
        if (orderConfigsBoMap != null) {
            repaymentTrialReqV3.setRepayTrialConfigsMap(JSONObject.parseObject(JSONObject.toJSONString(orderConfigsBoMap)));
        }
        repaymentTrialReqV3.setOrderList(buildRepaymentOrder(req));
        Map<String, String> repayExtraInfo = req.getRepayExtraInfo();
        if (repayExtraInfo != null) {
            List<String> extraKey = RepayExtraKey.REPAY_INCOME_TRIAL.getExtraKey();
            Map<String, String> repayIncomeTrial = Maps.newHashMap();
            for (String key : extraKey) {
                repayIncomeTrial.put(key, repayExtraInfo.get(key));
            }
            repaymentTrialReqV3.setExtraInfo(JSONObject.parseObject(JSONObject.toJSONString(repayIncomeTrial)));
        }

        return repaymentTrialReqV3;
    }

    /**
     * 构建账单制入账试算请求
     *
     * @param req
     * @param incomeDetails
     * @param repayStmts
     * @return
     */
    private BillRepaymentTrialReq buildBillRepaymentTrialReq(RepayIncomeV2Req req, List<IncomeDetail> incomeDetails, List<ClsStmt> repayStmts) {
        BillRepaymentTrialReq billRepaymentTrialReq = new BillRepaymentTrialReq();
        billRepaymentTrialReq.setRepayDate(req.getRepayDate());
        billRepaymentTrialReq.setTrialType(TrialTypeEnum.BY_AMOUNT);
        billRepaymentTrialReq.setFlowScene("INCOME");
        billRepaymentTrialReq.setTrialDeducts(convertTrialDeduct(incomeDetails));
        billRepaymentTrialReq.setRepayAmount(req.getTotalAmount());
        billRepaymentTrialReq.setTrialScene(TrialSceneEnum.INCOME.name());
        billRepaymentTrialReq.setUid(req.getUid());
        billRepaymentTrialReq.setStmtNos(repayStmts.stream().map(ClsStmt::getStmtNo).collect(Collectors.toList()));
        OverPay overPay = new OverPay();
        overPay.setAvailableAmount(req.getOverPayAmount());
        billRepaymentTrialReq.setOverPay(overPay);
        Map<String, String> repayExtraInfo = req.getRepayExtraInfo();
        if (repayExtraInfo != null) {
            List<String> extraKey = RepayExtraKey.REPAY_INCOME_TRIAL.getExtraKey();
            Map<String, String> repayIncomeTrial = Maps.newHashMap();
            for (String key : extraKey) {
                repayIncomeTrial.put(key, repayExtraInfo.get(key));
            }
            billRepaymentTrialReq.setExtraInfo(JSONObject.parseObject(JSONObject.toJSONString(repayIncomeTrial)));
        }
        Map<String, OrderConfigsBo> orderConfigsBoMap = req.getOrderConfigsBoMap();
        if (orderConfigsBoMap != null) {
            billRepaymentTrialReq.setRepayTrialConfigsMap(JSONObject.parseObject(JSONObject.toJSONString(orderConfigsBoMap)));
        }
        if (req.getRepayCoupon() != null) {
            billRepaymentTrialReq.setCoupons(Lists.newArrayList(req.getRepayCoupon()));
        }
        billRepaymentTrialReq.setOrderList(buildRepaymentOrder(req));

        return billRepaymentTrialReq;
    }

    /**
     * 映射试算RepaymentOrder
     *
     * @param req
     * @return
     */
    private List<RepaymentOrderV3> buildRepaymentOrder(RepayIncomeV2Req req) {
        List<RepayLoanInfo> repayLoanInfos = req.getRepayLoanInfos();
        if (CollectionUtils.isNotEmpty(repayLoanInfos)) {
            List<RepaymentOrderV3> repaymentOrderV3s = Lists.newArrayList();
            for (RepayLoanInfo repayLoanInfo : repayLoanInfos) {
                RepaymentOrderV3 repaymentOrderV3 = new RepaymentOrderV3();
                repaymentOrderV3.setOrderNo(repayLoanInfo.getBillNo());
                repaymentOrderV3.setUid(req.getUid());
                repaymentOrderV3.setRepayStagePlanList(convertRepayStagePlan(repayLoanInfo.getRepayTermInfos()));
                repaymentOrderV3.setRepaySceneExtInfoMap(convertRepaySceneExtInfo(repayLoanInfo.getRepaySceneExtInfoMap()));
                repaymentOrderV3.setBankRepayPlans(repayLoanInfo.getBankRepayPlans());
                repaymentOrderV3.setFundTag(repayLoanInfo.getFundTag());
                repaymentOrderV3s.add(repaymentOrderV3);
            }
            return repaymentOrderV3s;
        }
        return null;
    }

    private Map<String, OrderExtInfoByScene> convertRepaySceneExtInfo(Map<String, RepayLoanInfo.OrderExtInfoByScene> repaySceneExtInfoMap) {
        if (repaySceneExtInfoMap == null) {
            return null;
        }
        return repaySceneExtInfoMap.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> BeanCopyUtil.depthCopy(entry.getValue(), OrderExtInfoByScene.class)));
    }

    /**
     * 映射试算RepaymentStagePlan
     *
     * @param repayTermInfos
     * @return
     */
    private List<RepaymentStagePlanV3> convertRepayStagePlan(List<RepayTermInfo> repayTermInfos) {
        List<RepaymentStagePlanV3> repaymentStagePlanV3s = Lists.newArrayList();
        for (RepayTermInfo repayTermInfo : repayTermInfos) {
            RepaymentStagePlanV3 repaymentStagePlanV3 = new RepaymentStagePlanV3();
            repaymentStagePlanV3.setStagePlanNo(repayTermInfo.getTermId());
            repaymentStagePlanV3.setStageNo(repayTermInfo.getTermNo());
            repaymentStagePlanV3s.add(repaymentStagePlanV3);
        }
        return repaymentStagePlanV3s;
    }

    /**
     * 转换试算单
     *
     * @param incomeDetail
     * @return
     */
    private List<TrialDeduct> convertTrialDeduct(List<IncomeDetail> incomeDetail) {
        List<TrialDeduct> trialDeducts = Lists.newArrayList();
        for (IncomeDetail detail : incomeDetail) {
            TrialDeduct trialDeduct = new TrialDeduct();
            trialDeduct.setBizSerial(detail.getExtBizOrderId());
            trialDeduct.setTrialAmount(detail.getRepayAmount());
            trialDeduct.setTrialComponents(detail.getTrialComponents());
            trialDeduct.setTrialSubComponents(detail.getTrialSubComponents());
            trialDeduct.setOrder(detail.getIncomeNo());
            trialDeduct.setDeductType(detail.getDeductType());
            trialDeducts.add(trialDeduct);
        }
        return trialDeducts;
    }

}
