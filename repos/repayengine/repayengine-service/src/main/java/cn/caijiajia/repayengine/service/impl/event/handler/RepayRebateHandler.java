package cn.caijiajia.repayengine.service.impl.event.handler;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.loan.common.req.RefundIncomeReq;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.rebatebill.RebateStatus;
import cn.caijiajia.repayengine.domain.bill.rebate.RebateBill;
import cn.caijiajia.repayengine.domain.bo.rebate.req.MergeRebateBillReq;
import cn.caijiajia.repayengine.domain.bo.rebate.req.QueryRebateBillResultReq;
import cn.caijiajia.repayengine.domain.bo.rebate.resp.RebateInvokerResponse;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.bill.IRebateBillService;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.caijiajia.repayengine.service.constants.rebatebill.RebateBillStepEnum;
import cn.caijiajia.repayengine.service.event.Event;
import cn.caijiajia.repayengine.service.event.EventType;
import cn.caijiajia.repayengine.service.event.handler.HandleResult;
import cn.caijiajia.repayengine.service.event.handler.IEventHandler;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.rebate.IRebateService;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 用于退款流程处理
 */
@Slf4j
@Service
public class RepayRebateHandler implements IEventHandler {

    @Autowired
    private Configs configs;
    @Autowired
    private IRebateService rebateService;
    @Autowired
    private IRebateBillService rebateBillService;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;


    private static final String RETRY_MSG = "处理中";
    private static final String NO_INIT_REBATE_BILL = "无init状态的rebateBill";
    private static final String NO_NEED_REBATE_BILL = "返现规则筛选后，无可出款的rebateBill";
    /**
     * 日志前缀，方便查找日志
     */
    private static final String REBATE_EVENT_HANDLER_BIZ_PRE = "[RepayRebateHandler_V1.1.0]";

    public static final String REBATE_EVENT_DATA_KEY_UID = "uid";

    public static final String REBATE_EVENT_DATA_KEY_PAY_NO = "payNo";

    public static final String REBATE_EVENT_DATA_KEY_PAY_TYPE = "payType";

    public static final String REBATE_EVENT_DATA_KEY_REBATE_BILL_NO = "rebateBillNo";

    /**
     * 触发返现的最早时间 yyyy-MM-dd HH:mm:ss
     */
    public static final String REBATE_EVENT_DATA_KEY_MIN_TRIGGER_TIME = "minTriggerTime";

    /**
     * 触发返现的最晚时间 yyyy-MM-dd HH:mm:ss
     */
    public static final String REBATE_EVENT_DATA_KEY_MAX_TRIGGER_TIME = "maxTriggerTime";

    public static final String REBATE_EVENT_DATA_KEY_REBATE_STATUS = "eventRebateStatus";


