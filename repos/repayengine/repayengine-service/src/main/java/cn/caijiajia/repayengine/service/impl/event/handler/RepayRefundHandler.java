package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.cardengine.common.constant.SystemNoCode;
import cn.caijiajia.cardengine.common.req.defaultcard.DefaultDebitCardQueryReq;
import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import cn.caijiajia.cardengine.feign.SignDebitCardFeignClient;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feignclient.CardFeignClient;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productbase.common.resp.DefaultCardResp;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.CardClient;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RefundResultStatus;
import cn.caijiajia.repayengine.common.enums.RefundScene;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.msg.RefundResultMsg;
import cn.caijiajia.repayengine.domain.bill.refund.RefundBill;
import cn.caijiajia.repayengine.domain.bill.refund.RefundExtInfoCode;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.refund.RefundInvokerResponse;
import cn.caijiajia.repayengine.domain.bo.wrapper.AccountWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IRefundBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.producer.RepayEngineProducer;
import cn.caijiajia.repayengine.service.refund.RefundService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.enums.BizTypeCode;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.RateLimiter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用于退款流程处理
 */
@Slf4j
@Service
public class RepayRefundHandler implements IEventHandler {
    private static final String KEY_REPAY_APPLY_NO = "repayApplyNo";
    private static final String KEY_REFUND_BILL_NO = "refundBillNo";
    // 消息限流
    private static final String PERMITS_PER_SECOND = "permitsPerSecond";
    private static final String RETRY_MSG = "处理中:";
    private static final String BLACK_KEY = "black";
    private static final String WHITE_KEY = "white";
    private static final String DESC_KEY = "desc";
    // 日志前缀，方便查找日志
    private static final String HANDLER_BIZ_PRE = "[RepayRefundHandler_V1.1.0]";
    // 临时性黑白名单维度
    private static final List<String> STRATEGY_ITEMS = Arrays.asList("uid", "cardNo", "repayApplyNo", "refundBillNo");
    // 消息限流
    @SuppressWarnings("UnstableApiUsage")
    private static final RateLimiter rateLimiter = RateLimiter.create(0.5);


    @Autowired
    private IRepaymentBillService repaymentBillService;
    @Autowired
    private IRefundBillService refundBillService;
    @Autowired
    private RefundService refundService;
    @Autowired
    private LoanClient loanClient;

    @Resource(name = "repayengine")
    private RedisClient redisClient;
    @Autowired
    private AccountClient accountClient;
    @Autowired
    private CardClient cardClient;
    @Autowired
    private SignDebitCardFeignClient signDebitCardFeignClient;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Autowired
    private Configs configs;
    @Autowired
    private RepayEngineProducer repayEngineProducer;

    @Override
    public HandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");

