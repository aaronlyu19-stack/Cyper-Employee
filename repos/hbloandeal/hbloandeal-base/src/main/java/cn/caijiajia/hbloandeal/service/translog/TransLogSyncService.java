package cn.caijiajia.hbloandeal.service.translog;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.InsureFeignClient;
import cn.caijiajia.hbloandeal.delegator.TradeOrderFeignClient;
import cn.caijiajia.hbloandeal.insure.req.InsureLendReq;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.insure.common.Resp.InsuredInfoResp;
import cn.caijiajia.loanproduct.common.constant.BusinessTypeEnum;
import cn.caijiajia.loanproduct.common.constant.TransLogExtendKey;
import cn.caijiajia.loanproduct.common.constant.TransStatusType;
import cn.caijiajia.loanproduct.common.constant.TransType;
import cn.caijiajia.loanproduct.domain.TransLog;
import cn.caijiajia.loanproduct.domain.TransLogExtend;
import cn.caijiajia.repayengine.common.msg.PlanRepayDetail;
import cn.caijiajia.repayengine.common.msg.RepayApplyResultMsg;
import cn.caijiajia.tradeorder.common.bo.SyncExTrade;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizCode;
import cn.caijiajia.tradeorder.common.constant.trade.TradeBizType;
import cn.caijiajia.tradeorder.common.constant.trade.TradeStatus;
import cn.caijiajia.tradeorder.common.req.trade.SyncTradeFlowReq;
import cn.caijiajia.tradeorder.common.resp.trade.SyncTradeFlowResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * Created by Terry on 2019/11/9.
 */
@Service
@Slf4j
public class TransLogSyncService {
    /**
     * 系统标识；
     */
    private static final String REQUEST_SOURCE = "hbloandeal";

    /**
     * 空值；
     */
    private static final String EMPTY_DATA = "{}";

    /**
     * 借款条件；
     */
    private static final String LEND_CONDITION_OF_TRANS_TYPE = "MERCHANT_PAY";
    private static final Set<String> LEND_CONDITION_OF_STATUS = ImmutableSet.of("LEND_SUCCESS", "LEND_FAILED", "LEND_UNKNOWN", "LEND_IN_PROCESS", "LEND_PART_SUCCESS");
    private static final Set<String> LEND_CONDITION_OF_BUSINESS_TYPE = ImmutableSet.of("MGM", "FOCUS_LOAN_CORE");

    /**
     * 还款条件；
     */
    private static final String REPAY_CONDITION_OF_TRANS_TYPE = "USER_PAY";
    private static final Set<String> REPAY_CONDITION_OF_STATUS = ImmutableSet.of("REPAYMENT_UNKNOWN", "PAY_SUCCESS", "PAY_PART_SUCCESS", "INSURE_PAY_SUCCESS", "PAY_FAILED");
    private static final Set<String> REPAY_CONDITION_OF_BUSINESS_TYPE = ImmutableSet.of("FOCUS_LOAN_CORE", "ENJOY_PAY");
    private static final Set<String> REPAY_CONDITION_OF_DEDUCT_TYPE = ImmutableSet.of("MANUAL_DEDUCT_ALL", "MANUAL_PARTIAL_DEDUCT");

    /**
     * status->handle_status 映射；
     */
    private static final Map<String, TradeStatus> STATUS_MAP_HANDLE_STATUS = new HashMap<>();

    /**
     * business_type->trade_biz_code 映射；
     */
    private static final Map<String, TradeBizCode> BUSINESS_TYPE_MAP_TRAND_BIZ_CODE = new HashMap<>();

    /**
     * deduct_type->trade_biz_code 映射；
     */
    private static final Map<String, TradeBizCode> DEDUCT_TYPE_MAP_TRADE_BIZ_CODE = new HashMap<>();

    /**
     * 流水双写开关；
     */
    private static final String NEED_TRANSLOG_SYNC = "1";

