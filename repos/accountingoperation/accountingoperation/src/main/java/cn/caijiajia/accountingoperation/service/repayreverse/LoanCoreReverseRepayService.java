package cn.caijiajia.accountingoperation.service.repayreverse;

import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.accountingoperation.common.req.negotiateRepayment.NegotiateRepayQueryRecordReq;
import cn.caijiajia.accountingoperation.common.resp.negotiateRepayment.NegotiateRepayQueryRecordResp;
import cn.caijiajia.accountingoperation.integration.NegotiateRepayFeignClientProxy;
import cn.caijiajia.accountingoperation.integration.RangeType;
import cn.caijiajia.accountingoperation.integration.TnqBillClientProxy;
import cn.caijiajia.accountingoperation.service.impl.negotiateRepayment.NegotiateRepayServiceImpl;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.feecalculator.common.bo.*;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.req.repay.RepayReserveReq;
import cn.caijiajia.feecalculator.common.resp.repay.AdjustAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.RepayAmountInfoBo;
import cn.caijiajia.feecalculator.common.resp.repay.RepayReserveResp;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayDetail;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayOrder;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayPlan;
import cn.caijiajia.loan.common.req.repayreverse.ReverseRepayReq;
import cn.caijiajia.loan.common.resp.StageOrderPlanRepaymentAmountInfo;
import cn.caijiajia.loan.common.resp.repayreverse.ReverseRepayResp;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfoQueryReq;
import cn.caijiajia.loan.feignclient.constant.ErrorRspCode;
import cn.caijiajia.loan.feignclient.delegator.FeecalculatorEnhanceDelegator;
import cn.caijiajia.loan.feignclient.delegator.LoanCoreDelegator;
import cn.caijiajia.loan.feignclient.service.AccountEnhanceService;
import cn.caijiajia.loan.feignclient.service.ProxyCommonService;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loan.intergration.req.TFCRepayReq;
import cn.caijiajia.loan.intergration.req.TFCRepayRevokeReq;
import cn.caijiajia.loan.intergration.req.TNQOrderReq;
import cn.caijiajia.loan.intergration.resp.TFCRepayRevokeResp;
import cn.caijiajia.loan.intergration.resp.TNQOrderResp;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentQueryReq;
import cn.sunline.cls.own.service.api.tfm.proto.NegotiateRepaymentQueryResp;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.TFCRepayRevokeClient;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tfc.*;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnq.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tnq.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tnq.IncomePlanTrialFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.utils.LoanInfoMapping;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: loancore-还款冲销
 * @author: xiajiyun
 * @createDate: 2022-07-08 3:32 下午
 */
@Service
@Slf4j
public class LoanCoreReverseRepayService {

    @Autowired
    private FeecalculatorEnhanceDelegator feecalculatorEnhanceDelegator;
    @Autowired
    private LoanCoreDelegator loanCoreDelegator;
    @Autowired
    private StageOrderInfoService stageOrderInfoService;
    @Autowired
    private AccountEnhanceService accountEnhanceService;
    @Autowired
    private ProxyCommonService proxyCommonService;
    @Autowired
    private LoanCoreFeignClient loanCoreFeign;
    @Autowired
    private TFCRepayRevokeClient tfcRepayRevokeClient;
    @Autowired
    private OrderClient orderClient;
    @Autowired
    private TnqBillClientProxy tnqBillClientProxy;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;
    @Autowired
    private NegotiateRepayServiceImpl negotiateRepayService;