        if (!EventType.EVENTTYPE_REPAY_REFUND.equals(event.getEventType())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "当前handler无法处理此类型的事件：" + event.getEventType());
        }
        if (event.getEventData() == null) {
            //log.info(HANDLER_BIZ_PRE + "eventDate为空，EventNo:" + event.getEventNo());
            return HandleResult.success();
        }
        // 设置限流器
        setRateLimiterRate(event.getEventData().get(PERMITS_PER_SECOND));

        //获取需要处理的还款单
        List<RefundBill> refundBills = getRefundBillList4Event(event);

        int count = refundBills.size();
        int initCount = 0;
        int processingCount = 0;
        int finishCount = 0;

        for (RefundBill refundBill : refundBills) {
            switch (refundBill.getRefundStatus()) {
                case INIT:
                    //case RETRY:
                    // 此处的retry并不是重复退款，而是由于网络异常等原因导致没有调用到paymentCore，本质上还是INIT，极端情况才会发生, 第一期不考虑这个情况，异常就认为失败
                    initCount++;
                    // 退款逻辑
                    refundService(refundBill);
                    if (refundBill.getRefundStatus().isFinishedStatus()) {
                        initCount--;
                        finishCount++;
                    }
                    break;
                case PRE_REFUND:
                    // 更新为退款中 -- 这是中间状态，正常情况不会走这个分支
                    updateRefundBillStatusWithDesc(refundBill, RefundStatus.REFUNDING, "恢复正常状态，PRE_REFUND转REFUNDING");
                    processingCount++;
                    if (refundBill.getRefundStatus().isFinishedStatus()) {
                        processingCount--;
                        finishCount++;
                    }
                    break;
                case REFUNDING:
                    // 查询逻辑
                    queryResultService(refundBill);
                    processingCount++;
                    if (refundBill.getRefundStatus().isFinishedStatus()) {
                        processingCount--;
                        finishCount++;
                    }
                    break;
                case REFUND_SUCCESS:
                case REFUND_FAILED:
                case ABORTED:
                    // 终态，什么都不做
                    finishCount++;
                    break;
                default:
                    log.warn(HANDLER_BIZ_PRE + "未知状态：" + refundBill.getRefundStatus());
            }
            //为了防止并发情况下推送信息缺失，将推动节点统一到switch case后置处理
            List<RefundBill> updatedRefundBillList = refundBillService.getByRefundBillNo(refundBill.getRefundBillNo());
            updatedRefundBillList.stream().filter(item -> RefundStatus.ABORTED != item.getRefundStatus()).forEach(this::refundResultNotice);
        }

        if (finishCount == count) {
            return HandleResult.success();
        }
        return HandleResult.retry(RETRY_MSG + buildRepayRefundDesc(count, initCount, processingCount, finishCount));
    }

    /**
     * 退款结果通知：退款成功或失败时触发
     * 1. 退款成功：推送loan入账 + 发送MQ消息
     * 2. 退款失败：仅发送MQ消息
     */
    private void refundResultNotice(RefundBill refundBill) {
        boolean isSuccess = RefundStatus.REFUND_SUCCESS.equals(refundBill.getRefundStatus());
        boolean isFailed = RefundStatus.REFUND_FAILED.equals(refundBill.getRefundStatus());

        // 非终态不处理
        if (!isSuccess && !isFailed) {
            return;
        }

        if (isSuccess && configs.getRefundToLoanSwitch()) {
            RefundIncomeReq incomeReq = RefundIncomeReq.builder()
                    .orderNo(refundBill.getStageOrderNo())
                    .refundAmount(refundBill.getRefundAmount())
                    .requestSerial(refundBill.getIncomeSerialNo())
                    //DEBIT-溢缴款 DEBIT_CARD-银行卡
                    .transDate(refundBill.getRefundResultDatetime())
                    .refundChannel(refundBill.getPayType())
                    .requestType(RefundIncomeReq.RequestEnum.REFUNDED)
                    .repaySerNo(refundBill.getRepayApplyNo()).build();
            log.info(HANDLER_BIZ_PRE + "返现结束推送loan详细信息：" + incomeReq.toString());
            loanClient.orderRefundIncome(incomeReq);
        }

        if(CommonConst.FLAG_Y.equals(configs.getRefundSendMsgConf())){
            //发送返现结果消息（成功或失败）。API渠道需要。
            repayEngineProducer.sendRefundResultMsg(RefundResultMsg.builder()
                    .uid(refundBill.getUid())
                    .repayApplyNo(refundBill.getRepayApplyNo())
                    .orderNo(refundBill.getStageOrderNo())
                    .refundBillNo(refundBill.getRefundBillNo())
                    .refundType("EARLY_SETTLE")
                    .payType(refundBill.getPayType())
                    .payNo(refundBill.getCardNo())
                    .refundResultDate(refundBill.getRefundResultDatetime())
                    .refundAmount(refundBill.getRefundAmount())
                    .refundStatus(isSuccess ? RefundResultStatus.SUCCESS.name() : RefundResultStatus.FAILURE.name())
                    .desc(refundBill.getRefundStatus().getCaption())
                    .refundScene(refundBill.extInfoGetString(RefundExtInfoCode.REFUND_SCENE).orElse(null))
                    .build());
        }
    }

    private List<RefundBill> getRefundBillList4Event(Event event) {
        String refundBillNo = event.getEventData().get(KEY_REFUND_BILL_NO);
        List<RefundBill> refundBills = StringUtils.isEmpty(refundBillNo) ? null : refundBillService.getByRefundBillNo(refundBillNo);
        if (CollectionUtils.isEmpty(refundBills)) {
            String repayApplyNo = event.getEventData().get(KEY_REPAY_APPLY_NO);
            refundBills = StringUtils.isEmpty(repayApplyNo) ? new ArrayList<>() : refundBillService.getByRepayApplyNo(repayApplyNo);
        }
        return refundBills;
    }

    /**
     * 消息限流, 最小不能为0，会报错
     *
     * @param permitsPerSecond 设置每秒允许通过的流量
     */
    @SuppressWarnings("UnstableApiUsage")
    private void setRateLimiterRate(String permitsPerSecond) {
        //重置限流器
        double permits = StringUtils.isEmpty(permitsPerSecond) ? 0.5 : Double.parseDouble(permitsPerSecond);
        if (rateLimiter.getRate() != permits) {
            // 默认最小为0.5其实不会起作用，内部使用处判断至少为1时才能限流
            rateLimiter.setRate(permits == 0 ? 0.5 : permits);
        }
    }

    /**
     * 退款条件检查：检查结果为true时才能后续退款操作
     *
     * @param refundBill 返现单
     * @return boolean
     */
    private boolean checkCondition(RefundBill refundBill) {
        // 退款白名单
        if (checkBlackOrWhiteNameList(refundBill, WHITE_KEY)) {
            return true;
        }
        // 退款黑名单
        if (checkBlackOrWhiteNameList(refundBill, BLACK_KEY)) {
            return false;
        }

        // 通用API退款场景无关联还款单，跳过还款单检查
        RefundScene refundScene = refundBill.extInfoGetString(RefundExtInfoCode.REFUND_SCENE)
                .map(s -> { try { return RefundScene.valueOf(s); } catch (Exception e) { return null; } })
                .orElse(null);
        boolean skipRepaymentCheck = refundScene != null && configs.getRefundSkipRepaymentCheckScenes().contains(refundScene);
        if (!skipRepaymentCheck) {
            // 检查还款单状态 --> 还款成功
            RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(refundBill.getRepayentBillNo(), false);
            if (repaymentBill == null || (!RepayStatus.SUCCESS.equals(repaymentBill.getRepayStatus()) && !RepayStatus.PART_SUCCESS.equals(repaymentBill.getRepayStatus()))) {
                log.info(HANDLER_BIZ_PRE + "还款单尚未成功repaymentBillNo：" + refundBill.getRepayentBillNo() + ", repayStatus:" + (repaymentBill == null ? "null" : repaymentBill.getRepayStatus()));
                updateRefundBillStatusWithDesc(refundBill, RefundStatus.ABORTED,
                        "还款单尚未成功repaymentBillNo：" + refundBill.getRepayentBillNo() + ", repayStatus" + (repaymentBill == null ? "null" : repaymentBill.getRepayStatus()));
                return false;
            }
        }

        // 检查订单状态 STATUS=PAY_OFF 且PAY_OFF_DATE[结清时间，非还款提交时间]=D（无法确认是当次还款导致的PAY_OFF）
        List<StageOrderWrapper> stageOrderWrapperList = loanClient.getOrderDetailByConditions(
                refundBill.getUid(),
                null,
                Lists.newArrayList(refundBill.getStageOrderNo()),
                Lists.newArrayList(StageOrderStatus.PAY_OFF.name()));

        if (CollectionUtils.isEmpty(stageOrderWrapperList)) {
            // log.info(HANDLER_BIZ_PRE + "订单尚未结清 stageOrderNo：" + refundBill.getStageOrderNo());
            updateRefundBillStatusWithDesc(refundBill, RefundStatus.ABORTED, "订单尚未结清：" + refundBill.getStageOrderNo());
            return false;
        }

        List<StageOrderWrapper> refundStageOrderWrapperList = loanCoreQueryService.listStagePlanInfo(refundBill.getUid(), Lists.newArrayList(refundBill.getStageOrderNo()));
        Integer leftRefundAmt = CollectionUtils.isEmpty(stageOrderWrapperList) ? 0 : refundStageOrderWrapperList.get(0).getSchdLeftRefundAmt();
        if (IntegerUtil.subtract(leftRefundAmt, refundBill.getRefundAmount()) != 0) {
            updateRefundBillStatusWithDesc(refundBill, RefundStatus.ABORTED, "应返现金额与订单提前结清可返现金额不符，订单当前可返现" + leftRefundAmt);
            return false;
        }

        // 还款返现业务：“应退金额大于还款返现可退金额”、“应退金额小于还款返现可退金额”
        StageOrderWrapper stageOrder = stageOrderWrapperList.get(0);
        StageOrderWrapper.StagePlan lastPlan = stageOrder.getStagePlanList().stream().sorted(
                Comparator.comparing(StageOrderWrapper.StagePlan::getStagePlanNo, Comparator.reverseOrder()))
                .collect(Collectors.toList()).get(0);
        long payOffDayInterval = DateUtil.between(DateUtil.toLocalDateTime(lastPlan.getRepaidAt()), LocalDateTime.now(), ChronoUnit.DAYS);
        if (payOffDayInterval < 1) {
            log.info(HANDLER_BIZ_PRE + "只退款1天前结清的, stageOrderNo：" + refundBill.getStageOrderNo());
            return false;
        }

        // 最大返现金额限制，返现金额不能超过息费和
        Integer maxRefundAmount = stageOrder.getOrderAmount() - stageOrder.getPrincipal();
        if (refundBill.getRefundAmount() > maxRefundAmount) {
            log.info(HANDLER_BIZ_PRE + "退款额度有错,不能超过息费和, refundAmount：" + refundBill.getRefundAmount() + ", maxRefundAmount：" + maxRefundAmount);
            return false;
        }

        // 分批退款:10:00-16:00 共退款N次，每次退应退款总金额的1/N， 大概的约束并不要求严格精确
        String[] refundTime = configs.getRefundTime().split(",");
        int startHour = Integer.parseInt(refundTime[0]);
        int endHour = Integer.parseInt(refundTime[1]);
        int curHour24 = LocalDateTime.now().getHour();

        // [startHour,endHour] 时间段之间限额度发出，endHour(最后一个小时)时间段内不限制额度
        if (curHour24 < startHour || curHour24 > endHour + 1) {
            return false;
        }
        if (curHour24 >= startHour && curHour24 < endHour) {
            // 原来通过SQL实时 sum 应退款总金额求平均值的方式存在慢查询的问题，此处修改为通过配置项控制
            Long avgRefundPerHour = configs.getEstimatedTotalRefundAmountCentPerHour();
            String curCachedHourRefundAmount = redisClient.get(getRefundAmountRedisKey());
            Integer curHourRefundAmount = Integer.valueOf(ObjectUtils.defaultIfNull(curCachedHourRefundAmount, "0"));
            if (IntegerUtil.add(curHourRefundAmount, refundBill.getRefundAmount()) > avgRefundPerHour) {
                log.info(HANDLER_BIZ_PRE + "本时段退款超额, refundAmount：" + refundBill.getRefundAmount() + ", maxRefundAmount：" + maxRefundAmount);
                return false;
            }
        }
        if (StringUtils.isBlank(refundBill.getCardNo())) {
            switch (refundBill.getPayType()) {
                case "DEBIT_CARD":
                    fetchRefundCardInfo(stageOrder, refundBill);
                    break;
                default:
                    fetchRefundOverAcctInfo(refundBill);
                    break;
            }
            if (StringUtils.isBlank(refundBill.getCardNo())) {
                updateRefundBillAbortedWithDesc(refundBill, "已记账,没有可用的退款账户,退款单自动废弃");
                return false;
            }
            refundBillService.updateCardNo(refundBill.getRefundBillNo(),refundBill.getCardNo());
        }
        return true;
    }

    private void updateRefundBillAbortedWithDesc(RefundBill refundBill, String desc) {
        refundBillService.updateStatusAndDesc(refundBill.getRefundBillNo(), RefundStatus.ABORTED, desc, CommonConst.REPAY_ENGINE);
    }

    private void fetchRefundCardInfo(StageOrderWrapper stageOrder, RefundBill refundBill) {
        //退款方向：暂时作为采用默认还款卡作为退款卡
        String defaultRefundCardNo = getDefaultRefundCard(stageOrder);
        refundBill.setCardNo(StringUtils.isEmpty(defaultRefundCardNo) ? "" : defaultRefundCardNo);
        if (StringUtils.isEmpty(refundBill.getCardNo())) {
            refundBill.setRefundDesc("没有可用的退款卡");
        }
    }

    private void fetchRefundOverAcctInfo(RefundBill refundBill) {
        List<AccountWrapper> accountWrapperList =
                accountClient.getAccount(refundBill.getUid(),
                        AccountTypeEnum.DEBIT, null);
        if (accountWrapperList == null || accountWrapperList.isEmpty()) {
            refundBill.setRefundDesc("没有可用的溢缴款账户");
            return;
        }
        AccountWrapper accountWrapper = accountWrapperList.stream()
                .filter(account -> BusinessTypeEnum.ENJOY_PAY.name().equals(account.getBusinessType()) || BusinessTypeEnum.FUN_PAY.name().equals(account.getBusinessType()))
                .collect(Collectors.toList()).get(0);

        if (!ObjectUtils.allNotNull(accountWrapper)) {
            refundBill.setRefundDesc("没有可用的溢缴款账户");
            return;
        }
        //退款方向：溢缴款账户作为退款账户
        refundBill.setCardNo(StringUtils.isEmpty(accountWrapper.getAccountNo()) ? "" : accountWrapper.getAccountNo());
        if (StringUtils.isEmpty(refundBill.getCardNo())) {
            refundBill.setRefundDesc("没有可用的溢缴款账户");
        }

    }

    private String getDefaultRefundCard(StageOrderWrapper stageOrder) {
        if (BusinessTypeEnum.API_ASSET.name().equals(stageOrder.getBusinessType().name())) {
            return getRefundCardNo4APIChannel(stageOrder.getUid(),stageOrder.getChannel());
        }
        DefaultDebitCardResp defaultDebitCardResp = getDefaultCardFromCardEngine(stageOrder.getUid(), stageOrder.getBusinessType().name(), stageOrder.getBank());
        return (null == defaultDebitCardResp ? null : defaultDebitCardResp.getCardNo());

    }

    private String getRefundCardNo4APIChannel(String uid,String channel) {
        List<CardVo> cardVoList = cardClient.getCardListByUid(uid, channel);
        if(org.apache.commons.collections.CollectionUtils.isNotEmpty(cardVoList)){
            return cardVoList.get(0).getCardNo();
        }
        return null;
    }

    private DefaultDebitCardResp getDefaultCardFromCardEngine(String uid, String accountType, BankEnum bankEnum) {
        DefaultDebitCardQueryReq req = new DefaultDebitCardQueryReq();
        if (BizTypeCode.isJxd(accountType)) {
            req.setSystemNo(SystemNoCode.LANSHAN);
        } else {
            req.setSystemNo(SystemNoCode.HB);
        }
        req.setBizType(cn.caijiajia.cardengine.common.constant.BizTypeCode.valueOf(accountType));
        req.setRequestSource(CommonConst.REPAY_ENGINE);
        req.setUid(uid);
        req.setAssetBank(bankEnum);
        return signDebitCardFeignClient.fetchDefaultDebitCard(TradeUtils.toMap(JSON.toJSONString(req)));
    }

    private void refundService(RefundBill refundBill) {
        // 判断是否满足退款条件
        if (checkCondition(refundBill)) {
            // 真正退款
            RefundInvokerResponse refundInvokerResponse = null;
            try {
                // 加锁
                if (lockRefundBill(refundBill)) {
                    //添加还款视图埋点
                    repayFlowTraceProxy.refundEvent(FlowTraceBo.builder().uid(refundBill.getUid()).repayLifeToken(refundBill.getRepayApplyNo()).build());

                    refundInvokerResponse = refundService.repayRefund(refundBill);

                    // 更新为退款中
                    updateRefundBillStatus(refundBill, RefundStatus.REFUNDING);

                    // 当前时间段放款累加
                    redisIncrement(refundBill.getRefundAmount());
                }
            } catch (Exception e) {
                log.warn(HANDLER_BIZ_PRE + "[refundService]调用paymentCoreClient.userPay异常, req:" + JSON.toJSONString(refundBill), e);
                // 退款异常，暂时认为处理中，后续查询；
                // 查询不到退款结果（为null）就是没有调到userPay， 此时重置为INIT状态。
            }
            // 终态，更新refundBill
            if (refundInvokerResponse != null && refundInvokerResponse.getRefundStatus().isFinishedStatus()) {
                refundBill.setRefundResultDatetime(refundInvokerResponse.getRefundTime());
                updateRefundBillStatusWithDesc(refundBill, refundInvokerResponse.getRefundStatus(), refundInvokerResponse.getRefundDesc());
            }
        }
    }

    private void redisIncrement(Integer refundAmount) {
        String hourKey = null;
        try {
            hourKey = getRefundAmountRedisKey();
            redisClient.increment(hourKey, refundAmount);
            long seconds = DateUtil.getLeftTimeofDay(ChronoUnit.SECONDS);
            redisClient.getRedisOps().expire(hourKey, seconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn(HANDLER_BIZ_PRE + "时段：" + hourKey + ", 添加退款额度缓存失败，refundAmount：" + refundAmount, e);
        }
    }

    private String getRefundAmountRedisKey() {
        return "repayengine:refund:" + LocalDateTime.now().getHour();
    }

    /**
     * 更新退款表状态
     *
     * @param refundBill 返现单
     * @param respStatus 返现状态
     */
    private void updateRefundBillStatus(RefundBill refundBill, RefundStatus respStatus) {
        refundBill.setRefundStatus(respStatus);
        refundBillService.updateStatusAndExtInfo(refundBill.getRefundBillNo(), refundBill.getIncomeSerialNo(),
                respStatus, refundBill.getRefundResultDatetime(), refundBill.getExtInfo(), CommonConst.REPAY_ENGINE);
    }

    private boolean checkBlackOrWhiteNameList(RefundBill refundBill, String blackOrWhiteKey) {
        Map<String, List<String>> whiteMap = configs.getBlackAndWhiteRoster().get(blackOrWhiteKey);
        if (whiteMap == null) {
            return false;
        }

        for (String strategy : STRATEGY_ITEMS) {
            switch (strategy) {
                case "uid":
                    if (whiteMap.get(strategy) != null && whiteMap.get(strategy).contains(refundBill.getUid())) {
                        return true;
                    }
                    break;
                case "cardNo":
                    if (whiteMap.get(strategy) != null && whiteMap.get(strategy).contains(refundBill.getCardNo())) {
                        return true;
                    }
                    break;
                case "repayApplyNo":
                    if (whiteMap.get(strategy) != null && whiteMap.get(strategy).contains(refundBill.getRepayApplyNo())) {
                        return true;
                    }
                    break;
                case "refundBillNo":
                    if (whiteMap.get(strategy) != null && whiteMap.get(strategy).contains(refundBill.getRefundBillNo())) {
                        return true;
                    }
                    break;
                default:
                    log.info("未知策略：" + strategy);
            }
        }
        return false;
    }

    /**
     * 返现单锁定，放置重复返现
     *
     * @param refundBill 返现单
     * @return boolean
     */
    private boolean lockRefundBill(RefundBill refundBill) {
        try {
            refundBillService.lockRefund(refundBill.getRefundBillNo(),
                    RefundStatus.PRE_REFUND, CommonConst.REPAY_ENGINE);
            refundBill.setRefundStatus(RefundStatus.PRE_REFUND);
        } catch (Exception e) {
            log.info(HANDLER_BIZ_PRE + "锁退款单失败, refundBillNo:" + refundBill.getRefundBillNo(), e);
            return false;
        }
        return true;
    }

    private void queryResultService(RefundBill refundBill) {

        RefundInvokerResponse refundInvokerResponse = refundService.queryRefundStatus(refundBill);

        if (refundInvokerResponse != null) {
            //if (respStatus.isFinishedStatus()) {
            // 查询时，及时更新最新状态
            refundBill.setRefundResultDatetime(refundInvokerResponse.getRefundTime());
            updateRefundBillStatusWithDesc(refundBill, refundInvokerResponse.getRefundStatus(), refundInvokerResponse.getRefundDesc());
            //}
        } else {
            // 如果userPay没有调用到，则查询结果payTradeResp == null 置为RETRY，
            // 第一期不考虑这种情况，认为失败。极端情况网络故障会导致积压
            // updateRefund(refundBill, RefundStatus.RETRY);
            updateRefundBillStatusWithDesc(refundBill, RefundStatus.REFUND_FAILED, "查询返回为空，手动置为失败");
        }
    }

    private void updateRefundBillStatusWithDesc(RefundBill refundBill, RefundStatus refundStatus, String desc) {
        JSONObject jsonObject = getExtInfoJsonObj(refundBill);
        jsonObject.put(DESC_KEY, desc);
        refundBill.setExtInfo(JSON.toJSONString(jsonObject));
        updateRefundBillStatus(refundBill, refundStatus);
    }

    /**
     * 转extInfo为Json对象
     *
     * @param refundBill 返现单
     * @return JSONObject
     */
    private JSONObject getExtInfoJsonObj(RefundBill refundBill) {
        String oldExtInfo = refundBill == null ? null : refundBill.getExtInfo();
        JSONObject result;
        try {
            result = ObjectUtils.defaultIfNull(JSONObject.parseObject(oldExtInfo), new JSONObject());
        } catch (Exception e) {
            log.info(HANDLER_BIZ_PRE + "Json转换异常：", e);
            result = new JSONObject();
            result.put("exceptionOldJson", oldExtInfo);
        }
        return result;
    }

    private String buildRepayRefundDesc(int count, int initCount, int processingCount, int finishCount) {
        return "总计「" + count + "」" +
                "初始「" + initCount + "」" +
                "处理「" + processingCount + "」" +
                "结束「" + finishCount + "」";
    }
}