    static {

        // 初始化 status->handle_status 映射;
        STATUS_MAP_HANDLE_STATUS.put("LEND_SUCCESS", TradeStatus.SUCCESS);
        STATUS_MAP_HANDLE_STATUS.put("LEND_FAILED", TradeStatus.FAILURE);
        STATUS_MAP_HANDLE_STATUS.put("LEND_UNKNOWN", TradeStatus.PROCESSING);
        STATUS_MAP_HANDLE_STATUS.put("LEND_IN_PROCESS", TradeStatus.PROCESSING);
        STATUS_MAP_HANDLE_STATUS.put("LEND_PART_SUCCESS", TradeStatus.PART_SUCCESS);
        STATUS_MAP_HANDLE_STATUS.put("REPAYMENT_UNKNOWN", TradeStatus.PROCESSING);
        STATUS_MAP_HANDLE_STATUS.put("PAY_SUCCESS", TradeStatus.SUCCESS);
        STATUS_MAP_HANDLE_STATUS.put("PAY_PART_SUCCESS", TradeStatus.PART_SUCCESS);
        STATUS_MAP_HANDLE_STATUS.put("INSURE_PAY_SUCCESS", TradeStatus.SUCCESS);
        STATUS_MAP_HANDLE_STATUS.put("PAY_FAILED", TradeStatus.FAILURE);

        // 初始化 business_type->trade_biz_code 映射；
        BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.put("HUGE_LOAN", TradeBizCode.LEND_HUGE_LOAN);
        BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.put("CREDIT_TRANSACTION", TradeBizCode.LEND_CREDIT_TRANSACTION);
        BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.put("JXD_API", TradeBizCode.LEND_JXD_API);
        BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.put("TRAFFIC_TRANSFER", TradeBizCode.LEND_BALANCE_TRANSFER);
        BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.put("TT_CASH", TradeBizCode.LEND_CASH);
        BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.put("BUSINESS_LOAN", TradeBizCode.LEND_BUSINESS_LOAN);


        // 初始化 deduct_type->trade_biz_code 映射；
        DEDUCT_TYPE_MAP_TRADE_BIZ_CODE.put("INSURE_PAY", TradeBizCode.REPAY_INSURE_PAY);
        DEDUCT_TYPE_MAP_TRADE_BIZ_CODE.put("MANUAL_REPAY", TradeBizCode.REPAY_MANUAL_REPAY);
        DEDUCT_TYPE_MAP_TRADE_BIZ_CODE.put("AUTO_DEDUCT", TradeBizCode.REPAY_AUTO_DEDUCT);
    }

    @Autowired
    private Configs configs;

    @Autowired
    private TradeOrderFeignClient tradeOrderFeignClient;

    @Autowired
    private InsureFeignClient insureDelegator;

    public void sync(String transLogId) {
        try {

            // 流水双写开关；
            if (!NEED_TRANSLOG_SYNC.equals(configs.getTransLogSyncSwitch())) {
                log.info("流水双写开关(translog_sync_switch)尚未打开，目前值为（{}），为{}时打开；", configs.getTransLogSyncSwitch(), NEED_TRANSLOG_SYNC);
                return;
            }

            // 获取父流水(普通流水只有一笔父流水，而打包还款还会有一笔到多笔自流水)
            TransLog transLog = obtainParentTransLog(transLogId);
            if (transLog == null) {
                return;
            }

            // 数据是否需要同步
            if (!match(transLog)) {
                log.info("不符合流水同步的数据要求，transLogId:{}，uid：{}", transLog.getTransLogId(), ParameterThreadLocal.getUid());
                return;
            }

            //获取SyncTradeFlowReq对象；
            SyncTradeFlowReq syncTradeFlowReq = obtainSyncTradeFlowReq(transLog);

            // 发送数据；
            sendSyncTradeFlowReq(syncTradeFlowReq);

        } catch (Exception e) {
            log.error("流程同步异常，transLogId：{}", transLogId, e);
        }
    }