    /**
     * 冲销loancore
     * 这里是将防腐的冲销逻辑复制过来，由AO组装相关参数直接调用loancore冲销邋
     *
     * @param reverseRepayReq
     * @return
     */
    public ReverseRepayResp reverseRepay(ReverseRepayReq reverseRepayReq) {
        log.info("reverseRepayReq = {}", JSON.toJSONString(reverseRepayReq));
        //还款冲销校验
        validReverseRepayReq(reverseRepayReq);
        List<ReverseRepayDetail> repayDetails = reverseRepayReq.getRepayDetails();
        List<StageOrderPlanRepaymentAmountInfo> stageOrderPlanRepaymentAmountInfoList = Lists.newArrayList();
        List<TFCRepayRevokeRespFeign> repayRevokeRespList = Lists.newArrayList();
        repayDetails.forEach(reverseRepayDetail -> {
            //获取入账明细
            TNQOrderReqFeign tnqOrderReqFeign = new TNQOrderReqFeign();
            tnqOrderReqFeign.setExBizOrderId(reverseRepayDetail.getIncomeSerial());
            TNQOrderRespFeign tnqOrderRespFeign = orderClient.tnqOrder(tnqOrderReqFeign);

            List<LoanOrderItemFeign> orderList = tnqOrderRespFeign.getOrderList();
            List<IncomeOrderTrialFeign> tfcIncomeOrderTrialList = Lists.newArrayList();
            orderList.forEach(order->tfcIncomeOrderTrialList.add(JSONObject.parseObject(order.getRepayInfo(), IncomeOrderTrialFeign.class)));

            List<String> billNoList = reverseRepayDetail.getReverseRepayOrders().stream().map(ReverseRepayOrder::getOrderNo).collect(Collectors.toList());
            List<String> termIdList = Lists.newArrayList();
            reverseRepayDetail.getReverseRepayOrders().forEach(reverseRepayOrder -> termIdList.addAll(reverseRepayOrder.getReverseRepayPlans().stream().map(ReverseRepayPlan::getStagePlanNo).collect(Collectors.toList())));
            TnqBillRespFeignV2 respFeignV2 = tnqBillClientProxy.findByBillsV2(billNoList, RangeType.T);
            List<LoanInfoNewItemFeignV2> loanList = respFeignV2.getLoanList();
            List<StageOrderInfo> stageOrderInfos = stageOrderInfoService.queryStageOrderInfos(StageOrderInfoQueryReq.builder()
                    .uid(orderList.get(0).getUid())
                    .orderNos(billNoList)
                    .stagePlanNos(termIdList)
                    .includeStagePlan(true)
                    .build(), loanCoreFeign);
            //还款冲销试算
            RepayReserveResp repayReserveResp = reverseTrial(reverseRepayReq.getReverseSerial(), reverseRepayDetail, tfcIncomeOrderTrialList, loanList, termIdList);
            log.info("reserveTrial repayReserveResp = {}", JSON.toJSONString(repayReserveResp));
            //组装还款冲销请求
            TFCRepayRevokeReqFeign tfcRepayRevokeReqFeign = buildTfcRepayRevokeReqfeign(reverseRepayReq, repayReserveResp, orderList.get(0).getChannel());
            //还款冲销
            log.info("tfcRepayRevoke tfcRepayRevokeReqFeign = {}", JSON.toJSONString(tfcRepayRevokeReqFeign));
            repayRevokeRespList.add(tfcRepayRevokeClient.tfcRepayRevoke(tfcRepayRevokeReqFeign));

            stageOrderPlanRepaymentAmountInfoList.addAll(getRepaymentAmountInfoList(reverseRepayReq, stageOrderInfos, repayReserveResp));
        });
        if (repayRevokeRespList.stream().anyMatch(repayRevokeResp -> "S".equals(repayRevokeResp.getSuccessInd()))) {
            return ReverseRepayResp.builder()
                    .result("SUCCESS")
                    .msg("")
                    .reverseSerial(reverseRepayReq.getReverseSerial())
                    .repaymentAmountInfos(stageOrderPlanRepaymentAmountInfoList).build();
        }

        return ReverseRepayResp.builder()
                .result("FAILED")
                .msg("还款冲销失败！")
                .reverseSerial(reverseRepayReq.getReverseSerial())
                .repaymentAmountInfos(stageOrderPlanRepaymentAmountInfoList).build();
    }

