package cn.caijiajia.hbloandeal.service;


import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.common.bo.ColorVO;
import cn.caijiajia.hbloandeal.common.constant.LoanProductConstants;
import cn.caijiajia.hbloandeal.common.constant.StageOrderStatusEnum;
import cn.caijiajia.hbloandeal.common.constant.TransStatusEnum;
import cn.caijiajia.hbloandeal.common.enums.TransType;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.*;
import cn.caijiajia.hbloandeal.domain.RepayLog;
import cn.caijiajia.hbloandeal.service.function.LPFunctions;
import cn.caijiajia.hbloandeal.service.translog.TransLogCoreService;
import cn.caijiajia.hbloandeal.service.translog.TransLogShiftService;
import cn.caijiajia.hbloandeal.service.translog.TransLogSyncService;
import cn.caijiajia.hbloandeal.translog.req.TransLogForm;
import cn.caijiajia.hbloandeal.translog.resp.RefundDetailVO;
import cn.caijiajia.hbloandeal.translog.resp.RefundVO;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.vo.StageOrderRepaymentInfo;
import cn.caijiajia.hbloandeal.vo.SubTranslogExtendVo;
import cn.caijiajia.hbloandeal.vo.TransLogExtendVo;
import cn.caijiajia.hbloandeal.vo.TranslogVo;
import cn.caijiajia.insure.common.msg.InsurePayTransLogMsg;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanproduct.common.Req.TransLogExtendReq;
import cn.caijiajia.loanproduct.common.Req.TransLogReq;
import cn.caijiajia.loanproduct.common.Resp.OrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.StageOrderInfoResp;
import cn.caijiajia.loanproduct.common.Resp.TransLogLendExtendResp;
import cn.caijiajia.loanproduct.common.Resp.bo.TransLogBo;
import cn.caijiajia.loanproduct.common.constant.*;
import cn.caijiajia.loanproduct.common.msg.TransLogMsg;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanproduct.domain.TransLogExample;
import cn.caijiajia.loanproduct.domain.TransLogExtend;
import cn.caijiajia.loanproduct.domain.TransLogExtendExample;
import cn.caijiajia.loanproduct.mapper.TransLogExtendMapper;
import cn.caijiajia.loanproduct.mapper.TransLogMapper;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.req.ConvertToSafetyMsgReq;
import cn.caijiajia.productconfig.common.req.ConvertToSafetyMsgResp;
import cn.caijiajia.productconfig.feignclient.SafetyMsgFeignClient;
import cn.caijiajia.productconfig.feignclient.proxy.ProductConfigFeignClientProxy;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import cn.caijiajia.tradeorder.common.bo.TradeDataView;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.req.view.TradeDataReq;
import cn.caijiajia.tradeorder.common.req.view.base.BasePagingWithTimeReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import cn.caijiajia.tradeorder.common.resp.trade.ExecutableTradeDom;
import cn.caijiajia.tradeorder.common.resp.trade.OrderDetailDom;
import cn.caijiajia.tradeorder.common.resp.view.PagingResultResp;
import cn.caijiajia.tradeorder.common.resp.view.TradeDataResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by zhangrong on 17/2/24.
 */
@Service
@Slf4j
public class TransLogService {

    @Autowired
    private TransLogCoreService transLogCoreService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private LoanDelegator loanDelegator;

    @Autowired
    private LPFunctions lpFunctions;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private TransLogExtendMapper transLogExtendMapper;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private ProductConfigFeignClientProxy productConfigFeignClientProxy;

    @Autowired
    private TransLogShiftService transLogShiftService;

    private static String ORDER_STATUS = "LEND_SUCCESS";

    private DecimalFormat df = new DecimalFormat(",##0.00");
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy.MM.dd (E) HH:mm:ss", Locale.CHINA);

    private static final Integer MAX_TRANS_LOG_BIZ_TYPE_LEN = 32;


    public String getAssetIdByOrderNo(String orderNo) {
        return transLogShiftService.getAssetIdByOrderNo(orderNo);
    }


    public void insertStageRepaymentInfoTransLogExtend(String value) {
    }

    /**
     * 更新loanproduct的trans_log表
     *
     * @param repayLog
     */
    public void updateLpTransLog(RepayLog repayLog) {
        String status = repayLog.getStatus();
        TransStatusType transLogStatus = TransStatusType.REPAYMENT_UNKNOWN;
        if (TransStatusEnum.PAY_FAILED.name().equals(status)) {
            transLogStatus = TransStatusType.PAY_FAILED;
        } else if (TransStatusEnum.PAY_SUCCESS.name().equals(status)) {
            transLogStatus = TransStatusType.PAY_SUCCESS;
        } else if (TransStatusEnum.PAY_PART_SUCCESS.name().equals(status)) {
            transLogStatus = TransStatusType.PAY_PART_SUCCESS;
        }
        String businessTypeStr = repayLog.getBusinessType();
        // 此处置空, 避免因数据库表长度限制插入失败, 此字段并不会被用做任何逻辑计算, 如以后需要子订单的business type, 则可以查询子流水
        if (StringUtils.isNotEmpty(businessTypeStr) && businessTypeStr.length() > MAX_TRANS_LOG_BIZ_TYPE_LEN) {
            businessTypeStr = null;
        }
        updateRepayTransLogStatus(repayLog.getRepayLogId(), transLogStatus, repayLog.getSuccessAmount(), businessTypeStr);
    }