    //---------------------------------------------------------------------
    // 以下是 - 发送数据；
    //---------------------------------------------------------------------

    private void sendSyncTradeFlowReq(SyncTradeFlowReq req) {
        SyncTradeFlowResp resp = tradeOrderFeignClient.syncTradeFlow(req);
        log.info("调用流水同步接口响应：{},transLogId:{},uid:{}", JSON.toJSONString(resp), req.getBizSerial(), ParameterThreadLocal.getUid());
    }


    //---------------------------------------------------------------------
    // 以下是-获取，组装参数；
    //---------------------------------------------------------------------

    private SyncTradeFlowReq obtainSyncTradeFlowReq(TransLog transLog) {
        SyncTradeFlowReq req = SyncTradeFlowReq.builder()
                .uid(transLog.getUid())
                .bizSerial(transLog.getTransLogId())
                .frontBizNo(transLog.getIncomeSerial())
                .tradeBizType(getTradeBizType(transLog.getTransType()))
                .amount(transLog.getAmount())
                .actualAmount(obtainActualAmountForTransLog(transLog))
                .tradeInfo(EMPTY_DATA)
                .handleStatus(STATUS_MAP_HANDLE_STATUS.get(transLog.getStatus()))
                .handleDesc(obtainHandleDesc(transLog))
                .requestSource(REQUEST_SOURCE)
                .extend(getExtendFromTransLog(transLog))
                .createdAt(transLog.getCreatedAt())
                .updatedAt(transLog.getUpdatedAt())
                .build();

        List<SyncExTrade> syncExTrades = obtainSyncExTradeList(transLog, req);
        req.setSyncExTradeList(syncExTrades);
        return req;
    }

