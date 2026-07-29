package cn.caijiajia.repayengine.service.refund.impl;

import cn.sunline.feignclient.model.arch.LoanArchRollbackRespFeign;
import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import cn.caijiajia.accountbalance.common.resp.TransLogResp;
import cn.caijiajia.accountbalance.feignclient.DebitAccountFeignClient;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.feecalculator.common.v2.bo.RepayStagePlanBo;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialOrderV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialOrderResp;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.common.req.MerchPayReq;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.paymentcore.common.constant.PayBizTypeCode;
import cn.caijiajia.paymentcore.common.constant.PayTradeHandleStatus;
import cn.caijiajia.paymentcore.common.req.PayReq;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.response.DefaultDebitCardResp;
import cn.caijiajia.paymentengine.feignclient.CardDataFeignClient;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import cn.caijiajia.repayengine.client.feign.*;
import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.req.RefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.api.resp.RefundApplyResp;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.RefundType;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bill.refund.RefundExtInfoCode;
import cn.caijiajia.repayengine.domain.bo.UserRealInfo;
import cn.caijiajia.repayengine.domain.bo.refund.RefundInvokerResponse;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.impl.LoanCoreQueryServiceImpl;
import cn.caijiajia.repayengine.service.refund.RefundService;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service("refundService")
@Slf4j
public class RefundServiceImpl implements RefundService {

    private static final String REFUND_BIZ_CODE = "repay_refund";

    private static final String REFUND_DESC = "还呗还款返现";
    private static final String TRANS_CHANNEL_FINAL_TIME = "transChannelFinalTime";

    @Autowired
    DebitAccountFeignClient debitAccountFeignClient;
    @Autowired
    private PaymentCoreClient paymentCoreClient;
    @Autowired
    private PaymentClient paymentClient;
    @Autowired
    private AccountClient accountClient;
    @Autowired
    private PersonasClient personasClient;
    @Autowired
    private CardClient cardClient;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private FeecalculatorClient feecalculatorClient;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private IRefundBillService refundBillService;
    @Autowired
    private LoanCoreQueryServiceImpl loanCoreQueryService;
    @Autowired
    private LoanClient loanClient;
    @Autowired
    private CardDataFeignClient cardDataFeignClient;
    @Autowired
    private LoanCoreClient loanCoreClient;


    @Override
    public RefundInvokerResponse repayRefund(RefundBill refundBill) {
        RefundInvokerResponse refundInvokerResponse = RefundInvokerResponse.builder()
                .refundStatus(RefundStatus.PRE_REFUND).build();
        try {
            if (PayType.DEBIT_CARD.name().equals(refundBill.getPayType())) {
                MerchPayResultResp merchPayResultResp = paymentClient.merchPayV2(buildMerchPayReq(refundBill));
                JSONObject extendJsonObject = ObjectUtils.isNotEmpty(merchPayResultResp.getExtend()) ? merchPayResultResp.getExtend() : new JSONObject();
                refundInvokerResponse.setRefundStatus(convertRefundStatus4DebitCardRefund(merchPayResultResp.getSpecialStatus()));
                refundInvokerResponse.setRefundTime(ObjectUtils.defaultIfNull(extendJsonObject.getDate(TRANS_CHANNEL_FINAL_TIME), DateUtil.toDate(LocalDateTime.now())));
                refundInvokerResponse.setRefundDesc(merchPayResultResp.getMessage());
                return refundInvokerResponse;
            }
            if (AccountTypeEnum.DEBIT.name().equals(refundBill.getPayType())) {
                refundBill.setIncomeSerialNo(UUID.randomUUID().toString());
                BalanceResp balanceResp = accountClient.userRecharge(refundBill.getCardNo(), refundBill.getPayType(), refundBill.getRefundAmount(), refundBill.getIncomeSerialNo());
                refundInvokerResponse.setRefundTime(balanceResp.getTransDate());
                refundInvokerResponse.setRefundStatus(RefundStatus.REFUND_SUCCESS);
                refundInvokerResponse.setRefundDesc(balanceResp.getAvailableBalance() + "/" + balanceResp.getAvailableLimit());
            }
        } catch (HttpClientException | CjjClientException e) {
            refundInvokerResponse.setRefundStatus(RefundStatus.REFUNDING);
            refundInvokerResponse.setRefundDesc(e.getMessage());
        }
        return refundInvokerResponse;
    }