    private List<StageOrderPlanRepaymentAmountInfo> getRepaymentAmountInfoList(ReverseRepayReq reverseRepayReq, List<StageOrderInfo> stageOrderInfos, RepayReserveResp repayReserveResp) {
        List<StageOrderPlanRepaymentAmountInfo> stageOrderPlanRepaymentAmountInfoList = Lists.newArrayList();
        // 获取冲销明细
        if (repayReserveResp == null || CollectionUtils.isEmpty(repayReserveResp.getIncomeOrderRevokeTrial())) {
            throw new CjjClientException(ErrorRspCode.ERR_CALL_LEND_TRIAL.getCode(), "还款冲销试算错误");
        }
        Map<String, List<ReservePlanBo>> reservePlanBoMaps = repayReserveResp.getIncomeOrderRevokeTrial().stream()
                .collect(Collectors.toMap(ReserveOrderBo::getBillNo, ReserveOrderBo::getIncomePlanRevokeTrial, (key1, key2) -> key2));
        Set<String> uids = stageOrderInfos.stream().map(StageOrderInfo::getUid).collect(Collectors.toSet());
        List<GetLimitResp> resps = accountEnhanceService.getAccounLimits(uids);
        stageOrderInfos.forEach(stageOrderInfo -> {
            String accountNo = proxyCommonService.getAccountNo(stageOrderInfo.getUid(), stageOrderInfo.getBusinessType(), stageOrderInfo.getChannel(), resps);
            StageOrderPlanRepaymentAmountInfo stageOrderPlanRepaymentAmountInfo = new StageOrderPlanRepaymentAmountInfo();
            List<ReservePlanBo> reservePlanBos = reservePlanBoMaps.get(stageOrderInfo.getOrderNo());
            if (CollectionUtils.isNotEmpty(reservePlanBos)) {
                Integer reversePrincipal = reservePlanBos.stream()
                        .filter(reservePlanBo -> reservePlanBo.getAdjustAmountInfoMap() != null)
                        .map(reservePlanBo -> reservePlanBo.getAdjustAmountInfoMap().entrySet())
                        .flatMap(Collection::stream)
                        .filter(entry -> ComponentsEnum.PRINCIPAL.name().equals(entry.getKey()))
                        .filter(entry -> entry.getValue() != null)
                        .mapToInt(entry -> entry.getValue().getRepayReserveValue())
                        .sum();
                stageOrderPlanRepaymentAmountInfo.setReversePrincipalAmount(reversePrincipal);
            }

            // 调用额度恢复接口时需要对 businessType 进行特殊处理。API_ASSET类型需要带上渠道参数。
            String heavyBusinessType = businessTypeBindUtil
                    .bindHeavyBusinessType(stageOrderInfo.getBusinessType(), stageOrderInfo.getChannel());
            stageOrderPlanRepaymentAmountInfo.setAccountNo(accountNo);
            stageOrderPlanRepaymentAmountInfo.setUid(stageOrderInfo.getUid());
            stageOrderPlanRepaymentAmountInfo.setBusinessType(heavyBusinessType);
            stageOrderPlanRepaymentAmountInfo.setOrderNo(stageOrderInfo.getOrderNo());
            stageOrderPlanRepaymentAmountInfo.setTransSerial(reverseRepayReq.getReverseSerial());
            stageOrderPlanRepaymentAmountInfoList.add(stageOrderPlanRepaymentAmountInfo);
        });
        return stageOrderPlanRepaymentAmountInfoList;
    }