    private List<SyncExTrade> obtainSyncExTradeList(TransLog transLog, SyncTradeFlowReq syncTradeFlowReq) {
        List<SyncExTrade> returnList = Lists.newArrayList();

        // 借款
        // 对于普通的借款流水，需要将借款数据转换成一个SyncExTrade对象，存储到tradeOrder的executableTrade表中；
        // 对于带有保险的借款流水，需要将借款数据和保险数据，分别转换成一个SyncExTrade对象，也就是executableTrade中会有两条数据；
        if (TransType.MERCHANT_PAY.name().equals(transLog.getTransType())) {

            // 将借款数据转换成SyncExTrade对象；
            returnList.add(buildSyncExTradeListFromTransLog(transLog));

            // 获取拓展信息；
            List<TransLogExtend> transLogExtendList = obtainTransLogExtendList(transLog);
            if (CollectionUtils.isEmpty(transLogExtendList)) {
                return returnList;
            }

            // 获取保险金额；
            int amount = getMerchantPayInsureAmount(transLog, transLogExtendList);

            SyncExTrade syncExTrade = new SyncExTrade();
            syncExTrade.setOrderNo(LPUtils.nvl(transLog.getOrderNo(), ""));
            syncExTrade.setTradeBizCode(TradeBizCode.LEND_INSURE);
            syncExTrade.setAmount(amount);
            syncExTrade.setActualAmount(obtainActualAmountForInsure(transLog.getStatus(), amount));
            syncExTrade.setExtend(EMPTY_DATA);
            syncExTrade.setTradeDigest(EMPTY_DATA);
            syncExTrade.setHandleStatus(STATUS_MAP_HANDLE_STATUS.get(transLog.getStatus()));
            syncExTrade.setHandleDesc(STATUS_MAP_HANDLE_STATUS.get(transLog.getStatus()).getCaption());
            syncExTrade.setTradeInfo(EMPTY_DATA);
            syncExTrade.setCreatedAt(transLog.getCreatedAt());
            syncExTrade.setUpdatedAt(transLog.getUpdatedAt());

            returnList.add(syncExTrade);
        }
        // 还款
        // 对于普通的单条还款流失，需要将还款数据转换成SyncExTrade对象，存储到tradeOrder的executableTrade表中；
        // 对于打包还款数据，将所有的子流水分别转换成SyncExTrade对象，存储到executableTrade表中；
        else {
            // 获取子流水；
            List<TransLog> subTransLogList = obtainSubTransLogs(transLog.getTransLogId());
            if (CollectionUtils.isEmpty(subTransLogList)) {

                // 当没有子流水时，也就是该数据为一条普通的还款数据，此时，将还款数据转换成一条SyncExTrade数据；
                returnList.add(buildSyncExTradeListFromTransLog(transLog));
                return returnList;
            }

            //TransLog(子流水)->SyncExTrade
            Integer totalAmount = 0;
            Integer totalSuccessAmount = 0;
            List<String> orderNoList = new ArrayList<>(subTransLogList.size());
            for (TransLog each : subTransLogList) {
                SyncExTrade syncExTrade = new SyncExTrade();
                syncExTrade.setOrderNo("");
                syncExTrade.setTradeBizCode(getTradeBizCodeFromTransLog(each));
                syncExTrade.setAmount(each.getAmount());
                syncExTrade.setActualAmount(each.getSuccessAmount());
                syncExTrade.setExtend(obtainExtendForSubTrade(each));
                syncExTrade.setTradeDigest(obtainTradeDigest(each.getTransLogId()));
                syncExTrade.setHandleStatus(STATUS_MAP_HANDLE_STATUS.get(each.getStatus()));
                syncExTrade.setTradeInfo(EMPTY_DATA);
                syncExTrade.setHandleDesc(obtainHandleDesc(each));
                syncExTrade.setCreatedAt(each.getCreatedAt());
                syncExTrade.setUpdatedAt(each.getUpdatedAt());
                returnList.add(syncExTrade);

                if (TransStatusType.PAY_SUCCESS.name().equals(each.getStatus())
                        || TransStatusType.PAY_PART_SUCCESS.name().equals(each.getStatus())) {
                    totalSuccessAmount += each.getSuccessAmount();
                }
                totalAmount += each.getAmount();
                orderNoList.add(each.getOrderNo());
            }

            // 设置父流水的总金额；
            syncTradeFlowReq.setAmount(totalAmount);
            syncTradeFlowReq.setActualAmount(totalSuccessAmount);

            // 将自流水的所有单号都记录到父流水的extend中的order_no中；
            String extend = syncTradeFlowReq.getExtend();
            JSONObject jsonObject = JSON.parseObject(extend);
            jsonObject.put("order_no", StringUtils.join(orderNoList, ","));
            syncTradeFlowReq.setExtend(jsonObject.toJSONString());
        }
        return returnList;
    }

    /**
     * 将单笔的借还款数据（非打包还款数据）转换成SyncExTrade对象；
     * 也就是转换成executableTrade中一条数据；
     */
    private SyncExTrade buildSyncExTradeListFromTransLog(TransLog transLog) {
        SyncExTrade syncExTrade = new SyncExTrade();
        syncExTrade.setOrderNo(LPUtils.nvl(transLog.getOrderNo(), ""));
        syncExTrade.setTradeBizCode(getTradeBizCodeFromTransLog(transLog));
        syncExTrade.setAmount(transLog.getAmount());
        syncExTrade.setActualAmount(obtainActualAmountForTransLog(transLog));
        syncExTrade.setExtend(getExtendFromTransLog(transLog));
        syncExTrade.setTradeDigest(obtainTradeDigest(transLog.getTransLogId()));
        syncExTrade.setHandleStatus(STATUS_MAP_HANDLE_STATUS.get(transLog.getStatus()));
        syncExTrade.setTradeInfo(EMPTY_DATA);
        syncExTrade.setHandleDesc(obtainHandleDesc(transLog));
        syncExTrade.setCreatedAt(transLog.getCreatedAt());
        syncExTrade.setUpdatedAt(transLog.getUpdatedAt());
        return syncExTrade;
    }