    @Override
    public RefundInvokerResponse queryRefundStatus(RefundBill refundBill) {
        RefundInvokerResponse refundInvokerResponse = RefundInvokerResponse.builder().build();
        try {
            if (PayType.DEBIT_CARD.name().equals(refundBill.getPayType())) {

                SearchLogForm searchLogForm = new SearchLogForm();
                searchLogForm.setBizSerial(refundBill.getIncomeSerialNo());
                cn.caijiajia.payment.common.resp.TransLogResp transLogResp = paymentClient.searchLogV2(searchLogForm);
                refundInvokerResponse.setRefundStatus(convertRefundStatus4DebitCardRefund(transLogResp.getResult()));
                JSONObject extendJsonObject = ObjectUtils.isNotEmpty(transLogResp.getExtend()) ? transLogResp.getExtend() : new JSONObject();
                refundInvokerResponse.setRefundTime(extendJsonObject.getDate(TRANS_CHANNEL_FINAL_TIME));
                refundInvokerResponse.setRefundDesc(transLogResp.getMessage());
                return refundInvokerResponse;
            }
            if (AccountTypeEnum.DEBIT.name().equals(refundBill.getPayType())) {
                TransLogResp transLogResp = debitAccountFeignClient.searchTransLog(refundBill.getIncomeSerialNo());
                if (transLogResp == null) {
                    refundInvokerResponse.setRefundStatus(RefundStatus.REFUND_FAILED);
                    refundInvokerResponse.setRefundDesc(ErrorCode.NO_TRANSACTION_FOUND_IN_ACCOUNT_BALANCE.getMsg());
                    return refundInvokerResponse;
                }
                refundInvokerResponse.setRefundStatus(RefundStatus.REFUND_SUCCESS);
                refundInvokerResponse.setRefundTime(transLogResp.getTransDate());
                refundInvokerResponse.setRefundDesc(RefundStatus.REFUND_SUCCESS.getCaption());
                return refundInvokerResponse;
            }
        } catch (Exception e) {
            log.warn("[queryResultService]调用paymentCoreClient.queryPayResult异常, req:" + JSON.toJSONString(refundBill), e);
            refundInvokerResponse.setRefundStatus(RefundStatus.REFUND_FAILED);
            refundInvokerResponse.setRefundDesc(e.getMessage());
        }
        return refundInvokerResponse;
    }


    @Override
    public RefundApplyResp refundApply(RefundApplyReq req) {
        // 幂等检查：通过refundSerNo查询是否已存在退款记录
        List<RefundBill> existBills = refundBillService.getByRefundBillNo(req.getRefundSerNo());
        if (CollectionUtils.isNotEmpty(existBills)) {
            RefundBill existBill = existBills.get(0);
            log.info("通用退款幂等命中, refundSerNo={}, refundStatus={}", req.getRefundSerNo(), existBill.getRefundStatus());
            return RefundApplyResp.builder()
                    .orderNo(req.getOrderNo())
                    .refundResult(toResultStatus(existBill.getRefundStatus()))
                    .refundSerNo(existBill.getRefundBillNo())
                    .build();
        }

        // 转为批量调用
        BatchRefundApplyReq batchReq = BatchRefundApplyReq.builder()
                .uid(req.getUid())
                .refundSerNo(req.getRefundSerNo())
                .requestSource(req.getRequestSource())
                .refundScene(req.getRefundScene())
                .refundItems(Lists.newArrayList(
                        BatchRefundApplyReq.BatchRefundItem.builder()
                                .orderNo(req.getOrderNo())
                                .refundAmount(req.getRefundAmount())
                                .refundOnly(req.getRefundOnly())
                                .build()))
                .build();
        BatchRefundApplyResp batchResp = doBatchRefundApply(batchReq);
        BatchRefundApplyResp.BatchRefundItemResp itemResp = batchResp.getResults().get(0);
        return RefundApplyResp.builder()
                .orderNo(itemResp.getOrderNo())
                .refundResult(itemResp.getRefundResult())
                .refundSerNo(batchResp.getRefundSerNo())
                .failReason(itemResp.getFailReason())
                .build();
    }