    public static Map<String, String> buildInitEventData(String uid, String payNo, String payType, LocalDateTime minTriggerTime, LocalDateTime maxTriggerTime) {
        Map<String, String> eventData = Maps.newHashMap();
        eventData.put(REBATE_EVENT_DATA_KEY_UID, uid);
        eventData.put(REBATE_EVENT_DATA_KEY_PAY_NO, payNo);
        eventData.put(REBATE_EVENT_DATA_KEY_PAY_TYPE, payType);
        eventData.put(REBATE_EVENT_DATA_KEY_MIN_TRIGGER_TIME, DateUtil.toLongDateString(DateUtil.toDate(minTriggerTime)));
        eventData.put(REBATE_EVENT_DATA_KEY_MAX_TRIGGER_TIME, DateUtil.toLongDateString(DateUtil.toDate(maxTriggerTime)));
        eventData.put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, RebateStatus.INIT.name());
        return eventData;
    }

    public static Map<String, String> buildInitEventData(String uid, String rebateBillNo, String payType) {
        Map<String, String> eventData = Maps.newHashMap();
        eventData.put(REBATE_EVENT_DATA_KEY_UID, uid);
        eventData.put(REBATE_EVENT_DATA_KEY_PAY_TYPE, payType);
        eventData.put(REBATE_EVENT_DATA_KEY_REBATE_BILL_NO, rebateBillNo);
        eventData.put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, RebateStatus.INIT.name());
        return eventData;
    }

    @Override
    public HandleResult handle(Event event) throws CjjServerException {
        Args.notNull(event, "event");

        if (!EventType.EVENTTYPE_REPAY_REBATE.equals(event.getEventType())) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.COMMON_SERVER_ERROR, "当前handler无法处理此类型的事件：" + event.getEventType());
        }
        if (event.getEventData() == null) {
            log.info(EventType.EVENTTYPE_REPAY_REBATE + "eventDate为空，EventNo:" + event.getEventNo());
            return HandleResult.success();
        }
        String eventRebateStatus = event.getEventData().get(REBATE_EVENT_DATA_KEY_REBATE_STATUS);
        switch (RebateStatus.valueOf(eventRebateStatus)) {
            case INIT:
                // 优惠券返现逻辑
                // 1.获取需要处理的还款单
                List<RebateBill> rebateBillList = getRebateBillListByStatus4Event(event, RebateStatus.INIT);
                if (CollectionUtils.isEmpty(rebateBillList)) {
                    // 无需要返现，并更新event中返现状态未废弃
                    updateEventDataStatusAborted(event);
                    return HandleResult.retry(NO_INIT_REBATE_BILL);
                }

                // 2.检查 rebate_bill 出款规则
                checkRebateEventRule(rebateBillList);

                // 3.过滤出需要打款的 rebate_bill
                List<RebateBill> initRebateBillList = filterInitRebateBill(rebateBillList);
                if (CollectionUtils.isEmpty(initRebateBillList)) {
                    // 更新event中返现状态为废弃
                    updateEventDataStatusAborted(event);
                    return HandleResult.fail(NO_NEED_REBATE_BILL);
                }

                // 4.执行优惠券返现
                execRebateService(initRebateBillList, event);

                if (RebateStatus.REBATE_SUCCESS.name().equals(event.getEventData().get(REBATE_EVENT_DATA_KEY_REBATE_STATUS))) {
                    // 5.返现成功，通知loan入账
                    rebateService.notifyRebateInfo2Loan(initRebateBillList, RefundIncomeReq.RequestEnum.REFUNDED_REBATE);
                }
                break;

            case PRE_REBATE:
                // 更新为退款中 -- 这是中间状态，正常情况不会走这个分支
                List<RebateBill> preRebateBillList = getRebateBillListByStatus4Event(event, RebateStatus.PRE_REBATE);
                List<String> preRebateStagePlanNoList = preRebateBillList.stream()
                        .map(RebateBill::getStagePlanNo)
                        .collect(Collectors.toList());
                rebateService.updateRebateBillStatusWithDesc(preRebateStagePlanNoList, event, RebateStatus.REBATING, "恢复正常状态，REBATING");
                break;

            case REBATING:
                // 查询逻辑
                List<RebateBill> rebatingRebateBillList = getRebateBillListByStatus4Event(event, RebateStatus.REBATING);
                List<String> rebatingStagePlanNoList = rebatingRebateBillList.stream()
                        .map(RebateBill::getStagePlanNo)
                        .collect(Collectors.toList());
                syncTransResultService(rebatingStagePlanNoList, rebatingRebateBillList, event);
                break;

            case REBATE_SUCCESS:
            case REBATE_FAILED:
            case ABORTED:
                // 终态
                break;

            default:
                log.warn(REBATE_EVENT_HANDLER_BIZ_PRE + "未知状态：" + eventRebateStatus);
        }

        // 6.处理event状态
        String execRebateEventStatus = event.getEventData().get(REBATE_EVENT_DATA_KEY_REBATE_STATUS);
        if (RebateStatus.valueOf(execRebateEventStatus).isFinishedStatus()) {
            // 终态结束
            return HandleResult.success();
        }

        // 重试
        return HandleResult.retry(RETRY_MSG);
    }

    /**
     * 过滤出需要打款的 rebate_bill 并 更新废弃的rebate_bill
     *
     * @param rebateBillList
     * @return
     */
    private List<RebateBill> filterInitRebateBill(List<RebateBill> rebateBillList) {
        // 废弃状态 rebate_bill, Map<rebateDesc, List<RebateBill>>
        Map<String, List<RebateBill>> descAbortedRebateBillMap = rebateBillList.stream()
                .filter(rebateBill -> RebateStatus.ABORTED.name().equals(rebateBill.getRebateStatus()))
                .collect(Collectors.groupingBy(RebateBill::getRebateDesc));
        if (!MapUtils.isEmpty(descAbortedRebateBillMap)) {
            // 更新 rebate_bill 状态为废弃
            descAbortedRebateBillMap.entrySet()
                    .forEach(entry -> {
                        List<String> abortedStagePlanNo = entry.getValue().stream().map(RebateBill::getStagePlanNo).collect(Collectors.toList());
                        RebateBill rebateBill = RebateBill.builder()
                                .rebateDesc(entry.getKey())
                                .build();
                        rebateBillService.updateStatusBizInfoByStagePlanNo(abortedStagePlanNo, RebateStatus.ABORTED, rebateBill);
                    });
        }

        return rebateBillList.stream()
                .filter(rebateBill -> RebateStatus.INIT.name().equals(rebateBill.getRebateStatus()))
                .collect(Collectors.toList());
    }

    /**
     * 将event data 中status更新为废弃状态
     */
    private void updateEventDataStatusAborted(Event event) {
        event.getEventData().put(REBATE_EVENT_DATA_KEY_REBATE_STATUS, RebateStatus.ABORTED.name());
        rebateBillService.updateRebateEventDataByEventNoType(event.getEventNo(), event.getEventType(), event.getEventData());
    }

    /**
     * 检查 rebate_bill 出款规则
     *
     * @param rebateBillList 优惠返现单
     */
    private void checkRebateEventRule(List<RebateBill> rebateBillList) {

        List<String> stageOrderNoList = rebateBillList.stream().map(RebateBill::getStageOrderNo).distinct()
                .collect(Collectors.toList());

        List<String> stagePlanNoList = rebateBillList.stream().map(RebateBill::getStagePlanNo).distinct()
                .collect(Collectors.toList());

        // loan中订单及分期信息
        List<StageOrderWrapper> stageOrderWrapperList = rebateService.refreshStageOrderWrapperIfPayOff(rebateBillList.get(0).getUid(), stageOrderNoList, stagePlanNoList);

        List<String> payOffStagePlanNoList = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getStagePlanNo)
                .distinct()
                .collect(Collectors.toList());

        // 从 init rebate_bill 中 过滤出loan未结清分期 并 标记状态未 废弃
        rebateBillList.stream()
                .forEach(rebateBillItem -> {
                    if (!payOffStagePlanNoList.contains(rebateBillItem.getStagePlanNo())) {
                        // init rebate_bill 中 loan未结清分期, 标记状态未 废弃
                        rebateBillItem.setRebateStatus(RebateStatus.ABORTED.name());
                        rebateBillItem.setRebateDesc("分期状态非pay_off");
                    } else {
                        // loan中已经结清分期，检查出款规则
                        Optional<StageOrderWrapper> orderWrapperOptional = stageOrderWrapperList.stream()
                                .filter(stageOrderItem -> stageOrderItem.getStageOrderNo().equals(rebateBillItem.getStageOrderNo()))
                                .findFirst();
                        Optional<StageOrderWrapper.StagePlan> stagePlanOptional = orderWrapperOptional.get().getStagePlanList().stream()
                                .filter(stagePlan -> stagePlan.getStagePlanNo().equals(rebateBillItem.getStagePlanNo()))
                                .findFirst();
                        rebateService.checkRebateBillRules(rebateBillItem, orderWrapperOptional.get(), stagePlanOptional.get(), RebateBillStepEnum.PAY);
                    }
                });
        checkRebateBillAmt(rebateBillList, stageOrderNoList);
    }


    private void checkRebateBillAmt(List<RebateBill> rebateBillList, List<String> stageOrderNoList) {
        List<StageOrderWrapper> refundStageOrderWrapperList = loanCoreQueryService.listStagePlanInfo(rebateBillList.get(0).getUid(), stageOrderNoList);
        List<StageOrderWrapper.StagePlan> stagePlanWrapperList = refundStageOrderWrapperList.stream()
                .map(stageOrderWrapperItem -> stageOrderWrapperItem.getStagePlanList())
                .flatMap(Collection::stream).collect(Collectors.toList());
        Map<String, List<StageOrderWrapper.StagePlan>> stagePlanMap = stagePlanWrapperList.stream().collect(Collectors.groupingBy(StageOrderWrapper.StagePlan::getStagePlanNo));
        rebateBillList.forEach(rebateBillItem -> {
            Integer leftRebateAmt = CollectionUtils.isEmpty(stagePlanMap.get(rebateBillItem.getStagePlanNo())) ? 0 : stagePlanMap.get(rebateBillItem.getStagePlanNo()).get(0).getSchdLeftRebateAmt();
            if (IntegerUtil.subtract(leftRebateAmt, rebateBillItem.getRebateAmount()) != 0) {
                rebateBillItem.setRebateStatus(RebateStatus.ABORTED.name());
                rebateBillItem.setRebateDesc("应返现金额与分期优惠返现可返现金额不符，分期当前可返现" + leftRebateAmt);
            }
        });
    }

    /**
     * 获取loan中 rebateBillList 对应的订单及分期信息
     *
     * @param rebateBillList
     * @return
     */
    private List<StageOrderWrapper> getLoanStageOrderInfoByRebateBill(List<RebateBill> rebateBillList) {
        // 分期号
        List<String> stagePlanNoList = rebateBillList.stream()
                .map(RebateBill::getStagePlanNo)
                .collect(Collectors.toList());
        // 订单号
        List<String> stageOrderNoList = rebateBillList.stream()
                .map(RebateBill::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());

        // loan中订单及分期信息
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(rebateBillList.get(0).getUid(), stageOrderNoList, null,
                ContractQueryRangeEnum.BNP.getRange(), null, null, null);

        // loan中本次还款订单及结清分期信息
        List<StageOrderWrapper> stageOrderWrapper4PayOffStagePlanList = stageOrderWrapperList.stream()
                .map(stageOrderWrapperItem -> {
                    List<StageOrderWrapper.StagePlan> payOffStagePlanList = stageOrderWrapperItem.getStagePlanList()
                            .stream()
                            .filter(stagePlanItem -> cn.caijiajia.loan.common.constants.StagePlanStatus.PAY_OFF.name().equals(stagePlanItem.getLendStatus()))
                            .filter(stagePlanItem -> stagePlanNoList.contains(stagePlanItem.getStagePlanNo()))
                            .collect(Collectors.toList());
                    stageOrderWrapperItem.setStagePlanList(payOffStagePlanList);
                    return stageOrderWrapperItem;
                })
                .filter(stageOrderWrapperItem -> !CollectionUtils.isEmpty(stageOrderWrapperItem.getStagePlanList()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(stageOrderWrapper4PayOffStagePlanList)) {
            return Lists.newArrayList();
        }
        return stageOrderWrapper4PayOffStagePlanList;
    }

    /**
     * 根据event获取需要处理的还款单
     *
     * @param event
     * @return
     */
    private List<RebateBill> getRebateBillListByStatus4Event(Event event, RebateStatus rebateStatus) {
        String payNo = event.getEventData().get(REBATE_EVENT_DATA_KEY_PAY_NO);
        String rebateBillNo = event.getEventData().get(REBATE_EVENT_DATA_KEY_REBATE_BILL_NO);
        String minTriggerTime = event.getEventData().get(REBATE_EVENT_DATA_KEY_MIN_TRIGGER_TIME);
        String maxTriggerTime = event.getEventData().get(REBATE_EVENT_DATA_KEY_MAX_TRIGGER_TIME);
        if(StringUtils.isNotBlank(rebateBillNo)){
            RebateBill rebateBill = rebateBillService.getByRebateBillNoAndStatus(rebateBillNo,rebateStatus);
            if(rebateBill == null){
                log.warn(REBATE_EVENT_HANDLER_BIZ_PRE + ":未获得到优惠返现单");
                return Lists.newArrayList();
            }
            return Lists.newArrayList(rebateBill);
        }
        // 当前event待出款分期
        List<RebateBill> rebateBillList = rebateBillService.listRebateBill(payNo, rebateStatus, DateUtil.parseDateString(minTriggerTime), DateUtil.parseDateString(maxTriggerTime));
        if (CollectionUtils.isEmpty(rebateBillList) || rebateBillList.size() > configs.getMaxEventHandleCounterPerExecute()) {
            // TODO-lujie 风险：一次处理的 init状态rebate_bill 数量超过限制
            log.warn(REBATE_EVENT_HANDLER_BIZ_PRE + "一次处理的 init rebate_bill 超过限制 currentNum={}", rebateBillList.size());
            return Lists.newArrayList();
        }
        return rebateBillList;
    }

    /**
     * 执行退款
     *
     * @param rebateBillList
     * @param event
     */
    private void execRebateService(List<RebateBill> rebateBillList, Event event) {

        RebateInvokerResponse rebateInvokerResponse = null;
        // 待返现分期
        List<String> initStagePlanNoList = rebateBillList.stream()
                .map(RebateBill::getStagePlanNo)
                .collect(Collectors.toList());
        try {
            // 将rebate_bill 及 event状态由 RebateStatus.INIT 更新为 RebateStatus.PRE_REBATE
            if (rebateService.updateRebateInit2PreRebateByStagePlanNo(initStagePlanNoList, event)) {
                RebateBill rebateBill = rebateBillList.get(0);
                // 返现
                MergeRebateBillReq mergeRebateBillReq = MergeRebateBillReq.builder()
                        .bizSerial(event.getEventNo())
                        .uid(rebateBill.getUid())
                        .payNo(rebateBill.getPayNo())
                        .payType(rebateBill.getPayType())
                        .loanSubject(getLoanSubject(rebateBill.getExtInfo(),rebateBill.getRebateBillNo()))
                        .build();
                Optional<Integer> mergeRebateAmount = rebateBillList.stream()
                        .map(RebateBill::getRebateAmount)
                        .reduce(Integer::sum);
                mergeRebateBillReq.setRebateMergeAmount(mergeRebateAmount.get());

                repayFlowTraceProxy.rebateEvent(FlowTraceBo.builder().uid(rebateBill.getUid()).repayLifeToken(rebateBill.getRepayApplyNo()).build());

                rebateInvokerResponse = rebateService.repayRebate(mergeRebateBillReq);

                // 更新为退款中
                rebateService.updateStatus2Rebating(initStagePlanNoList, RebateStatus.REBATING, event);

            }
        } catch (Exception e) {
            // 退款异常，暂时认为处理中，后续查询
            log.warn(REBATE_EVENT_HANDLER_BIZ_PRE + "[execRebateService]调用paymentCoreClient.userPay异常, event:" + JSON.toJSONString(event), e);
        }

        // 终态，更新refundBill
        if (rebateInvokerResponse != null && rebateInvokerResponse.getRebateStatus().isFinishedStatus()) {
            rebateService.updateRebateBillByInvokerResponse(initStagePlanNoList, rebateInvokerResponse, event);
        }
    }

    /**
     * 获取助贷主体
     * @param extInfo 扩展信息
     * @param rebateBillNo 返现单流水号
     * @return 助贷主体
     */
    private String getLoanSubject(String extInfo,String rebateBillNo) {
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
            log.warn("优惠返现单解析失败,返现单编号:" + rebateBillNo);
            return null;
        }
    }


    private void syncTransResultService(List<String> stagePlanList, List<RebateBill> rebateBillList, Event event) {

        QueryRebateBillResultReq queryRebateBillResultReq = QueryRebateBillResultReq.builder()
                .incomeSerialNo(event.getEventNo())
                .payNo(event.getEventData().get(REBATE_EVENT_DATA_KEY_PAY_NO))
                .payType(event.getEventData().get(REBATE_EVENT_DATA_KEY_PAY_TYPE))
                .uid(event.getEventData().get(REBATE_EVENT_DATA_KEY_UID))
                .build();
        RebateInvokerResponse rebateInvokerResponse = rebateService.queryRebateStatus(queryRebateBillResultReq);

        if (rebateInvokerResponse != null) {
            if (rebateInvokerResponse.getRebateStatus().isFinishedStatus()) {
                // 终态
                // 如果返现成功，先通知loan入账（通知loan有幂等操作）
                if (RebateStatus.REBATE_SUCCESS.equals(rebateInvokerResponse.getRebateStatus())) {
                    try {
                        rebateService.notifyRebateInfo2Loan(rebateBillList, RefundIncomeReq.RequestEnum.REFUNDED_REBATE);
                    } catch (Exception e) {
                        log.error(REBATE_EVENT_HANDLER_BIZ_PRE + "[syncTransResultService]通知loan入账失败, event:" + JSON.toJSONString(event), e);
                        // 通知失败，不更新状态为终态，保持REBATING状态，等待下次重试
                        // 注意：不抛异常，因为FAILED状态不会被重新处理，只有RETRY状态会被重新处理
                        return;
                    }
                }
                // 通知成功后再更新状态为终态
                rebateService.updateRebateBillByInvokerResponse(stagePlanList, rebateInvokerResponse, event);
            }
        } else {
            rebateService.updateRebateBillStatusWithDesc(stagePlanList, event, RebateStatus.REBATE_FAILED, "查询返回为空，手动置为失败");
        }
    }

}