    /**
     * 获取保借款数据中的保险金额；
     * 1，优先从insure中获取；
     * 2，由于消息消费的原因，在执行此处代码时，insure中的数据可能尚未落地，此时使用客户端中传过来的保险数据；
     */
    private int getMerchantPayInsureAmount(TransLog transLog, List<TransLogExtend> transLogExtendList) {

        // 从 TransLogExtend 中获取保险信息；
        int amount = 0;
        InsuredInfoResp resp = insureDelegator.insuredInfoQuery(transLog.getOrderNo());
        log.info("流水双写-借款-保险数据-请求insure中的保险数据：{}", JSON.toJSONString(resp));
        if (resp != null && CollectionUtils.isNotEmpty(resp.getLoanExtendinfo())) {
            for (InsuredInfoResp.InsureExtendInfo each : resp.getLoanExtendinfo()) {
                String premium = each.getPremium();
                BigDecimal bigDecimal = new BigDecimal(premium);
                int temp = bigDecimal.multiply(BigDecimal.valueOf(100)).intValue();
                amount += temp;
            }
        }

        // 流水消息过来的时候，insure 系统的保险数据可能还没落地，此时直接使用客户端传过来的保险数据；
        if (amount == 0) {
            TransLogExtend transLogExtend = transLogExtendList.get(0);
            String value = transLogExtend.getValue();
            log.info("流水双写-借款-保险数据-从transLogExtend的value中获取amount：{}", value);
            if (StringUtils.isNotBlank(value)) {
                InsureLendReq insureLendReq = JSON.parseObject(value, InsureLendReq.class);
                if (insureLendReq != null && CollectionUtils.isNotEmpty(insureLendReq.getInsureContentList())) {
                    for (InsureLendReq.InsureInfo each : insureLendReq.getInsureContentList()) {
                        amount += Integer.valueOf(each.getAmount());
                    }
                }
            }
        }
        return amount;
    }

    @Autowired
    private TransLogCoreService transLogCoreService;

    /**
     * 构建打包还款时，子流水的拓展字段；
     * 在获取还款详情时，需要以下字段，该字段在 SyncExTrade 对象中没有存储，只能放置到扩展字段中；
     */
    private String obtainExtendForSubTrade(TransLog each) {
        TransLogExtend transLogExtend = transLogCoreService.getTransLogExtend(each.getTransLogId(), TransLogExtendKey.STAGE_REPAYMENT_INFO);

        Map<String, String> extendMap = new HashMap<>(8);
        extendMap.put("orderNo", each.getOrderNo());
        extendMap.put("status", each.getStatus());
        extendMap.put("deductType", each.getDeductType());
        extendMap.put("transType", each.getTransType());
        if (transLogExtend != null) {
            extendMap.put("stageRepaymentInfo", transLogExtend.getValue());
        }
        return JSON.toJSONString(extendMap);
    }

    /**
     * 根据 transLogId 获取数据；
     * 该数据可能不是父流水，在后续的条件判断中会被过滤；
     */
    private TransLog obtainParentTransLog(String transLogId) {
        TransLog transLog = transLogCoreService.getTransLogByTransLogId(transLogId);
        log.info("流水同步-准备同步的流水数据：{},uid:{}", JSON.toJSONString(transLog), ParameterThreadLocal.getUid());
        return transLog;
    }

    /**
     * 获取子流水；
     */
    private List<TransLog> obtainSubTransLogs(String parentTransLogId) {
        return transLogCoreService.listSubTransLogByParentTransLogId(parentTransLogId);
    }