    private TFCRepayRevokeReqFeign buildTfcRepayRevokeReqfeign(ReverseRepayReq reverseRepayReq, RepayReserveResp repayReserveResp, String channel){
        TFCRepayRevokeReqFeign tfcRepayRevokeReqFeign = new TFCRepayRevokeReqFeign();
        tfcRepayRevokeReqFeign.setAmount(repayReserveResp.getAmount());
        tfcRepayRevokeReqFeign.setChannel(channel);
        tfcRepayRevokeReqFeign.setExtBizOrderId(repayReserveResp.getExtBizOrderId());
        tfcRepayRevokeReqFeign.setRevokeBizOrderId(reverseRepayReq.getReverseSerial());

        List<IncomeOrderRevokeTrialFeign> incomeOrderRevokeTrials = Lists.newArrayList();
        repayReserveResp.getIncomeOrderRevokeTrial().forEach(incomeOrderBo -> {
            List<IncomePlanRevokeTrialFeign> incomePlanRevokeTrials = Lists.newArrayList();
            incomeOrderBo.getIncomePlanRevokeTrial().forEach(incomePlanBo -> {
                Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap = Maps.newHashMap();
                Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap = Maps.newHashMap();

                incomePlanBo.getAdjustAmountInfoMap().forEach((key, value) -> {
                    AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = new AdjustAmountInfoBoFeign();
                    adjustAmountInfoBoFeign.setPreValue(value.getPreValue());
                    adjustAmountInfoBoFeign.setPostValue(value.getPostValue());
                    adjustAmountInfoBoFeign.setChangeValue(value.getChangeValue());
                    adjustAmountInfoBoFeign.setPreLeftValue(value.getPreLeftValue());
                    adjustAmountInfoBoFeign.setPostLeftValue(value.getPostLeftValue());
                    adjustAmountInfoBoFeign.setChangeValue(value.getChangeValue());
                    adjustAmountInfoBoFeign.setRepayValue(value.getRepayReserveValue());

                    adjustAmountInfoBoFeign.setRepayCouponReverseValue(0);
                    adjustAmountInfoBoFeign.setRepayCouponDownValue(0);
                    adjustAmountInfoBoFeign.setReduceValue(0);

                    adjustAmountInfoMap.put(key,adjustAmountInfoBoFeign);
                });
                incomePlanBo.getSubAdjustAmountInfoMap().forEach((key, value) -> {
                    AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = new AdjustAmountInfoBoFeign();
                    adjustAmountInfoBoFeign.setPreValue(value.getPreValue());
                    adjustAmountInfoBoFeign.setPostValue(value.getPostValue());
                    adjustAmountInfoBoFeign.setChangeValue(value.getChangeValue());
                    adjustAmountInfoBoFeign.setPreLeftValue(value.getPreLeftValue());
                    adjustAmountInfoBoFeign.setPostLeftValue(value.getPostLeftValue());
                    adjustAmountInfoBoFeign.setChangeValue(value.getChangeValue());
                    adjustAmountInfoBoFeign.setRepayValue(value.getRepayReserveValue());

                    adjustAmountInfoBoFeign.setRepayCouponReverseValue(0);
                    adjustAmountInfoBoFeign.setRepayCouponDownValue(0);
                    adjustAmountInfoBoFeign.setReduceValue(0);

                    subAdjustAmountInfoMap.put(key,adjustAmountInfoBoFeign);
                });
                IncomePlanRevokeTrialFeign incomePlanRevokeTrialFeign = new IncomePlanRevokeTrialFeign();
                incomePlanRevokeTrialFeign.setTermId(incomePlanBo.getTermId());
                incomePlanRevokeTrialFeign.setStmtNo(incomePlanBo.getStmtNo());
                incomePlanRevokeTrialFeign.setAdjustAmountInfoMap(adjustAmountInfoMap);
                incomePlanRevokeTrialFeign.setSubAdjustAmountInfoMap(subAdjustAmountInfoMap);
                incomePlanRevokeTrials.add(incomePlanRevokeTrialFeign);
            });
            IncomeOrderRevokeTrialFeign incomeOrderRevokeTrialFeign = new IncomeOrderRevokeTrialFeign();
            incomeOrderRevokeTrialFeign.setBillNo(incomeOrderBo.getBillNo());
            incomeOrderRevokeTrialFeign.setStmtNo(incomeOrderBo.getStmtNo());
            incomeOrderRevokeTrialFeign.setRepayAmount(incomeOrderBo.getRepayAmount());
            incomeOrderRevokeTrialFeign.setIncomePlanRevokeTrial(incomePlanRevokeTrials);
            if (negotiateRepayService.checkOrderNegotiating(incomeOrderBo.getBillNo()) && CollectionUtils.isNotEmpty(incomeOrderBo.getNegotiatePlanBos())) {
                List<IncomeNegotiatePlanRevokeTrialFeign> incomeNegotiatePlanRevokeTrialFeigns = incomeOrderBo.getNegotiatePlanBos().stream().map(reserveNegotiatePlanBo -> {
                    IncomeNegotiatePlanRevokeTrialFeign incomeNegotiatePlanRevokeTrialFeign = new IncomeNegotiatePlanRevokeTrialFeign();
                    incomeNegotiatePlanRevokeTrialFeign.setTermNo(reserveNegotiatePlanBo.getTermNo());
                    incomeNegotiatePlanRevokeTrialFeign.setAmount(reserveNegotiatePlanBo.getAmount());
                    incomeNegotiatePlanRevokeTrialFeign.setRepayAmount(reserveNegotiatePlanBo.getReverseRepayAmt());
                    incomeNegotiatePlanRevokeTrialFeign.setLeftAmount(reserveNegotiatePlanBo.getLeftAmount());
                    return incomeNegotiatePlanRevokeTrialFeign;
                }).collect(Collectors.toList());
                incomeOrderRevokeTrialFeign.setIncomeNegotiatePlanRevokeTrial(incomeNegotiatePlanRevokeTrialFeigns);

            }
            incomeOrderRevokeTrials.add(incomeOrderRevokeTrialFeign);
        });
        tfcRepayRevokeReqFeign.setIncomeOrderRevokeTrial(incomeOrderRevokeTrials);
        return tfcRepayRevokeReqFeign;
    }