    @Override
    public BatchRefundApplyResp batchRefundApply(BatchRefundApplyReq req) {
        // 幂等检查：批量按订单号查询退款记录，内存匹配refundBillNo前缀
        // 多订单时实际入库的refundBillNo是 refundSerNo_0、refundSerNo_1，用原始refundSerNo精确查无法命中
        List<String> orderNos = req.getRefundItems().stream()
                .map(BatchRefundApplyReq.BatchRefundItem::getOrderNo)
                .collect(Collectors.toList());
        List<RefundBill> existBills = refundBillService.getByUidAndStageOrderNos(req.getUid(), orderNos);
        List<RefundBill> matchedBills = existBills.stream()
                .filter(bill -> bill.getRefundBillNo() != null && bill.getRefundBillNo().startsWith(req.getRefundSerNo()))
                .collect(Collectors.toList());
        if (!matchedBills.isEmpty()) {
            if (matchedBills.size() != req.getRefundItems().size()) {
                log.error("批量退款幂等部分命中, refundSerNo={}, matchedSize={}, expectedSize={}",
                        req.getRefundSerNo(), matchedBills.size(), req.getRefundItems().size());
                throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR,
                        String.format("批量退款幂等部分命中, refundSerNo=%s, 已处理%d笔, 请求%d笔, 请勿更换订单重试",
                                req.getRefundSerNo(), matchedBills.size(), req.getRefundItems().size()));
            }
            log.info("批量退款幂等命中, refundSerNo={}, matchedSize={}", req.getRefundSerNo(), matchedBills.size());
            List<BatchRefundApplyResp.BatchRefundItemResp> results = matchedBills.stream()
                    .map(bill -> BatchRefundApplyResp.BatchRefundItemResp.builder()
                            .orderNo(bill.getStageOrderNo())
                            .refundResult(toResultStatus(bill.getRefundStatus()))
                            .build())
                    .collect(Collectors.toList());
            return BatchRefundApplyResp.builder()
                    .refundSerNo(req.getRefundSerNo())
                    .results(results)
                    .build();
        }
        return doBatchRefundApply(req);
    }

    /**
     * 批量退款核心逻辑：批量查询订单、批量归档回滚、批量试算，逐笔初始化退款记录和记账
     * <p>
     * 注意：批量退款支持部分成功。每笔订单独立处理，单笔失败不影响其他笔继续执行。
     * 调用方需根据返回结果中每笔的 refundResult 判断各自状态，对失败的笔做相应处理。
     * </p>
     */
    private BatchRefundApplyResp doBatchRefundApply(BatchRefundApplyReq req) {
        log.info("批量退款申请, uid={}, refundSerNo={}, itemSize={}", req.getUid(), req.getRefundSerNo(), req.getRefundItems().size());

        List<String> orderNos = req.getRefundItems().stream()
                .map(BatchRefundApplyReq.BatchRefundItem::getOrderNo)
                .collect(Collectors.toList());

        // 构建orderNo -> refundAmount的映射
        Map<String, Integer> orderRefundAmountMap = req.getRefundItems().stream()
                .filter(item -> item.getRefundAmount() != null)
                .collect(Collectors.toMap(BatchRefundApplyReq.BatchRefundItem::getOrderNo, BatchRefundApplyReq.BatchRefundItem::getRefundAmount, (v1, v2) -> v1));

        // 仅退款的笔，校验退款金额必传
        for (BatchRefundApplyReq.BatchRefundItem item : req.getRefundItems()) {
            if (BooleanUtils.isTrue(item.getRefundOnly()) && item.getRefundAmount() == null) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR,
                        String.format("仅退款模式下退款金额必传, orderNo=%s", item.getOrderNo()));
            }
        }

        // 1. 校验是否存在退款中的订单
        List<RefundBill> existBills = refundBillService.getByUidAndStageOrderNos(req.getUid(), orderNos);
        List<String> refundingOrderNos = existBills.stream()
                .filter(bill -> RefundStatus.INIT.equals(bill.getRefundStatus())
                        || RefundStatus.PRE_REFUND.equals(bill.getRefundStatus())
                        || RefundStatus.REFUNDING.equals(bill.getRefundStatus()))
                .map(RefundBill::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(refundingOrderNos)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR,
                    String.format("订单正在退款中, 请勿重复提交, orderNos=%s", String.join(",", refundingOrderNos)));
        }

        // 2. 批量查询订单
        List<StageOrderWrapper> stageOrderList = loanCoreQueryService.listStagePlanInfoV2(req.getUid(), orderNos);
        if (CollectionUtils.isEmpty(stageOrderList)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY,
                    String.format("订单不存在: %s", String.join(",", orderNos)));
        }

        // 3. 批量归档回滚
        List<String> archivedOrderNos = stageOrderList.stream()
                .filter(s -> BooleanUtils.isTrue(s.getIsHbaseSource()))
                .map(StageOrderWrapper::getStageOrderNo)
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(archivedOrderNos)) {
            LoanArchRollbackRespFeign rollbackResp = loanCoreClient.loanArchRollback(req.getUid(), archivedOrderNos);
            if (!rollbackResp.isSuccess()) {
                log.error("归档回滚失败, uid={}, orderNos={}, failDetails={}", req.getUid(), archivedOrderNos, JSON.toJSONString(rollbackResp.getFailDetails()));
                throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR,
                        String.format("归档回滚失败, orderNos=%s", String.join(",", archivedOrderNos)));
            }
        }

        // 4. 批量退款试算（仅对非仅退款的笔进行试算）
        Map<String, Boolean> orderRefundOnlyMap = req.getRefundItems().stream()
                .collect(Collectors.toMap(BatchRefundApplyReq.BatchRefundItem::getOrderNo, item -> BooleanUtils.isTrue(item.getRefundOnly()), (v1, v2) -> v1));
        List<StageOrderWrapper> needTrialOrders = stageOrderList.stream()
                .filter(s -> !BooleanUtils.isTrue(orderRefundOnlyMap.get(s.getStageOrderNo())))
                .collect(Collectors.toList());
        Map<String, RefundTrialOrderResp> trialRespMap = CollectionUtils.isNotEmpty(needTrialOrders)
                ? batchRefundTrial(req.getRefundSerNo(), needTrialOrders)
                : Maps.newHashMap();

        // 5. 逐笔处理：初始化退款记录、触发事件、loancore记账
        Map<String, StageOrderWrapper> stageOrderMap = stageOrderList.stream()
                .collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, java.util.function.Function.identity()));

        List<BatchRefundApplyResp.BatchRefundItemResp> results = new ArrayList<>();
        for (int i = 0; i < req.getRefundItems().size(); i++) {
            BatchRefundApplyReq.BatchRefundItem item = req.getRefundItems().get(i);
            boolean itemRefundOnly = BooleanUtils.isTrue(item.getRefundOnly());
            String itemRefundSerNo = req.getRefundItems().size() == 1
                    ? req.getRefundSerNo()
                    : req.getRefundSerNo() + "_" + i;
            try {
                StageOrderWrapper stageOrderWrapper = stageOrderMap.get(item.getOrderNo());
                if (stageOrderWrapper == null) {
                    throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY,
                            String.format("订单不存在: %s", item.getOrderNo()));
                }

                // 构建单笔请求用于获取退款金额和初始化
                RefundApplyReq singleReq = RefundApplyReq.builder()
                        .uid(req.getUid())
                        .orderNo(item.getOrderNo())
                        .refundAmount(orderRefundAmountMap.get(item.getOrderNo()))
                        .refundSerNo(itemRefundSerNo)
                        .requestSource(req.getRequestSource())
                        .refundScene(req.getRefundScene())
                        .refundOnly(item.getRefundOnly())
                        .build();

                Integer finalRefundAmount;
                RefundBill refundBill;
                if (itemRefundOnly) {
                    finalRefundAmount = fetchRefundAmountForRefundOnly(singleReq, stageOrderWrapper);
                    refundBill = initRefundBillForRefundOnly(singleReq, finalRefundAmount, stageOrderWrapper);
                } else {
                    RefundTrialOrderResp trialResp = trialRespMap.get(item.getOrderNo());
                    if (trialResp == null) {
                        throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_TRIAL_FAILED, "退款试算失败");
                    }
                    finalRefundAmount = fetchRefundAmount(singleReq, trialResp, stageOrderWrapper);
                    refundBill = initRefundBill(singleReq, finalRefundAmount, stageOrderWrapper, trialResp);
                }

                refundBillService.initRefundBillEvent(refundBill);

                // 仅退款模式不推送loancore记应退
                if (!itemRefundOnly) {
                    executeLoanCoreRefund(refundBill);
                }

                results.add(BatchRefundApplyResp.BatchRefundItemResp.builder()
                        .orderNo(item.getOrderNo())
                        .refundResult(toResultStatus(refundBill.getRefundStatus()))
                        .build());
            } catch (Exception e) {
                log.error("批量退款单笔处理失败, orderNo={}, refundSerNo={}", item.getOrderNo(), itemRefundSerNo, e);
                String errorMsg = e.getMessage();
                if (e instanceof CjjClientException) {
                    errorMsg = ((CjjClientException) e).getDeveloperMessage();
                }
                results.add(BatchRefundApplyResp.BatchRefundItemResp.builder()
                        .orderNo(item.getOrderNo())
                        .refundResult(RefundResultStatus.FAILURE)
                        .failReason(StringUtils.left(errorMsg, 200))
                        .build());
            }
        }

        return BatchRefundApplyResp.builder()
                .refundSerNo(req.getRefundSerNo())
                .results(results)
                .build();
    }

    @Override
    public void executeLoanCoreRefund(RefundBill refundBill) {
        try {
            RefundIncomeReq refundIncomeReq = RefundIncomeReq.builder()
                    .requestSerial(UUID.randomUUID().toString())
                    .orderNo(refundBill.getStageOrderNo())
                    .refundAmount(refundBill.getRefundAmount())
                    .requestType(RefundIncomeReq.RequestEnum.APPLY)
                    .refundChannel(PayType.DEBIT_CARD.name())
                    .repaySerNo(refundBill.getRefundBillNo())
                    .build();
            loanClient.orderRefundIncome(refundIncomeReq);
        } catch (Exception e) {
            log.error("通用退款loancore应退记账异常, refundSerNo={}", refundBill.getRefundBillNo(), e);
            String failDesc = "loancore应退记账异常: " + StringUtils.left(e.getMessage(), 128);
            refundBillService.failRefundBillAndEvent(refundBill.getRefundBillNo(), failDesc, CommonConst.REPAY_ENGINE);
            refundBill.setRefundStatus(RefundStatus.REFUND_FAILED);
            refundBill.setRefundDesc(failDesc);
        }
    }

    @Override
    public RefundTrialOrderResp refundTrial(String repayApplyNo, StageOrderWrapper stageOrder) {
        Map<String, RefundTrialOrderResp> resultMap = batchRefundTrial(repayApplyNo, Lists.newArrayList(stageOrder));
        return resultMap.get(stageOrder.getStageOrderNo());
    }

    /**
     * 批量退款试算，支持多订单一次调用feecalculator
     *
     * @return orderNo -> RefundTrialOrderResp 的映射
     */
    private Map<String, RefundTrialOrderResp> batchRefundTrial(String repayApplyNo, List<StageOrderWrapper> stageOrderList) {
        try {
            List<RefundTrialOrderV2> refundTrialOrders = stageOrderList.stream().map(stageOrder -> {
                RefundTrialOrderV2 refundTrialOrder = new RefundTrialOrderV2();
                refundTrialOrder.setOrderNo(stageOrder.getStageOrderNo());
                refundTrialOrder.setAnnualFeeRate(NumberUtils.divide100(stageOrder.getAnnualFeeRate()));
                refundTrialOrder.setFirstInterestDate(stageOrder.getFirstInterestDate());
                refundTrialOrder.setRepayDate(stageOrder.getPayOffDate());
                refundTrialOrder.setTotalStage(stageOrder.getTotalStage());
                refundTrialOrder.setPrincipal(stageOrder.getPrincipal());
                refundTrialOrder.setBank(stageOrder.getBank().name());
                refundTrialOrder.setAssetId(stageOrder.getAssetId());
                refundTrialOrder.setIsBill(stageOrder.getBillOrder());
                refundTrialOrder.setProductCd(stageOrder.getProductCd());
                refundTrialOrder.setCalculatorVersion(stageOrder.getCalculatorVersion());
                refundTrialOrder.setSettleConfigs(stageOrder.getSettleConfigs());
                refundTrialOrder.setRefundedAmount(stageOrder.getRefundedAmt());
                refundTrialOrder.setOriginalStagePlans(ConvertUtils.convertByMapper(stageOrder.getPlanInfoList(), RepayStagePlanBo.class, modelMapper));
                return refundTrialOrder;
            }).collect(Collectors.toList());

            RefundTrialReqV2 refundTrialReq = new RefundTrialReqV2();
            refundTrialReq.setRepaySerial(repayApplyNo);
            refundTrialReq.setRepayStageOrders(refundTrialOrders);

            RefundTrialRespV2 refundTrialResp = feecalculatorClient.refundTrialV2(refundTrialReq);

            if (refundTrialResp == null || CollectionUtils.isEmpty(refundTrialResp.getOrderRespList())) {
                return Maps.newHashMap();
            }
            return refundTrialResp.getOrderRespList().stream()
                    .collect(Collectors.toMap(RefundTrialOrderResp::getOrderNo, java.util.function.Function.identity()));
        } catch (Exception e) {
            log.warn("批量退款试算异常", e);
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_TRIAL_FAILED,
                    String.format("退款试算异常, refundSerNo=%s", repayApplyNo));
        }
    }

    @Override
    public RefundBill initRefundBill(RefundApplyReq req, Integer finalRefundAmount, StageOrderWrapper stageOrderWrapper, RefundTrialOrderResp refundTrialOrderResp) {
        // 构建ext_info
        JSONObject extInfoJson = new JSONObject();
        if (StringUtils.isNotBlank(req.getRequestSource())) {
            extInfoJson.put(RefundExtInfoCode.REQUEST_SOURCE.getKey(), req.getRequestSource());
        }
        if (req.getRefundScene() != null) {
            extInfoJson.put(RefundExtInfoCode.REFUND_SCENE.getKey(), req.getRefundScene().name());
        }
        return RefundBill.builder()
                .refundBillNo(req.getRefundSerNo())
                .repayApplyNo(req.getRefundSerNo())
                .repayentBillNo(req.getRefundSerNo())
                .uid(req.getUid())
                .stageOrderNo(req.getOrderNo())
                .refundType(RefundType.REPAY_REFUND.name())
                .refundAmount(finalRefundAmount)
                .refundStatus(RefundStatus.INIT)
                .refundDesc(RefundType.REPAY_REFUND.getCaption())
                .assetBank(stageOrderWrapper.getBank().name())
                .assetId(stageOrderWrapper.getAssetId())
                .payType(PayType.DEBIT_CARD.name())
                .cardNo(getDefaultRefundCard(stageOrderWrapper))
                .refundXamount(refundTrialOrderResp.getThroughInterestRefundAmount())
                .refundYamount(refundTrialOrderResp.getNotThroughInterestRefundAmount())
                .refundSwitch(Optional.ofNullable(refundTrialOrderResp.getRefundFlag()).map(Object::toString).orElse(null))
                .extInfo(extInfoJson.toJSONString())
                .createBy(CommonConst.REPAY_ENGINE)
                .updateBy(CommonConst.REPAY_ENGINE)
                .build();
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 获取退款金额
     */
    private Integer fetchRefundAmount(RefundApplyReq req, RefundTrialOrderResp refundTrialOrderResp, StageOrderWrapper stageOrderWrapper) {
        Integer finalRefundAmount;
        Integer trialRefundAmount = refundTrialOrderResp.getRefundAmount();
        if (req.getRefundAmount() == null) {
            // 未传退款金额，直接使用试算金额
            finalRefundAmount = trialRefundAmount;
        } else {
            // 传了退款金额，校验是否一致
            if (!req.getRefundAmount().equals(trialRefundAmount)) {
                throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_AMOUNT_MISMATCH,
                        String.format("退款金额不一致，传入: %s，试算: %s", req.getRefundAmount(), trialRefundAmount));
            }
            finalRefundAmount = req.getRefundAmount();
        }
        // 校验退款金额
        if (!Boolean.TRUE.equals(refundTrialOrderResp.getRefundFlag())) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_TRIAL_FAILED, "资金配置中心退款开关配置为关闭");
        }
        if (finalRefundAmount == null || finalRefundAmount <= 0) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_AMOUNT_ERROR,
                    String.format("退款金额不合法, 退款金额: %s", finalRefundAmount));
        }
        if (finalRefundAmount < refundTrialOrderResp.getMinRefundLimit()) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_AMOUNT_ERROR,
                    String.format("退款金额小于资金配置中心可退款金额下限, 退款金额: %s, 可退款金额下限: %s", finalRefundAmount, refundTrialOrderResp.getMinRefundLimit()));
        }
        final Integer repayRefundableAmt = Optional.ofNullable(stageOrderWrapper.getRepayRefundableAmt()).orElse(0);
        final Integer totalRefundableAmt = Optional.ofNullable(stageOrderWrapper.getTotalRefundableAmt()).orElse(0);
        final Integer rebateRefundableAmt = Optional.ofNullable(stageOrderWrapper.getRebateRefundableAmt()).orElse(0);
        // 剩余可退金额 = 总可退金额 - 已通过还款退回的金额 - 已通过返利退回的金额，即仅校验退款通道的可退额度
        if (finalRefundAmount > (totalRefundableAmt-repayRefundableAmt-rebateRefundableAmt)) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_AMOUNT_ERROR,
                    String.format("退款金额大于订单剩余可退金额, 退款金额: %s, 剩余可退金额: %s", finalRefundAmount, totalRefundableAmt-repayRefundableAmt-rebateRefundableAmt));
        }
        return finalRefundAmount;
    }

    /**
     * 仅退款模式：获取并校验退款金额
     * 跳过试算金额校验、退款开关校验、退款下限校验，仅校验金额合法性和可退金额上限
     */
    private Integer fetchRefundAmountForRefundOnly(RefundApplyReq req, StageOrderWrapper stageOrderWrapper) {
        Integer finalRefundAmount = req.getRefundAmount();
        if (finalRefundAmount == null || finalRefundAmount <= 0) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_AMOUNT_ERROR,
                    String.format("仅退款模式下退款金额不合法, 退款金额: %s", finalRefundAmount));
        }
        final Integer totalRefundableAmt = Optional.ofNullable(stageOrderWrapper.getTotalRefundableAmt()).orElse(0);
        if (finalRefundAmount > totalRefundableAmt) {
            throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.REFUND_AMOUNT_ERROR,
                    String.format("退款金额大于订单应退未退金额, 退款金额: %s, 应退未退金额: %s", finalRefundAmount, totalRefundableAmt));
        }
        return finalRefundAmount;
    }

    /**
     * 仅退款模式：初始化退款账单（无试算结果，X/Y金额为0）
     */
    private RefundBill initRefundBillForRefundOnly(RefundApplyReq req, Integer finalRefundAmount, StageOrderWrapper stageOrderWrapper) {
        JSONObject extInfoJson = new JSONObject();
        if (StringUtils.isNotBlank(req.getRequestSource())) {
            extInfoJson.put(RefundExtInfoCode.REQUEST_SOURCE.getKey(), req.getRequestSource());
        }
        if (req.getRefundScene() != null) {
            extInfoJson.put(RefundExtInfoCode.REFUND_SCENE.getKey(), req.getRefundScene().name());
        }
        return RefundBill.builder()
                .refundBillNo(req.getRefundSerNo())
                .repayApplyNo(req.getRefundSerNo())
                .repayentBillNo(req.getRefundSerNo())
                .uid(req.getUid())
                .stageOrderNo(req.getOrderNo())
                .refundType(RefundType.REPAY_REFUND.name())
                .refundAmount(finalRefundAmount)
                .refundStatus(RefundStatus.INIT)
                .refundDesc(RefundType.REPAY_REFUND.getCaption())
                .assetBank(stageOrderWrapper.getBank().name())
                .assetId(stageOrderWrapper.getAssetId())
                .payType(PayType.DEBIT_CARD.name())
                .cardNo(getDefaultRefundCard(stageOrderWrapper))
                .refundXamount(0)
                .refundYamount(0)
                .refundSwitch(null)
                .extInfo(extInfoJson.toJSONString())
                .createBy(CommonConst.REPAY_ENGINE)
                .updateBy(CommonConst.REPAY_ENGINE)
                .build();
    }

    /**
     * 获取默认退款卡
     * 1、API订单直接获取API渠道绑定卡
     * 2、其次取默认卡
     * 3、最后随机取一张已绑卡
     */
    private String getDefaultRefundCard(StageOrderWrapper stageOrder) {
        if (BusinessTypeEnum.API_ASSET.name().equals(stageOrder.getBusinessType().name())) {
            return getRefundCardNo(stageOrder.getUid(), stageOrder.getChannel());
        }
        DefaultDebitCardResp defaultDebitCardResp = getDefaultCardFromCardEngine(stageOrder.getUid());
        if (defaultDebitCardResp != null && CollectionUtils.isNotEmpty(defaultDebitCardResp.getDefaultCardVoList())) {
            return defaultDebitCardResp.getDefaultCardVoList().get(0).getCardNo();
        }
        return getRefundCardNo(stageOrder.getUid(), Function.BALANCE_TRANSFER.name());
    }

    /**
     * 获取api渠道绑卡
     */
    private String getRefundCardNo(String uid, String channel) {
        List<CardVo> cardVoList = cardClient.getCardListByUid(uid, channel);
        if (org.apache.commons.collections.CollectionUtils.isNotEmpty(cardVoList)) {
            return cardVoList.get(0).getCardNo();
        }
        return null;
    }

    /**
     * 获取用户默认卡
     */
    private DefaultDebitCardResp getDefaultCardFromCardEngine(String uid) {
        DefaultDebitCardReq debitCardReq = DefaultDebitCardReq.builder().uid(uid)
                .cardChannel(Function.BALANCE_TRANSFER)
                .busiTypeList(Lists.newArrayList(BusinessTypeEnum.BALANCE_TRANSFER))
                .build();
        return cardDataFeignClient.getDefaultDebitCardList(debitCardReq);
    }

    /**
     * 内部退款状态转外部API结果状态
     */
    private RefundResultStatus toResultStatus(RefundStatus refundStatus) {
        if (RefundStatus.REFUND_SUCCESS.equals(refundStatus)) {
            return RefundResultStatus.SUCCESS;
        }
        if (RefundStatus.REFUND_FAILED.equals(refundStatus) || RefundStatus.ABORTED.equals(refundStatus)) {
            return RefundResultStatus.FAILURE;
        }
        return RefundResultStatus.PROCESSING;
    }

    /**
     * 状态转换
     */
    private RefundStatus convertRefundStatus4DebitCardRefund(String respStatus) {
        if ("SUCCESS".equals(respStatus)) {
            return RefundStatus.REFUND_SUCCESS;
        }
        if ("FAILED".equals(respStatus)) {
            return RefundStatus.REFUND_FAILED;
        }
        return RefundStatus.REFUNDING;
    }

    /**
     * 状态转换
     */
    private RefundStatus convertRefundStatus4DebitCardRefund(PayTradeHandleStatus respStatus) {
        if (PayTradeHandleStatus.SUCCESS.equals(respStatus)) {
            return RefundStatus.REFUND_SUCCESS;
        }
        if (PayTradeHandleStatus.FAILURE.equals(respStatus) || PayTradeHandleStatus.INIT_ABORT.equals(respStatus)) {
            return RefundStatus.REFUND_FAILED;
        }
        return RefundStatus.REFUNDING;
    }

    private MerchPayFormReq buildMerchPayReq(RefundBill refundBill) {

        UserRealInfo userRealInfo = fetchUserInfo(refundBill.getUid());
        String transSerial = UUID.randomUUID().toString();
        refundBill.setIncomeSerialNo(transSerial);

        MerchPayFormReq merchPayFormReq = new MerchPayFormReq();
        merchPayFormReq.setUid(refundBill.getUid());
        merchPayFormReq.setIdCardNo(userRealInfo.getIdNo());
        merchPayFormReq.setName(userRealInfo.getName());
        merchPayFormReq.setAccountType(cn.caijiajia.payment.common.constant.AccountTypeEnum.TO_P);
        merchPayFormReq.setRemark(REFUND_DESC);
        merchPayFormReq.setBizCode(REFUND_BIZ_CODE);
        merchPayFormReq.setAmount(refundBill.getRefundAmount());
        merchPayFormReq.setBizSerial(transSerial);
        merchPayFormReq.setCardNo(refundBill.getCardNo());
        merchPayFormReq.setCardType(CardTypeEnum.DEBIT);
        merchPayFormReq.setCollaborativeEntity(getLoanSubject(refundBill.getExtInfo(),refundBill.getRefundBillNo()));
        merchPayFormReq.setTransactionChannelSource(refundBill.extInfoGetString(RefundExtInfoCode.REQUEST_SOURCE).orElse(null));
        return merchPayFormReq;
    }

    /**
     * 获取助贷主体
     */
    private String getLoanSubject(String extInfo, String refundBillNo) {
        if(StringUtils.isBlank(extInfo)){
            return null;
        }
        try {
            JSONObject extJson = JSON.parseObject(extInfo);
            if(extJson != null && StringUtils.isNotBlank(extJson.getString(CommonConst.LOAN_SUBJECT))){
                return extJson.getString(CommonConst.LOAN_SUBJECT);
            }
            return null;
        }catch (Exception e){
            log.warn("结清返现单解析失败,返现单编号:" + refundBillNo);
            return null;
        }
    }

    /**
     * 构造银行卡退款请求参数
     */
    private PayReq buildDebitCardRefundReq(RefundBill refundBill) {
        UserRealInfo userRealInfo = fetchUserInfo(refundBill.getUid());
        String transSerial = UUID.randomUUID().toString();
        refundBill.setIncomeSerialNo(transSerial);
        MerchPayReq merchPayReq = MerchPayReq.builder()
                .uid(refundBill.getUid())
                .idCardNo(userRealInfo.getIdNo())
                .name(userRealInfo.getName())
                .accountType(cn.caijiajia.payment.common.constant.AccountTypeEnum.TO_P).remark("还呗还款返现")
                .bizCode("repay_refund").amount(refundBill.getRefundAmount())
                .bizSerial(transSerial).cardNo(refundBill.getCardNo())
                .cardType(CardType.DEBIT.toString())
                .transactionChannelSource(refundBill.extInfoGetString(RefundExtInfoCode.REQUEST_SOURCE).orElse(null))
                .build();

        return PayReq.builder()
                .uid(refundBill.getUid())
                .bizSerial(transSerial)
                .frontBizNo(transSerial)
                .payBizType(PayBizTypeCode.MERCH_PAY)
                .requestSource(TradeUtils.nvl(merchPayReq.getTransactionChannelSource(), CommonConst.REPAY_ENGINE))
                .largeAmount(Long.valueOf(refundBill.getRefundAmount()))
                .payInfo(JSONObject.parseObject(JSONObject.toJSONString(merchPayReq)))
                .build();
    }

    /**
     * 根据系统已有的记录，获取用户身份证号，真实姓名，手机号
     */
    private UserRealInfo fetchUserInfo(String uid) {
        UserRealInfo info = new UserRealInfo();
        info.setUid(uid);
        cn.caijiajia.card.common.resp.UserRealInfo userRealInfo = cardClient.getUserRealInfo(uid);
        if (userRealInfo != null) {
            info.setIdNo(userRealInfo.getCertificateNo());
            info.setName(userRealInfo.getUname());
        } else {
            UserApplyInfoResp userApplyInfoByUid = personasClient.getUserApplyInfoByUid(uid);
            info.setIdNo(userApplyInfoByUid.getIdentificationNo());
            info.setName(userApplyInfoByUid.getName());
        }
        return info;
    }
}