    /**
     * 获取 TransLogExtend 数据；
     * 对于拓展数据，目前只关心保险数据（TransLogExtendKey.LEND_INSURE_KEY）
     */
    private List<TransLogExtend> obtainTransLogExtendList(TransLog transLog) {

        // 还款时不会产生保险数据；
        if (TransType.USER_PAY.name().equals(transLog.getTransType())) {
            return Lists.newArrayList();
        }

        // 根据transLogId获取数据；
        String transLogId = transLog.getTransLogId();
        List<TransLogExtend> listForTransLogId = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLogId, TransLogExtendKey.LEND_INSURE_KEY);

        // 老版部分数据，将orderNo存入了transLogId，再根据transLogId获取数据；
        String orderNo = transLog.getOrderNo();
        List<TransLogExtend> listForOrderNo = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(orderNo, TransLogExtendKey.LEND_INSURE_KEY);

        // 返回数据；
        List<TransLogExtend> returnList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(listForTransLogId)) {
            returnList.addAll(listForTransLogId);
        }
        if (CollectionUtils.isNotEmpty(listForOrderNo)) {
            returnList.addAll(listForOrderNo);
        }
        return returnList;
    }

    private TradeBizCode getTradeBizCodeFromTransLog(TransLog transLog) {
        if (TransType.USER_PAY.name().equals(transLog.getTransType())) {
            return DEDUCT_TYPE_MAP_TRADE_BIZ_CODE.get(transLog.getDeductType());
        } else if (TransType.MERCHANT_PAY.name().equals(transLog.getTransType())) {
            TradeBizCode tradeBizCode = BUSINESS_TYPE_MAP_TRAND_BIZ_CODE.get(transLog.getBusinessType());
            if (tradeBizCode != null) {
                return tradeBizCode;
            }
            if (BusinessTypeEnum.CASH.name().equals(transLog.getBusinessType())) {
                return getTrandeBizCodeForCash(transLog);
            } else if (BusinessTypeEnum.BALANCE_TRANSFER.name().equals(transLog.getBusinessType())) {
                return getTransBizCodeForBalanceTransfer(transLog);
            }
        }
        return null;
    }

    private TradeBizCode getTrandeBizCodeForCash(TransLog transLog) {
        List<TransLogExtend> transLogExtendList = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLog.getTransLogId(), TransLogExtendKey.LEND_LARGE_LOAN);
        if (CollectionUtils.isNotEmpty(transLogExtendList)) {
            return TradeBizCode.LEND_LARGE_LOAN;
        }

        transLogExtendList = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLog.getTransLogId(), TransLogExtendKey.BIZ_TYPE_TAG);
        if (CollectionUtils.isNotEmpty(transLogExtendList)) {
            for (TransLogExtend each : transLogExtendList) {
                if (each.getValue().contains("REPAY_ANY")) {
                    return TradeBizCode.LEND_CASH_REPAY_ANY;
                }
            }
        }
        return TradeBizCode.LEND_CASH;
    }

    private TradeBizCode getTransBizCodeForBalanceTransfer(TransLog transLog) {
        List<TransLogExtend> transLogExtendList = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLog.getTransLogId(), TransLogExtendKey.BIZ_TYPE_TAG);
        if (CollectionUtils.isNotEmpty(transLogExtendList)) {
            for (TransLogExtend each : transLogExtendList) {
                if (each.getValue().contains("REPAY_ANY")) {
                    return TradeBizCode.LEND_BALANCE_TRANSFER_REPAY_ANY;
                }
            }
        }
        return TradeBizCode.LEND_BALANCE_TRANSFER;
    }

    public TradeBizType getTradeBizType(String transType) {
        if (TransType.MERCHANT_PAY.name().equals(transType)) {
            return TradeBizType.LEND;
        } else if (TransType.USER_PAY.name().equals(transType)) {
            return TradeBizType.REPAY;
        } else {
            return null;
        }
    }

    private String getExtendFromTransLog(TransLog transLog) {

        Map<String, Object> map = new HashMap<>(16);
        map.put("repay_channel", transLog.getRepayChannel());
        map.put("deduct_type", transLog.getDeductType());
        map.put("merchant", transLog.getMerchant());
        map.put("order_no", transLog.getOrderNo());
        map.put("business_type", transLog.getBusinessType());
        map.put("card_no", transLog.getCardNo());

        TransLogExtend transLogExtendOfLoanDetailUrl = transLogCoreService.getTransLogExtend(transLog.getTransLogId(), TransLogExtendKey.LOAN_DETAIL_URL);
        if (transLogExtendOfLoanDetailUrl != null) {
            map.put("loan_detail_url", transLogExtendOfLoanDetailUrl.getValue());
        }

        List<TransLogExtend> transLogExtendList = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLog.getTransLogId(), TransLogExtendKey.LOAN_CHANNEL);
        map.put("loanChannel", CollectionUtils.isNotEmpty(transLogExtendList) ? transLogExtendList.get(0).getValue() : null);

        String s = JSON.toJSONString(map);
        log.info("流水双写-extend：{},uid:{}", s, transLog.getUid());
        return s;
    }

    private String obtainHandleDesc(TransLog transLog) {

        String transLogId = transLog.getTransLogId();
        String status = transLog.getStatus();
        TradeStatus tradeStatus = STATUS_MAP_HANDLE_STATUS.get(status);

        if (TradeStatus.FAILURE.equals(tradeStatus) || TradeStatus.PART_SUCCESS.equals(tradeStatus)) {
            List<TransLogExtend> transLogExtendList = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLogId, TransLogExtendKey.REPAY_FAILED_LOG_KEY);
            if (CollectionUtils.isNotEmpty(transLogExtendList)) {
                return transLogExtendList.get(0).getValue();
            }
        }
        return tradeStatus != null ? tradeStatus.getCaption() : EMPTY_DATA;
    }

    private Integer obtainActualAmountForTransLog(TransLog transLog) {

        // 借款数据（状态为成功时，取amount值，失败时，取0）；
        if (TransType.MERCHANT_PAY.name().equals(transLog.getTransType())) {
            if (Lists.newArrayList(TransStatusType.LEND_PART_SUCCESS.name(), TransStatusType.LEND_SUCCESS.name()).contains(transLog.getStatus())) {
                return com.google.common.base.Optional.fromNullable(transLog.getAmount()).or(0);
            }
            return 0;
        }
        // 还款数据，直接使用successAmount值；
        else if (TransType.USER_PAY.name().equals(transLog.getTransType())) {
            return com.google.common.base.Optional.fromNullable(transLog.getSuccessAmount()).or(0);
        } else {
            return 0;
        }
    }

    private Integer obtainActualAmountForInsure(String status, Integer amount) {
        ImmutableList<String> list = ImmutableList.of(
                TransStatusType.LEND_PART_SUCCESS.name(),
                TransStatusType.LEND_SUCCESS.name(),
                TransStatusType.PAY_SUCCESS.name(),
                TransStatusType.PAY_PART_SUCCESS.name(),
                TransStatusType.INSURE_PAY_SUCCESS.name()
        );
        if (list.contains(status) && amount != null) {
            return amount;
        }
        return 0;
    }

    private String obtainTradeDigest(String transLogId) {
        List<TransLogExtend> transLogExtendList = transLogCoreService.listTransLogExtendByTransLogIdAndKeyWithBLOBs(transLogId, TransLogExtendKey.REPAY_FAILED_LOG_KEY);
        if (CollectionUtils.isEmpty(transLogExtendList)) {
            return EMPTY_DATA;
        }

        String value = transLogExtendList.get(0).getValue();
        if (StringUtils.isBlank(value)) {
            return EMPTY_DATA;
        }

        JSONObject jsonObject = JSON.parseObject(value);
        RepayApplyResultMsg repayApplyResultMsg = new RepayApplyResultMsg();
        repayApplyResultMsg.setMessage(jsonObject.getString("failedCause"));
        repayApplyResultMsg.setRepayDetailList(
                Lists.newArrayList(
                        PlanRepayDetail.builder()
                                .repayChannel(jsonObject.getString("deductChannel"))
                                .build()
                )
        );
        return JSON.toJSONString(repayApplyResultMsg);
    }


    //---------------------------------------------------------------------
    // 以下是-数据是否满足同步的要求；
    //---------------------------------------------------------------------

    private boolean match(TransLog transLog) {
        return matchDataCondition(transLog)
                && (matchLendCondition(transLog) || matchRepayCondition(transLog))
                && notRepayData(transLog);
    }

    /**
     * hbloandeal的新还款流程的流水数据，已经写入了tradeOrder，此处不需要重复双写；
     */
    private boolean notRepayData(TransLog transLog) {
        return !"hbloandeal".equals(transLog.getOrderDescrible());
    }

    /**
     * 是否匹配-同步数据的条件；
     */
    private boolean matchDataCondition(TransLog transLog) {

        // 要求该数据不能为自流水，也就是parentLogId不为空；
        boolean isSubData = StringUtils.isNotBlank(transLog.getParentLogId());
        if (isSubData) {
            log.info("该流水parentLogId不为空，不满足匹配条件，uid:{},transLogId:{}", ParameterThreadLocal.getUid(), transLog.getTransLogId());
            return false;
        }

        // 要求还款数据，uid以jxd开头的数据不处理;
        boolean matchNotPrefixJxdWhenRepay = TransType.USER_PAY.name().equals(transLog.getTransType())
                && transLog.getUid().startsWith("jxd");
        if (matchNotPrefixJxdWhenRepay) {
            log.info("该数据为还款数据，且uid以jxd开头，不需处理，uid:{},transLogId:{}", ParameterThreadLocal.getUid(), transLog.getTransLogId());
            return false;
        }

        return true;
    }

    /**
     * 是否匹配-同步借款数据的条件；
     */
    private boolean matchLendCondition(TransLog transLog) {
        boolean matchTransType = LEND_CONDITION_OF_TRANS_TYPE.equals(transLog.getTransType());
        boolean matchStatus = LEND_CONDITION_OF_STATUS.contains(transLog.getStatus());
        boolean matchBusinessType = !LEND_CONDITION_OF_BUSINESS_TYPE.contains(transLog.getBusinessType());
        log.info("是否匹配-同步借款数据的条件：uid:{},matchTransType:{},matchStatus:{},matchBusinessType:{},transLogId:{}",
                ParameterThreadLocal.getUid(), matchTransType, matchStatus, matchBusinessType, transLog.getTransLogId());
        return matchTransType && matchStatus && matchBusinessType;
    }

    /**
     * 是否匹配-同步还款数据的条件；
     */
    private boolean matchRepayCondition(TransLog transLog) {
        boolean matchTransType = REPAY_CONDITION_OF_TRANS_TYPE.equals(transLog.getTransType());
        boolean matchStatus = REPAY_CONDITION_OF_STATUS.contains(transLog.getStatus());
        boolean matchBusinessType = StringUtils.isBlank(transLog.getBusinessType()) || !REPAY_CONDITION_OF_BUSINESS_TYPE.contains(transLog.getBusinessType());
        boolean matchDeductType = !REPAY_CONDITION_OF_DEDUCT_TYPE.contains(transLog.getDeductType());
        boolean matchParentLogId = StringUtils.isBlank(transLog.getParentLogId());

        log.info("是否匹配-同步还款数据的条件：uid:{},matchTransType:{},matchStatus:{},matchBusinessType:{},matchDeductType:{},matchParentLogId:{},transLogId:{}",
                ParameterThreadLocal.getUid(), matchTransType, matchStatus, matchBusinessType, matchDeductType, matchParentLogId, transLog.getTransLogId());
        return matchTransType && matchStatus && matchBusinessType && matchDeductType && matchParentLogId;
    }
}