    public void updateTransLogStatus(String transLogId, TransStatusType status, Integer successAmount) {

    }

    public void updateRepayTransLogStatus(String transLogId, TransStatusType status, Integer successAmount, String bussinessType) {
        if (StringUtils.isEmpty(transLogId)) {
            return;
        }
        TransLogReq transLogReq = new TransLogReq();
        transLogReq.setTransLogId(transLogId);
        TransLog transLogInfo = transLogCoreService.getTransLog(transLogReq);
        if (transLogInfo == null) {
            return;
        }
        TransLog transLog = new TransLog();
        transLog.setTransLogId(transLogId);
        transLog.setStatus(status.toString());
        transLog.setSuccessAmount(successAmount);
        transLog.setUpdatedAt(new Date());
        transLog.setBusinessType(bussinessType);
        saveTransLog(transLog);
    }

    public List<TransLogBo> getLendOrderInfo(String uid) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andUidEqualTo(uid).andStatusEqualTo(ORDER_STATUS);
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        ArrayList<TransLogBo> transLogBos = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(transLogs)) {
            for (TransLog transLog : transLogs) {
                String orderNo = transLog.getOrderNo();
                String bizTypeTag = getBizTypeTag(orderNo);
                TransLogBo transLogBo = new TransLogBo();
                org.springframework.beans.BeanUtils.copyProperties(transLog, transLogBo);
                transLogBo.setBizTypeTag(bizTypeTag);
                transLogBos.add(transLogBo);
            }
        }
        return transLogBos;
    }

    public String getBizTypeTag(String orderNo) {
        return transLogShiftService.getBizTypeTag(orderNo);
    }

    public void insertLpTransLog(TransLog transLog) {
        if (transLog == null || StringUtils.isEmpty(transLog.getTransLogId())) {
            return;
        }
        saveTransLog(transLog);
    }


    public List<TransLogLendExtendResp> getTransLogLendExtend(List<String> orderList) {
        if (CollectionUtils.isEmpty(orderList)) {
            return null;
        }
        List<TransLogLendExtendResp> transLogLendExtendRespList = transLogCoreService.getTransLogLendExtend(Joiner.on(",").join(orderList));
        if (CollectionUtils.isEmpty(transLogLendExtendRespList)) {
            return null;
        }
        return transLogLendExtendRespList;
    }

    //---------------------------------------------------------------------
    // 以下是-获取交易流水逻辑；
    //---------------------------------------------------------------------

    /**
     * 获取交易流水-从tradeOrder获取；
     */
    public Map<String, Object> transLogList(TradeDataReq req) {

        req.setTimeEnd(Optional.ofNullable(req.getTimeEnd()).orElse(new Date()));
        req.setOrder(Optional.ofNullable(req.getOrder()).orElse(BasePagingWithTimeReq.Order.DESC));

        // 调用tradeOrder接口；
        TradeDataResp tradeDataResp = tradeOrderFeignClient.tradeData(req);
        log.info("tradeOrder接口(/view/trade/trade_data),响应数据：{},uid:{}", JSON.toJSONString(tradeDataResp), req.getUid());

        // 过滤不需要的数据；
        filterTradeDataResp(tradeDataResp);

        return transformTradeDataResp(tradeDataResp);
    }

    /**
     * 流水数据来源，只需要以下系统数据，其他系统数据需要过滤；
     * 1，hbloandeal
     * 2，loanproduct
     * 3，autodeduct-tradeOrder批扣产生的数据；
     * 4，数仓-数仓数据使用的也是loanproduct；
     */
    private static void filterTradeDataResp(TradeDataResp tradeDataResp) {
        ImmutableList<String> includeRequestSource = ImmutableList.of("hbloandeal", "autodeduct", "loanproduct");
        if (Optional.ofNullable(tradeDataResp).map(TradeDataResp::getTradeDataViewPagingResult).map(PagingResultResp::getRecords).map(List::size).map(e -> e > 0).orElse(false)) {
            List<TradeDataView> records = tradeDataResp.getTradeDataViewPagingResult().getRecords().stream()
                    .filter(e -> includeRequestSource.contains(e.getRequestSource()))
                    .collect(Collectors.toList());
            tradeDataResp.getTradeDataViewPagingResult().setRecords(records);
            tradeDataResp.getTradeDataViewPagingResult().setRecordCount((long) records.size());
            log.info("tradeOrder接口(/view/trade/trade_data),过滤后的响应数据：{}", JSON.toJSONString(tradeDataResp));
        }
    }

    /**
     * 转换：TradeDataResp->Map<String, Object>
     */
    private Map<String, Object> transformTradeDataResp(TradeDataResp tradeDataResp) {

        PagingResultResp<TradeDataView> result = tradeDataResp.getTradeDataViewPagingResult();
        List<TradeDataView> recordList = result.getRecords();
        List<TranslogVo> translogVoList = transformTradeDataViewList(recordList);

        HashMap<String, Object> returnMap = new HashMap<>(8);
        returnMap.put("hasNext", Optional.ofNullable(result.getHasMore()).orElse(false));
        returnMap.put("transLog", translogVoList);
        returnMap.put("timeStart", obtainTimeStart(recordList));
        return returnMap;
    }

    private String obtainTimeStart(List<TradeDataView> list) {
        if (CollectionUtils.isNotEmpty(list)) {
            TradeDataView tradeDataView = list.get(list.size() - 1);
            Date createdAt = tradeDataView.getCreatedAt();
            if (createdAt != null) {
                return DateUtil.convert2Str(createdAt, DateUtil.ALL_2);
            }
        }
        return null;
    }

    /**
     * 转换：TradeDataView->TranslogVo
     */
    private List<TranslogVo> transformTradeDataViewList(List<TradeDataView> recordList) {
        if (CollectionUtils.isEmpty(recordList)) {
            return Lists.newArrayList();
        }
        return recordList.stream()
                .filter(each -> StringUtils.isNotBlank(each.getExtend()) && !"{}".equals(each.getExtend()))
                .map(each -> {
                    TransLogExtendVo extend = obtainTransLogExtendVo(each);
                    return TranslogVo.builder()
                            .bankName(obtainBankName(extend))
                            .shortCardNo(obtainShortCardNo(extend))
                            .orderNo(obtainOrderNo(extend))
                            .principle(obtainPrinciple(each))
                            .businessType(obtainBusinessType(extend))
                            .tradeStatus(obtainStatus(extend))
                            .tradeStatusDesp(obtainTradeStatusDesp(extend))
                            .transDate(obtainTransDate(extend))
                            .orderDesp(obtainOrderDesc(extend))
                            .transLogId(each.getBizSerial())
                            .deductType(obtainDeductType(extend))
                            .detailUrl(obtainDetailUrl(extend))
                            .orderId(obtainOrderId(extend))
                            .withholdType(obtainWithholdType(extend))
                            .businessDesc(businessDesc(extend))
                            .channel(obtainChannel(extend))
                            .combineOrderFlag(obtainCombineOrderFlag(extend))
                            .build();
                })
                .collect(Collectors.toList());
    }

    private TransLogExtendVo obtainTransLogExtendVo(TradeDataView tradeDataView) {

        // 从主流水的extend中获取双写时，写过去的扩展字段；
        TransLogExtendVo transLogExtendVo = TransLogExtendVo.obtainFromExtend(tradeDataView.getExtend());

        // 获取businessType；
        if (StringUtils.isBlank(transLogExtendVo.getBusinessType())) {
            // tradeOrder批扣的数据，需要额外设置businessType；(批扣不会产生打包还款数据)
            if ("autodeduct".equals(tradeDataView.getRequestSource()) && CollectionUtils.isNotEmpty(tradeDataView.getOrderDetailList())) {
                transLogExtendVo.setBusinessType(tradeDataView.getOrderDetailList().get(0).getBusinessType());
            }
        }

        // 如果存在cardId不存在cardNo，那么根据cardId去获取cardNo；
        if (StringUtils.isBlank(transLogExtendVo.getCardNo()) && StringUtils.isNotBlank(transLogExtendVo.getCardId())) {
            CardBo cardBo = cardDelegator.getCardsByCardId(transLogExtendVo.getCardId());
            if (cardBo != null) {
                transLogExtendVo.setCardNo(cardBo.getCardNo());
            }
        }

        // 获取银行卡名称；
        if (StringUtils.isNotBlank(transLogExtendVo.getCardNo())) {
            String bankName = cardDelegator.getCardsByCardNo(transLogExtendVo.getCardNo()).getBankName();
            transLogExtendVo.setCardBankName(bankName);
        }

        // 根据orderNo获取信息；
        String orderNo = transLogExtendVo.getOrderNo();
        if (StringUtils.isBlank(orderNo) && CollectionUtils.isNotEmpty(tradeDataView.getOrderDetailList())) {
            List<String> collect = tradeDataView.getOrderDetailList().stream()
                    .map(OrderDetailDom::getOrderNo)
                    .collect(Collectors.toList());
            orderNo = StringUtils.join(collect, ",");
            transLogExtendVo.setOrderNo(orderNo);
        }
        if (orderNo.contains(",")) {
            orderNo = orderNo.substring(0, orderNo.indexOf(","));
        }
        List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder().fetchPendingPlan(true).orderNo(orderNo).uid(tradeDataView.getUid()).build());
        if (CollectionUtils.isNotEmpty(stagePlanDoms)) {
            StagePlanDom stagePlanDom = stagePlanDoms.get(0);
            transLogExtendVo.setBizTypeTag(stagePlanDom.getProduct());
            transLogExtendVo.setAssetId(stagePlanDom.getAssetProductId());
        } else {
            log.info("根据uid（{}）orderNo（{}）未获取到分期列表；", tradeDataView.getUid(), orderNo);
        }

        // 获取status;
        transLogExtendVo.setStatus(handleStatus2Status(tradeDataView.getHandleStatus(), tradeDataView.getTradeBizType(), transLogExtendVo.getDeductType()));

        // 使用tradeOrder的创建时间，作为transTime；
        transLogExtendVo.setTransTime(tradeDataView.getCreatedAt());

        // 获取transType；
        transLogExtendVo.setTransType(tradeBizType2TransType(tradeDataView.getTradeBizType()));

        log.info("最终获取到的TransLogExtendVo:{}", JSON.toJSONString(transLogExtendVo));
        return transLogExtendVo;
    }

    private String handleStatus2Status(TradeStatus handleStatus, TradeBizType tradeBizType, String deductType) {

        // 保费支付；
        if (DeductTypeEnum.INSURE_PAY.name().equals(deductType)) {
            return TransStatusEnum.INSURE_PAY_SUCCESS.name();
        }

        String status = "";
        if (TradeStatus.SUCCESS.equals(handleStatus)) {
            if (TradeBizType.LEND.equals(tradeBizType)) {
                status = TransStatusEnum.LEND_SUCCESS.name();
            } else {
                status = TransStatusEnum.PAY_SUCCESS.name();
            }
        } else if (TradeStatus.PART_SUCCESS.equals(handleStatus)) {
            if (TradeBizType.LEND.equals(tradeBizType)) {
                status = TransStatusEnum.LEND_PART_SUCCESS.name();
            } else {
                status = TransStatusEnum.PAY_PART_SUCCESS.name();
            }
        } else if (TradeStatus.FAILURE.equals(handleStatus)) {
            status = TransStatusEnum.LEND_FAILED.name();
        } else if (TradeStatus.PROCESSING.equals(handleStatus)) {
            status = TransStatusEnum.LEND_UNKNOWN.name();
        }
        return status;
    }

    private String tradeBizType2TransType(TradeBizType tradeBizType) {
        if (TradeBizType.LEND.equals(tradeBizType)) {
            return TransType.MERCHANT_PAY.name();
        } else {
            return TransType.USER_PAY.name();
        }
    }

    public String businessDesc(TransLog transLog) {
        TransLogExtendVo extend = JSONObject.parseObject(JSON.toJSONString(transLog), TransLogExtendVo.class);
        return businessDesc(extend);
    }

    private String businessDesc(TransLogExtendVo extend) {

        String businessDesc = null;
        if ((TransType.MERCHANT_PAY.toString().equals(extend.getTransType()) || TransType.PARTIAL_MERCHANT_PAY.toString().equals(extend.getTransType())) && StringUtils.isNotEmpty(extend.getOrderNo())) {
            String businessType = extend.getBusinessType();
            Map<String, JSONObject> transLogBusinessDescConfig = configs.getTransLogBusinessDescConfig();
            StageOrderResp stageOrderResp = loanDelegator.getStageOrder(extend.getOrderNo());
            if (transLogBusinessDescConfig != null && stageOrderResp != null) {
                JSONObject config = transLogBusinessDescConfig.get(businessType);
                if (config != null) {
                    if (config.containsKey(stageOrderResp.getBank())) {
                        return config.getString(stageOrderResp.getBank());
                    } else {
                        businessDesc = config.getString("default");
                    }
                }
            }
        }

        if (BizTypeCode.CREDIT_TRANSACTION.name().equals(extend.getBusinessType())) {
            return lpFunctions.changeCtTitle(businessDesc, true);
        }

        return businessDesc;
    }

    private String obtainBusinessType(TransLogExtendVo extend) {
        return extend.getBusinessType();
    }

    private String obtainStatus(TransLogExtendVo extend) {
        return extend.getStatus();
    }

    private String obtainOrderDesc(TransLogExtendVo extend) {
        StringBuilder sb = new StringBuilder();
        if (TransType.MERCHANT_PAY.toString().equals(extend.getTransType()) || TransType.COMBINE_MERCHANT_PAY.toString().equals(extend.getTransType()) || TransType.PARTIAL_MERCHANT_PAY.toString().equals(extend.getTransType())) {
            sb.append("借款至 ").append(extend.getCardBankName()).append(getShortCardNo(extend.getCardNo()));
        } else {
            if (RepayChannelEnum.WECHAT.toString().equals(extend.getRepayChannel())) {
                sb.append("微信支付");
            } else {
                sb.append(extend.getCardBankName()).append(getShortCardNo(extend.getCardNo()));
            }
        }
        return sb.toString();
    }

    private String getShortCardNo(String cardNo) {
        if (StringUtils.isEmpty(cardNo)) {
            return "";
        }
        return "(" + cardNo.substring(cardNo.length() - 4) + ")";
    }

    private String obtainOrderNo(TransLogExtendVo extend) {
        return extend.getOrderNo();
    }

    private String obtainBankName(TransLogExtendVo extend) {
        String bankName = extend.getCardBankName();
        String repayChannel = extend.getRepayChannel();
        String cardNo = extend.getCardNo();

        if (StringUtils.isEmpty(bankName)) {
            if (StringUtils.isEmpty(repayChannel) || RepayChannelEnum.BANK.toString().equals(repayChannel)) {
                if (StringUtils.isNotEmpty(cardNo)) {
                    String bankName1 = cardDelegator.getCardsByCardNo(cardNo).getBankName();
                    extend.setCardBankName(bankName1);
                    return bankName1;
                }
            } else if (RepayChannelEnum.WECHAT.toString().equals(repayChannel) || "WECHAT_PAY".equals(repayChannel)) {
                extend.setCardBankName("微信支付");
                return "微信支付";
            } else if (RepayChannelEnum.COMBINED.name().equals(repayChannel)) {
                extend.setCardBankName("组合支付");
                return "组合支付";
            }
        }
        return bankName;
    }

    private String obtainShortCardNo(TransLogExtendVo extend) {
        String cardNo = extend.getCardNo();

        if (StringUtils.isEmpty(cardNo)) {
            return "";
        }
        return "(" + cardNo.substring(cardNo.length() - 4) + ")";
    }

    private String obtainTransDate(TransLogExtendVo extend) {
        Date transTime = extend.getTransTime();
        return transTime == null ? "" : sdf.format(transTime).replace("星期", "周");
    }

    private String obtainTradeStatusDesp(TransLogExtendVo extend) {
        TransStatusType transStatusType = TransStatusType.fromName(extend.getStatus());
        return transStatusType == null ? null : transStatusType.getTitle();
    }

    private String obtainOrderId(TransLogExtendVo extend) {
        String decuctType = extend.getDeductType();
        String orderNo = extend.getOrderNo();
        String transType = extend.getTransType();

        if (DeductTypeEnum.INSURE_PAY.toString().equals(decuctType)) {
            return getOrderId(orderNo);
        }
        if (TransType.USER_PAY.toString().equals(transType)) {
            return "";
        }
        return getOrderId(orderNo);
    }

    private String getOrderId(String orderNo) {
        String result = "";
        try {
            if (StringUtils.isBlank(orderNo)) {
                return null;
            }
            result = loanDelegator.getOrderNo(orderNo);
            if (StringUtils.isBlank(result)) {
                return null;
            }
            JSONObject jsonObject = JSONObject.parseObject(result);
            String cusOrderNo = jsonObject.getString("cusOrderNo");
            String orderNo1 = jsonObject.getString("orderNo");

            return cusOrderNo == null ? orderNo1 : cusOrderNo;
        } catch (Exception e) {
            log.error("获取订单失败: orderNo is " + orderNo + " result is " + result, e);
            return null;
        }
    }

    private String obtainPrinciple(TradeDataView tradeDataView) {
        Integer repayAmount;
        if (tradeDataView.getActualAmount() == null || tradeDataView.getActualAmount() == 0) {
            repayAmount = tradeDataView.getAmount() == null ? 0 : tradeDataView.getAmount();
        } else {
            repayAmount = tradeDataView.getActualAmount();
        }
        return df.format(((double) repayAmount) / 100);
    }

    private boolean obtainCombineOrderFlag(TransLogExtendVo extend) {
        String transType = extend.getTransType();
        return TransType.COMBINE_MERCHANT_PAY.name().equals(transType);
    }

    private ColorVO obtainDeductType(TransLogExtendVo extend) {

        String deductTypeStr = extend.getDeductType();
        String transType = extend.getTransType();

        String loanDetailUrl = extend.getLoanDetailUrl();
        String bizTypeTag = extend.getBizTypeTag();

        ColorVO deductType = null;
        if (StringUtils.isNotBlank(loanDetailUrl)
                && StringUtils.isNotBlank(bizTypeTag)
                && BizTypeTag.hasRepayAnyTag(bizTypeTag)) {
            deductType = ColorVO.builder()
                    .value("随借随还")
                    .color("#5fcdd3")
                    .build();
        }
        return deductType != null ? deductType : getRefundType(deductTypeStr, transType);
    }

    private ColorVO getRefundType(String deductType, String transType) {
        if (TransType.MERCHANT_PAY.name().equals(transType)) {
            return null;
        }
        return getRefundType(deductType);
    }

    private ColorVO getRefundType(String deductType) {
        if (StringUtils.isEmpty(deductType)) {
            return null;
        }
        String refundType = "";
        ColorEnum colorEnum = ColorEnum.RED;
        if (DeductTypeEnum.MANUAL_REPAY.toString().equals(deductType)) {
            refundType = "主动还款";
            colorEnum = ColorEnum.RED;
        } else if (DeductTypeEnum.AUTO_DEDUCT.toString().equals(deductType)) {
            refundType = "自动还款";
            colorEnum = ColorEnum.BLUE;
        } else if (DeductTypeEnum.INSURE_PAY.toString().equals(deductType)) {
            refundType = "保费支付";
            colorEnum = ColorEnum.RED;
        } else if (DeductTypeEnum.VIP_PAY.toString().equals(deductType)) {
            refundType = "会费支付";
            colorEnum = ColorEnum.RED;
        }
        return ColorVO.builder().color(colorEnum.getColor()).value(refundType).build();
    }

    private String obtainDetailUrl(TransLogExtendVo extend) {
        return extend.getLoanDetailUrl();
    }

    private String obtainChannel(TransLogExtendVo extend) {
        String channel = extend.getLoanChannel();
        String channelDesc = lpFunctions.getLendChannelDesc(channel);
        return StringUtils.isEmpty(channelDesc) ? null : "<font color='#94685c'>借款渠道:" + channelDesc + "</font>";
    }

    private String obtainWithholdType(TransLogExtendVo extend) {
        return extend.getDeductType();
    }


    //---------------------------------------------------------------------
    // 以下是获取 还款详情 逻辑；
    //---------------------------------------------------------------------

    public RefundDetailVO getRefundDetailInfo(TransLogForm transLogForm) {

        // 获取还款数据；
        TradeDataReq req = new TradeDataReq();
        req.setUid(ParameterThreadLocal.getUid());
        req.setBizSerial(transLogForm.getTransLogId());
        log.info("loandeal-rpc-transLogList入参：{}", JSON.toJSONString(req));
        TradeDataResp tradeDataResp = tradeOrderFeignClient.tradeData(req);

        // 校验是否存在还款数据；
        if (!Optional.ofNullable(tradeDataResp)
                .map(TradeDataResp::getTradeDataViewPagingResult)
                .map(PagingResultResp::getRecords)
                .map(List::size)
                .map(e -> e > 0)
                .orElse(false)) {
            throw new CjjClientException(ErrorResponseConstants.ERROR_TRANS_LOG, ErrorResponseConstants.ERROR_TRANS_LOG_MSG);
        }
        TradeDataView tradeDataView = tradeDataResp.getTradeDataViewPagingResult().getRecords().get(0);

        // 获取主流水中的扩展字段；
        TransLogExtendVo transLogExtendVo = TransLogExtendVo.obtainFromExtend(tradeDataView.getExtend());
        if (StringUtils.isNotEmpty(transLogExtendVo.getCardNo())) {
            transLogExtendVo.setCardBankName(cardDelegator.getCardsByCardNo(transLogExtendVo.getCardNo()).getBankName());
        }

        List<ExecutableTradeDom> executableTradeDomList = tradeDataView.getExecutableTradeDomList();
        return RefundDetailVO.builder()
                .refundAmount(getTotalAmount(executableTradeDomList))
                .refundDate(new DateTime(tradeDataView.getCreatedAt()).toString("yyyy.MM.dd HH:mm:ss"))
                .refundType(getRefundType(transLogExtendVo.getDeductType()))
                .payType(obtainPayType(transLogExtendVo.getRepayChannel(), transLogExtendVo.getCardBankName(), transLogExtendVo.getCardNo()))
                .refundVOList(obtainRefundVoList(tradeDataView, transLogExtendVo))
                .build();
    }

    private List<RefundVO> obtainRefundVoList(TradeDataView tradeDataView, TransLogExtendVo transLogExtendVo) {
        List<ExecutableTradeDom> executableTradeDomList = tradeDataView.getExecutableTradeDomList();

        if (executableTradeDomList.size() == 1 && !transLogExtendVo.getOrderNo().contains(",")) {
            return Lists.newArrayList(
                    obtainRefundVo(transLogExtendVo.getOrderNo(), transLogExtendVo.getCardNo(), tradeDataView.getActualAmount(), handleStatus2Status(tradeDataView.getHandleStatus(), tradeDataView.getTradeBizType(), transLogExtendVo.getDeductType()), tradeDataView.getCreatedAt())
            );
        }

        List<RefundVO> list = new ArrayList<>(executableTradeDomList.size());
        for (ExecutableTradeDom each : executableTradeDomList) {
            SubTranslogExtendVo subTranslogExtendVo = SubTranslogExtendVo.obtainFromExtend(each.getExtend_v2());
            String orderNo = subTranslogExtendVo.getOrderNo();
            String[] orderNos = orderNo.split(",");
            for (String eachOrderNo : orderNos) {

                Integer amount;
                if (orderNos.length == 1) {
                    amount = tradeDataView.getActualAmount();
                } else {
                    amount = getEachOrderAmount(subTranslogExtendVo.getStageRepaymentInfo(), eachOrderNo);
                }

                RefundVO refundVO = obtainRefundVo(eachOrderNo, transLogExtendVo.getCardNo(), amount, subTranslogExtendVo.getStatus(), tradeDataView.getCreatedAt());
                list.add(refundVO);
            }
        }
        return list;
    }

    private String obtainPayType(String repayChannel, String cardBankName, String cardNo) {
        if (RepayChannelEnum.WECHAT.toString().equals(repayChannel)) {
            return PayTypeEnum.WeChatPay.getDescribe();
        }
        if (RepayChannelEnum.COMBINED.toString().equals(repayChannel)) {
            return PayTypeEnum.Combined.getDescribe();
        }
        return cardBankName + getShortCardNo(cardNo);
    }

    private Integer getEachOrderAmount(String stageRepaymentInfo, String orderNo) {
        Integer amount = 0;
        if (StringUtils.isNotBlank(stageRepaymentInfo)) {

            Map<String, Map<Integer, StageOrderRepaymentInfo>> tempRepayInfoMap = transformToMap(JSONArray.parseArray(stageRepaymentInfo, StageOrderRepaymentInfo.class));
            Map<Integer, StageOrderRepaymentInfo> orderMap = tempRepayInfoMap.get(orderNo);
            if (!MapUtils.isEmpty(orderMap)) {
                for (Integer stage : orderMap.keySet()) {
                    amount += orderMap.get(stage).getAmount();
                }
            }
        }
        return amount;
    }

    private Map<String, Map<Integer, StageOrderRepaymentInfo>> transformToMap(List<StageOrderRepaymentInfo> stageOrderRepaymentInfos) {
        Map<String, Map<Integer, StageOrderRepaymentInfo>> resultMap = Maps.newHashMap();
        if (!CollectionUtils.isEmpty(stageOrderRepaymentInfos)) {
            for (StageOrderRepaymentInfo stageOrderRepaymentInfo : stageOrderRepaymentInfos) {
                Map<Integer, StageOrderRepaymentInfo> stageMap = resultMap.get(stageOrderRepaymentInfo.getStageOrderNo());
                if (MapUtils.isEmpty(stageMap)) {
                    Map<Integer, StageOrderRepaymentInfo> planMap = Maps.newHashMap();
                    planMap.put(stageOrderRepaymentInfo.getStage(), stageOrderRepaymentInfo);
                    resultMap.put(stageOrderRepaymentInfo.getStageOrderNo(), planMap);
                } else {
                    if (!stageMap.containsKey(stageOrderRepaymentInfo.getStage())) {
                        stageMap.put(stageOrderRepaymentInfo.getStage(), stageOrderRepaymentInfo);
                    }
                }
            }
        }

        return resultMap;
    }

    private String getTotalAmount(List<ExecutableTradeDom> packageTransLogList) {
        Integer result = 0;
        for (ExecutableTradeDom each : packageTransLogList) {
            if (each.getActualAmount() != null) {
                result += each.getActualAmount();
            }
        }
        return df.format((double) result / 100);
    }

    private RefundVO obtainRefundVo(String orderNo, String cardNo, Integer amount, String status, Date createdAt) {

        StageOrderInfoResp stageOrderInfoResp = loanDelegator.getOrders(ParameterThreadLocal.getUid(), null, orderNo, true);
        OrderInfoResp firstOrderInfoResp = stageOrderInfoResp.getOrderInfoList().get(0);
        String cusOrderNo = firstOrderInfoResp.getCusOrderNo();
        String businessType = firstOrderInfoResp.getBusinessType();

        int stage = 0;
        List<Map<String, Object>> stagePlanList = firstOrderInfoResp.getPlanInfoList();
        for (Map<String, Object> stagePlan : stagePlanList) {
            if (StagePlanStatus.PAY_OFF.toString().equals(stagePlan.get("lendStatus").toString())) {
                stage++;
            }
        }

        String principal = df.format(firstOrderInfoResp.getPrincipal() / 100.0);
        principal = formatPrincipal(businessType, principal);

        String bankName = cardDelegator.getCardsByCardNo(cardNo).getBankName();

        return RefundVO.builder()
                .amount(df.format(amount / 100))
                .bankName(bankName)
                .productType(getProductType(businessType))
                .tailNo(getShortCardNo(cardNo))
                .refundDate(new DateTime(createdAt).toString("yyyy-MM-dd HH:mm:ss"))
                .stage(stage + "期")
                .totalStage(firstOrderInfoResp.getStage() + "期")
                .status(getRefundStatus(status))
                .businessType(businessType)
                .cusOrderNo(cusOrderNo)
                .orderNo(orderNo)
                .lendDate(LoanProductConstants.LEND_DATE_WORD + " " + new DateTime(firstOrderInfoResp.getLendTime()).toString("yyyy.MM.dd"))
                .logDesc(principal)
                .build();
    }

    private RefundVO.StatusInfo getRefundStatus(String status) {
        String refundDes = "";
        ColorEnum colorEnum = ColorEnum.BLACK;
        if (TransStatusType.PAY_FAILED.toString().equals(status)) {
            refundDes = "还款失败";
            colorEnum = ColorEnum.RED;
        } else if (TransStatusType.PAY_SUCCESS.toString().equals(status)) {
            refundDes = "还款成功";
        } else if (TransStatusType.PAY_PART_SUCCESS.toString().equals(status)) {
            refundDes = "部分还款成功";
            colorEnum = ColorEnum.RED;
        }
        return RefundVO.StatusInfo.builder().color(colorEnum.getColor()).value(refundDes).build();
    }

    private String getProductType(String businessType) {
        Map<String, String> bizTypeNameConfig = configs.getBizTypeNameConfig();
        if (MapUtils.isNotEmpty(bizTypeNameConfig) && StringUtils.isNotEmpty(bizTypeNameConfig.get(businessType))) {
            return bizTypeNameConfig.get(businessType);
        }
        return "";
    }

    private String formatPrincipal(String businessType, String principal) {
        Map<String, String> transDetailTitleConfig = configs.getTransDetailTitleConfig();
        if (MapUtils.isNotEmpty(transDetailTitleConfig) && StringUtils.isNotEmpty(transDetailTitleConfig.get(businessType))) {
            principal = String.format(transDetailTitleConfig.get(businessType), principal);
        }
        return principal;
    }

    public void saveTransLog(TransLog transLog) {
    }


    public void insertTransLogExtend(String value) {

    }

    /**
     * 根据订单重建或更新transLog数据
     *
     * @param orderNos
     */
    public void lendTransLogRebuildByOrderNo(String orderNos) {
        if (StringUtils.isEmpty(orderNos)) {
            return;
        }
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(null, null, Lists.newArrayList(orderNos.split(",")), null, false, null);
        if (ordersInfo != null && CollectionUtils.isNotEmpty(ordersInfo.getOrdersInfoList())) {
            ordersInfo.getOrdersInfoList().forEach(orderInfo -> {
                String status = TransStatusEnum.LEND_UNKNOWN.name();
                if (StageOrderStatusEnum.LENDING.name().equals(orderInfo.getLendStatus()) || StageOrderStatusEnum.EXCEED.name().equals(orderInfo.getLendStatus())) {
                    status = TransStatusEnum.LEND_SUCCESS.name();
                }
                if (StageOrderStatusEnum.LEND_FAIL.name().equals(orderInfo.getLendStatus())
                        || StageOrderStatusEnum.LOAN_DENIED.name().equals(orderInfo.getLendStatus())
                        || StageOrderStatusEnum.CANCELLED.name().equals(orderInfo.getLendStatus())) {
                    status = TransStatusEnum.LEND_FAILED.name();
                }

                //根据订单重建或更新借款交易流水
                TransLog transLog = transLogCoreService.getLendTransLogByOrderNo(orderInfo.getOrderNo(), TransType.MERCHANT_PAY.name());
                if (transLog != null) {
                    updateTransLogStatus(transLog.getTransLogId(), TransStatusType.valueOf(status), 0);
                    return;
                }
            });
        }
    }


    public List<TransLog> getChildTransLogs(String combineTransLogId) {
        List<TransLog> childTransLogs = Lists.newArrayList();
        List<TransLogExtend> transLogExtends = selectTransLogExtendByTransLogIdAndKeyWithBLOBs(combineTransLogId, TransLogExtendKey.COMBINE_ORDER);
        if (CollectionUtils.isNotEmpty(transLogExtends)) {
            Map<String, List<String>> valueMap = JSON.parseObject(transLogExtends.get(0).getValue(), Map.class);
            for (int i = 0; i < valueMap.get("combineOrder").size(); i++) {
                TransLogExample example = new TransLogExample();
                example.createCriteria().andTransLogIdEqualTo(valueMap.get("combineOrder").get(i));
                List<TransLog> tempList = transLogMapper.selectByExample(example);
                childTransLogs.add(tempList.get(0));
            }
        }
        return childTransLogs;
    }

    public Integer getInsureByOrderNoAndKey(String orderNo, String key) {
        List<TransLogExtend> transLogExtends = selectTransLogExtendByTransLogIdAndKeyWithBLOBs(orderNo, key);
        if (CollectionUtils.isEmpty(transLogExtends)) {
            return null;
        }
        return transLogExtends.size();
    }

    public String getMappingFailCause(String repayChannel, String repayMessage) {
        log.info("ProductConfigOffline {}", repayChannel);
        ConvertToSafetyMsgResp convertToSafetyMsgResp = productConfigFeignClientProxy.getStandardSpeech(ConvertToSafetyMsgReq.builder()
                .repayChannel(repayChannel)
                .repayMessage(repayMessage)
                .build());
        log.info("source repay fail cause:" + repayMessage);
        if (convertToSafetyMsgResp != null && StringUtils.isNotEmpty(convertToSafetyMsgResp.getSafetyMessage())) {
            return convertToSafetyMsgResp.getSafetyMessage();
        } else {
            return repayMessage;
        }

    }

    public TransLogExtend getTransLogExtend(String transLogId, String key) {
        List<TransLogExtend> transLogExtends = getTransLogExtends(transLogId, key);
        if (CollectionUtils.isEmpty(transLogExtends)) {
            return null;
        }
        return transLogExtends.get(0);
    }

    public List<TransLogExtend> getTransLogExtends(String transLogId, String key) {
        if (StringUtils.isEmpty(transLogId) || StringUtils.isEmpty(key)) {
            return new ArrayList<>();
        }
        return selectTransLogExtendByTransLogIdAndKeyWithBLOBs(transLogId, key);
    }

    public List<TransLogExtend> selectTransLogExtendByTransLogIdAndKeyWithBLOBs(String transLogId, String key) {
        if (transLogId == null || key == null) {
            return Lists.newArrayList();
        }
        TransLogExtendExample example = new TransLogExtendExample();
        example.createCriteria().andTransLogIdEqualTo(transLogId).andKeyEqualTo(key);
        return transLogExtendMapper.selectByExampleWithBLOBs(example);
    }

    public int insertTranslogExtend(String transLogId, String value) {
        return 0;
    }


    public int updateTransLogByPrimaryKeySelectiveWithSync(TransLog transLog) {
        int num = transLogMapper.updateByPrimaryKeySelective(transLog);
//        transLogSyncService.sync(transLog.getTransLogId());
        return num;
    }

    /**
     * 查询用户借款失败交易
     *
     * @param uid
     * @return
     */
    public List<TransLog> getLendFailedTransLog(String uid) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andUidEqualTo(uid)
                .andTransTypeIn(Lists.newArrayList(TransType.MERCHANT_PAY.name(), TransType.PARTIAL_MERCHANT_PAY.name()))
                .andStatusEqualTo(TransStatusEnum.LEND_FAILED.name())
                .andOrderNoIsNotNull();
        return transLogMapper.selectByExample(transLogExample);
    }
}