    private RepayReserveResp reverseTrial(String reverseSerial, ReverseRepayDetail reverseRepayDetail, List<IncomeOrderTrialFeign> tfcIncomeOrderTrialList, List<LoanInfoNewItemFeignV2> loanList, List<String> termIdList) {
        Map<String, Map<String, RepayAmountInfoBo>> stagePlanRepayAmountInfoMap = getRepayAmountInfoMap(tfcIncomeOrderTrialList, loanList, termIdList);
        Map<String, Map<String, RepayAmountInfoBo>> stagePlanRepaySubAmountInfoMap = getRepaySubAmountInfoMap(tfcIncomeOrderTrialList, loanList, termIdList);
        List<IncomeOrderBo> incomeOrderTrialList = Lists.newArrayList();
        reverseRepayDetail.getReverseRepayOrders().forEach(reverseRepayOrder -> {
            List<IncomePlanBo> incomePlanTrialList = Lists.newArrayList();
            AtomicInteger orderRepayAmount = new AtomicInteger(0);
            IncomeOrderTrialFeign tfcIncomeOrderTrial = tfcIncomeOrderTrialList.stream().filter(incomeOrderTrial -> reverseRepayOrder.getOrderNo().equals(incomeOrderTrial.getBillNo())).findFirst().orElse(new IncomeOrderTrialFeign());
            reverseRepayOrder.getReverseRepayPlans().forEach(reverseRepayPlan -> {
                IncomePlanTrialFeign tfcIncomePlanTrial = tfcIncomeOrderTrial.getIncomePlanTrialList().stream().filter(incomePlanTrial -> reverseRepayPlan.getStagePlanNo().equals(incomePlanTrial.getTermId())).findFirst().orElse(new IncomePlanTrialFeign());
                incomePlanTrialList.add(IncomePlanBo.builder()
                        .termId(reverseRepayPlan.getStagePlanNo())
                        .stmtNo(tfcIncomePlanTrial.getStmtNo())
                        .repayAmountInfoMap(stagePlanRepayAmountInfoMap.get(reverseRepayPlan.getStagePlanNo()))
                        .subRepayAmountInfoMap(stagePlanRepaySubAmountInfoMap.get(reverseRepayPlan.getStagePlanNo()))
                        .repayAmount(Integer.valueOf(tfcIncomePlanTrial.getRepayAmount().toString()))
                        .build());
                orderRepayAmount.updateAndGet(v -> v + Integer.parseInt(tfcIncomePlanTrial.getRepayAmount().toString()));
            });
            IncomeOrderBo incomeOrderBo = IncomeOrderBo.builder()
                    .billNo(reverseRepayOrder.getOrderNo())
                    .incomePlanTrialList(incomePlanTrialList)
                    .repayAmount(orderRepayAmount.get())
                    .stmtNo(tfcIncomeOrderTrial.getStmtNo())
                    .build();
            LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillClientProxy.findByUidBill(null, reverseRepayOrder.getOrderNo(), RangeType.T);
            List<IncomeNegotiatePlanTrialFeign> incomeNegotiatePlanTrialList = tfcIncomeOrderTrial.getIncomeNegotiatePlanTrialList();
            if (negotiateRepayService.checkOrderNegotiating(loanInfoNewItemFeignV2) && CollectionUtils.isNotEmpty(incomeNegotiatePlanTrialList)) {
                Checker.checkAndThrowException(CollectionUtils.isEmpty(loanInfoNewItemFeignV2.getNegotiateStagePlanList()), "协商还款分期计划为空");
                Map<Integer, LoanTermNegotiateItemFeign> termNoNegotiateItemMap = loanInfoNewItemFeignV2.getNegotiateStagePlanList().stream()
                        .collect(Collectors.toMap(LoanTermNegotiateItemFeign::getTermNo, Function.identity()));
                List<IncomeNegotiatePlanTrialFeign> incomeNegotiatePlanTrialFeigns = incomeNegotiatePlanTrialList.stream().map(incomeNegotiatePlanTrial -> {
                    LoanTermNegotiateItemFeign loanTermNegotiateItemFeign = termNoNegotiateItemMap.get(incomeNegotiatePlanTrial.getTermNo());
                    IncomeNegotiatePlanTrialFeign incomeNegotiatePlanTrialFeign = new IncomeNegotiatePlanTrialFeign();
                    incomeNegotiatePlanTrialFeign.setTermNo(incomeNegotiatePlanTrial.getTermNo());
                    incomeNegotiatePlanTrialFeign.setAmount(incomeNegotiatePlanTrial.getAmount());
                    incomeNegotiatePlanTrialFeign.setRepayAmount(incomeNegotiatePlanTrial.getRepayAmount());
                    incomeNegotiatePlanTrialFeign.setLeftAmount(loanTermNegotiateItemFeign.getUnPaidAmt());
                    return incomeNegotiatePlanTrialFeign;
                }).collect(Collectors.toList());
                incomeOrderBo.setIncomeNegotiatePlanTrialList(incomeNegotiatePlanTrialFeigns);
            }
            incomeOrderTrialList.add(incomeOrderBo);
        });
        RepayReserveReq req = RepayReserveReq.builder()
                .amount(incomeOrderTrialList.stream().mapToInt(IncomeOrderBo::getRepayAmount).sum())
                .extBizOrderId(reverseRepayDetail.getIncomeSerial())
                .incomeOrderTrialList(incomeOrderTrialList)
                .revokeBizOrderId(reverseSerial)
                .build();
        log.info("reserveTrial req = {}", JSON.toJSONString(req));
        return feecalculatorEnhanceDelegator.reserveTrial(req);
    }

    private Map<String, Map<String, RepayAmountInfoBo>> getRepayAmountInfoMap(List<IncomeOrderTrialFeign> tfcIncomeOrderTrialList, List<LoanInfoNewItemFeignV2> loanList, List<String> termIdList) {
        Map<String, Map<String, AdjustAmountInfoBoFeign>> stagePlanAdjustAmountInfoMap = Maps.newHashMap();
        tfcIncomeOrderTrialList.forEach(incomeOrderTrial -> incomeOrderTrial.getIncomePlanTrialList().forEach(incomePlanTrial -> {
            stagePlanAdjustAmountInfoMap.put(incomePlanTrial.getTermId(), incomePlanTrial.getAdjustAmountInfoMap());
        }));

        Map<String, Map<String, RepayAmountInfoBo>> stagePlanRepayAmountInfoMap = Maps.newHashMap();
        loanList.forEach(loan -> loan.getTermList().stream()
                .filter(planInfo -> termIdList.contains(planInfo.getTermId()))
                .forEach(planInfo -> {
                    Map<String, RepayAmountInfoBo> repayAmountInfoMap = Maps.newHashMap();
                    repayAmountInfoMap.put(ComponentsEnum.AMOUNT.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getTermSchdTotalAmt(planInfo))
                                .leftAmount(LoanInfoMapping.getTermLeftAmt(planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.AMOUNT.name()).getRepayValue())
                                .build());
                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.PRINCIPAL.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.PRINCIPAL.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.PRINCIPAL.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PRINCIPAL, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PRINCIPAL, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.PRINCIPAL.name()).getRepayValue())
                                .build());
                    }
                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.FEE.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.FEE.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.FEE.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.INTEREST, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.INTEREST, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.FEE.name()).getRepayValue())
                                .build());
                    }
                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.WARRANTY_FEE.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.WARRANTY_FEE.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.WARRANTY_FEE.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.GUARANTEE_FEE, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.GUARANTEE_FEE, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.WARRANTY_FEE.name()).getRepayValue())
                                .build());
                    }
                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.AMC_FEE.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.AMC_FEE.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.AMC_FEE.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.AMC_FEE, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.AMC_FEE, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.AMC_FEE.name()).getRepayValue())
                                .build());
                    }

                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.INTEREST.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.INTEREST.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.INTEREST.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.PENALTY, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.PENALTY, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.INTEREST.name()).getRepayValue())
                                .build());
                    }

                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.LATE_FEE.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.LATE_FEE.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.LATE_FEE.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.LATE_FEE, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.LATE_FEE, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.LATE_FEE.name()).getRepayValue())
                                .build());
                    }

                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.EARLY_SETTLE_FEE.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.EARLY_SETTLE_FEE.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.EARLY_SETTLE_FEE.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.ADV_SETTLE_FEE, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.ADV_SETTLE_FEE, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.EARLY_SETTLE_FEE.name()).getRepayValue())
                                .build());
                    }

                    if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.COMPOUND_INTEREST.name()) != null
                            && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.COMPOUND_INTEREST.name()).getRepayValue() != 0) {
                        repayAmountInfoMap.put(ComponentsEnum.COMPOUND_INTEREST.name(), RepayAmountInfoBo.builder()
                                .amount(LoanInfoMapping.getBnpSchdTotalAmt(BnpTypeEnum.COMPOUND, planInfo))
                                .leftAmount(LoanInfoMapping.getBnpLeftAmt(BnpTypeEnum.COMPOUND, planInfo))
                                .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(ComponentsEnum.COMPOUND_INTEREST.name()).getRepayValue())
                                .build());
                    }
                    stagePlanRepayAmountInfoMap.put(planInfo.getTermId(), repayAmountInfoMap);
                }));
        return stagePlanRepayAmountInfoMap;
    }

    private Map<String, Map<String, RepayAmountInfoBo>> getRepaySubAmountInfoMap(List<IncomeOrderTrialFeign> tfcIncomeOrderTrialList, List<LoanInfoNewItemFeignV2> loanList, List<String> termIdList) {
        Map<String, Map<String, AdjustAmountInfoBoFeign>> stagePlanAdjustAmountInfoMap = Maps.newHashMap();
        tfcIncomeOrderTrialList.forEach(incomeOrderTrial -> incomeOrderTrial.getIncomePlanTrialList().forEach(incomePlanTrial -> {
            stagePlanAdjustAmountInfoMap.put(incomePlanTrial.getTermId(), incomePlanTrial.getSubAdjustAmountInfoMap());
        }));
        Map<String, Map<String, RepayAmountInfoBo>> stagePlanRepayAmountInfoMap = Maps.newHashMap();
        loanList.forEach(loan -> loan.getTermList().stream()
                .filter(planInfo-> termIdList.contains(planInfo.getTermId()))
                .forEach(planInfo->{
                    Map<String, RepayAmountInfoBo> repayAmountInfoMap = Maps.newHashMap();
                    if(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()) != null) {
                        if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(SubComponentsEnum.WARRANTY_FEE_IN.name()) != null
                                && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(SubComponentsEnum.WARRANTY_FEE_IN.name()).getRepayValue() != 0) {
                            repayAmountInfoMap.put(SubComponentsEnum.WARRANTY_FEE_IN.name(), RepayAmountInfoBo.builder()
                                    .amount(LoanInfoMapping.getSubBnpSchdTotalAmt(SubBnpTypeEnum.GUARANTEE_FEE_IN, planInfo))
                                    .leftAmount(LoanInfoMapping.getSubBnpLeftAmt(SubBnpTypeEnum.GUARANTEE_FEE_IN, planInfo))
                                    .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(SubComponentsEnum.WARRANTY_FEE_IN.name()).getRepayValue())
                                    .build());
                        }
                        if (stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(SubComponentsEnum.WARRANTY_FEE_OUT.name()) != null
                                && stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(SubComponentsEnum.WARRANTY_FEE_OUT.name()).getRepayValue() != 0) {
                            repayAmountInfoMap.put(SubComponentsEnum.WARRANTY_FEE_OUT.name(), RepayAmountInfoBo.builder()
                                    .amount(LoanInfoMapping.getSubBnpSchdTotalAmt(SubBnpTypeEnum.GUARANTEE_FEE_OUT, planInfo))
                                    .leftAmount(LoanInfoMapping.getSubBnpLeftAmt(SubBnpTypeEnum.GUARANTEE_FEE_OUT, planInfo))
                                    .repayValue(stagePlanAdjustAmountInfoMap.get(planInfo.getTermId()).get(SubComponentsEnum.WARRANTY_FEE_OUT.name()).getRepayValue())
                                    .build());
                        }
                    }
                    stagePlanRepayAmountInfoMap.put(planInfo.getTermId(), repayAmountInfoMap);
                }));
        return stagePlanRepayAmountInfoMap;
    }

    private void validReverseRepayReq(ReverseRepayReq reverseRepayReq) {
        List<ReverseRepayDetail> repayDetails = reverseRepayReq.getRepayDetails();
        repayDetails.forEach(reverseRepayDetail -> {
            List<ReverseRepayOrder> reverseRepayOrders = reverseRepayDetail.getReverseRepayOrders();
            List<String> orderNos = reverseRepayOrders.stream().map(ReverseRepayOrder::getOrderNo).distinct().collect(Collectors.toList());
            if (reverseRepayOrders.size() != orderNos.size()) {
                throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "冲销工单订单号重复");
            }

            reverseRepayOrders.forEach(reverseRepayOrder -> {
                List<ReverseRepayPlan> reverseRepayPlans = reverseRepayOrder.getReverseRepayPlans();
                List<String> planNos = reverseRepayPlans.stream().map(ReverseRepayPlan::getStagePlanNo).distinct().collect(Collectors.toList());
                if (reverseRepayPlans.size() != planNos.size()) {
                    throw new CjjClientException(GlobalErrorResponseConstants.REQUEST_ERROR_CODE, "冲销工单订单分期号重复");
                }
            });
        });
    }


}
