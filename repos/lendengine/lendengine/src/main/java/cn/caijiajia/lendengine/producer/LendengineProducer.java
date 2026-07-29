package cn.caijiajia.lendengine.producer;

import cn.caijiajia.bankgateway.common.constant.boc.StageOrderFailType;
import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.LESetOrderFailReq;
import cn.caijiajia.lendengine.common.bo.LendAuditMsg;
import cn.caijiajia.lendengine.common.bo.LendFailMsg;
import cn.caijiajia.lendengine.common.bo.LendSuccessMsg;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.mq.*;
import cn.caijiajia.lendengine.common.preloan.LendExceptionMsg;
import cn.caijiajia.lendengine.common.preloan.LendOperationRecordBo;
import cn.caijiajia.lendengine.common.preloan.PreLoanMsgTypeEnum;
import cn.caijiajia.lendengine.common.preloan.PreLoanStatus;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.constant.*;
import cn.caijiajia.lendengine.consumer.BizFlowPullMsg;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.flowlog.LendFlowLogService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loan.common.msg.dataanalysis.LoanSuccessMsg;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/5/20 23:56
 * @Description:
 */
@Component
@Slf4j
public class LendengineProducer {

    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate splitClusterRabbitTemplate;

    @Resource(name = "lendEngineRabbitTemplate")
    private LendEngineRabbitTemplate lendEngineRabbitTemplate;

    @Autowired
    private Configs configs;

    @Autowired
    private LESwitchConfig leSwitchConfig;
    @Autowired
    private EventProducer eventProducer;

    @Resource
    private LendFlowLogService lendFlowLogService;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;


    private void sendLoanAuditRejectMsg(LendAuditMsg lendAuditMsg) {
        if (BizTypeCode.BALANCE_TRANSFER.toString().equals(lendAuditMsg.getBusinessType())) {
            lendAuditMsg.setTrigger(MessageTrigger.BT_LOAN_FAILED);
        } else {
            lendAuditMsg.setTrigger(MessageTrigger.FAILED_TRIGGER.get(lendAuditMsg.getBusinessType()));
        }
        // todo 中信消金特殊设置
        if (LendSourceService.isSomApi(lendAuditMsg.getLendSource(), LendSourceCode.API_ZHONGXIN.name())) {
            lendAuditMsg.setTrigger(null);
        }
        //轻资产新模板
        if (isUseLightNewTriggerByAssetType(lendAuditMsg.getUid(), lendAuditMsg.getAssetType())) {
            lendAuditMsg.setTrigger(null);
        }

        lendAuditMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_LOAN_FAILED, null, lendAuditMsg);

    }

    public void sendTransLogMsg(String transLogMsg) {
        LendengineCommonUtils.addToJson(transLogMsg, "msgSender", "lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_LENDENGINE_SAVE_TRANS_LOG_MSG, null, transLogMsg);

    }

    public void sendLendStepMonitorMsg(MonitorStepEnum step, String monitorMsg) {
        try {
            String topic = null;
            switch (step) {
                case LEND_SCHEME:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_LENDSCHEMA;
                    break;
                case LEND_CONFIRM:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_LENDCONFIRM;
                    break;
                case CREATE_ORDER:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_CREATEORDER;
                    break;
                case LOAN_AUDIT:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_LOANAUDIT;
                    break;
                case AUDIT_RESULT:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_AUDITRESULT;
                    break;
                case NOTIFY_LEND:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_NOTIFYLEND;
                    break;
                case SYNC_STATUS:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_SYNCSTATUS;
                    break;
                case ORDER_RESULT:
                    topic = LendengineMsgTopic.EXCHANGE_MONITOR_ORDERRESULT;
                    break;
                default:
                    topic = null;
            }
            if (StringUtils.isNotEmpty(topic) && StringUtils.isNotEmpty(monitorMsg)) {
                String msg = LendengineCommonUtils.addToJson(monitorMsg, "requestId",
                        ParameterThreadLocal.getRequestId());
                JSONObject json = JSON.parseObject(msg);
                String assetBank = json.getString("assetBank");
                String bank = json.getString("bank");
                if (assetBank == null) {
                    assetBank = bank;
                    msg = LendengineCommonUtils.addToJson(monitorMsg, "assetBank", bank);
                }
                Boolean isLightAsset = LendUtils.isLightAsset(assetBank, configs);
                msg = LendengineCommonUtils.addToJson(msg, "isLightAsset", isLightAsset);
                sendMsg(topic, null, msg);
                //借款流程节点入表
                if (configs.getFlowLogSwitch() == 1) {
                    lendFlowLogService.insertLendFlowLog(step.toString(), json);
                }
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("发送放款流程监控消息异常", monitorMsg));
        }
    }

    public void sendRouteResultMsg(DecisionRouteReq decisionRouteReq, DecisionRouteResp decisionRouteResp, String uid) {
        Map<String, String> params = new HashMap<>();
        params.put("id", IDUtils.genId());
        params.put("uid", uid);
        params.put("routeKey", decisionRouteReq.getRouteKey());
        params.put("routeResult", decisionRouteResp.getRouteResult());
        params.put("time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        sendSplitClusterMsg(LendengineMsgTopic.EXCHANGE_MONITOR_ROUTERESULT, null, params);

    }

    public void sendLoanAuditingMsg(LendAuditMsg lendAuditMsg) {
        lendAuditMsg.setTrigger(MessageTrigger.AUDITING_TRIGGER.get(lendAuditMsg.getBusinessType()));
        lendAuditMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_LOAN_AUDITING, null, lendAuditMsg);
    }

    private void sendDlLendSuccessMsg(LendSuccessMsg lendSuccessMsg) {
        lendSuccessMsg.setTrigger(MessageTrigger.ONE_KEY_DL_LEND_SUCCESS);
        lendSuccessMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_ONE_KEY_DL_LEND, null, lendSuccessMsg);
    }

    public void sendLendSuccessInfo(LendSuccessMsg lendSuccessMsg) {
        if (!LendSourceService.isSomApi(lendSuccessMsg.getLendSource(), LendSourceCode.API_ZHONGXIN.name())) {
            lendSuccessMsg.setTrigger(getSuccessTrigger(lendSuccessMsg.getBank(), lendSuccessMsg.getBizType(),
                    lendSuccessMsg.getCreditCardTailNumber()));
        }
        // 轻资产新模板
        if (isUseLightNewTriggerByAssetType(lendSuccessMsg.getUid(), lendSuccessMsg.getAssetType())) {
            lendSuccessMsg.setTrigger(null);
        }
        lendSuccessMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_LOAN_USER_LEND_SUCCESS, null, lendSuccessMsg);
    }

    public void sendRebuildOrderContract(LendSuccessMsg lendSuccessMsg) {
        lendSuccessMsg.setTrigger(getSuccessTrigger(lendSuccessMsg.getBank(), lendSuccessMsg.getBizType(),
                lendSuccessMsg.getCreditCardTailNumber()));
        lendSuccessMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_REBUILD_ORDER_CONTRACT, null, lendSuccessMsg);
    }

    private void sendLendSuccessMessage(Object message) {
        sendMsg(LendengineMsgTopic.EXCHANGE_LOAN_LEND_SUCCESS, null, message);
    }

    private void sendLendSuccessMsg(LendSuccessMsg lendSuccessMsg) {
        // todo 中信消金特殊设置
        if (!LendSourceService.isSomApi(lendSuccessMsg.getLendSource(), LendSourceCode.API_ZHONGXIN.name())) {
            lendSuccessMsg.setTrigger(getSuccessTrigger(lendSuccessMsg.getBank(), lendSuccessMsg.getBizType(),
                    lendSuccessMsg.getCreditCardTailNumber()));
        }

        // 轻资产新模板
        if (isUseLightNewTriggerByAssetType(lendSuccessMsg.getUid(), lendSuccessMsg.getAssetType())) {
            lendSuccessMsg.setTrigger(null);
        }
        lendSuccessMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_LOANPRODUCT_LEND_SUCCESS_MSG, null, lendSuccessMsg);
    }

    private String getSuccessTrigger(String bank, String bizType, String creditCardTailNumber) {
        if (null != creditCardTailNumber && BizTypeCode.isBalanceTransfer(bizType)) {
            return LendUtils.isLightAsset(bank, configs) ? MessageTrigger.SEAMLESS_LOAN_SUCCESS_TRIGGER :
                    MessageTrigger.BT_LOAN_SUCCESS;
        }
        if (null != creditCardTailNumber
                || BizTypeCode.isFLASH_PAY(bizType)
                || BizTypeCode.isEcomPay(bizType)
                || BizTypeCode.isEnjoyPay(bizType)
                || BizTypeCode.isFLASH_PAY_EMPLOYEE(bizType)
                || BizTypeCode.isCreditTranaction(bizType)
                || BizTypeCode.isHBIMPREST(bizType)) {
            return MessageTrigger.SUCCESS_TRIGGER.get(bizType);
        }
        return null;
    }

    private void sendDlLendFailMsg(LendFailMsg lendFailMsg) {
        lendFailMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_ONE_KEY_DL_LEND, null, lendFailMsg);
    }

    private void sendLoanFailMsg(LendFailMsg lendFailMsg) {
        String weixinNo = configs.getWeixinNo();
        lendFailMsg.setWeixinNo(weixinNo);
        if (BizTypeCode.isBalanceTransfer(lendFailMsg.getBusinessType())) {
            String trigger;
            if (LendUtils.isLightAsset(lendFailMsg.getBank(), configs)) {
                if (StringUtils.equals(StageOrderFailType.LEND_TOO_MUCH.name(), lendFailMsg.getFailedReason())) {
                    trigger = MessageTrigger.BOC_LOAN_FAILED_BY_LIMIT;
                } else if (StageOrderFailType.BIND_DEBIT_FAILED.name().equals(lendFailMsg.getFailedReason())
                        || StageOrderFailType.BIND_CREDIT_FAILED.name().equals(lendFailMsg.getFailedReason())) {
                    trigger = MessageTrigger.BOC_LOAN_FAILED_BY_CARD;
                } else {
                    trigger = MessageTrigger.BT_LOAN_FAILED_BY_BANK;
                }
            } else {
                if (18 == lendFailMsg.getTotalStages() || 24 == lendFailMsg.getTotalStages()) {
                    trigger = MessageTrigger.LOAN_FAILED_BY_BANK_18_24_STAGE;
                } else {
                    trigger = MessageTrigger.BT_LOAN_FAILED_BY_BANK;
                }
            }
            lendFailMsg.setTrigger(trigger);
        } else if (BizTypeCode.isHBIMPREST(lendFailMsg.getBusinessType())) {
            lendFailMsg.setTrigger(MessageTrigger.HB_IMPREST_FAILED_BY_BANK);
        } else {
            lendFailMsg.setTrigger((18 == lendFailMsg.getTotalStages() || 24 == lendFailMsg.getTotalStages())
                    ? MessageTrigger.LOAN_FAILED_BY_BANK_18_24_STAGE :
                    MessageTrigger.FAILED_BY_BANK_TRIGGER.get(lendFailMsg.getBusinessType()));
        }
        // todo 中信消金特殊设置
        if (LendSourceService.isSomApi(lendFailMsg.getLendSource(), LendSourceCode.API_ZHONGXIN.name())) {
            lendFailMsg.setTrigger(null);
        }
        // 轻资产新模板
        if (isUseLightNewTriggerByAssetType(lendFailMsg.getUid(), lendFailMsg.getAssetType())) {
            lendFailMsg.setTrigger(null);
        }

        lendFailMsg.setMsgSender("lendengine");
        sendMsg(LendengineMsgTopic.EXCHANGE_LOAN_FAILED_BY_BANK, null, lendFailMsg);

    }

    public void sendMsg(String topic, String routingKey, Object msg) {
        try {
            lendEngineRabbitTemplate.sendMessage(topic, routingKey, msg, null);
        } catch (Exception e) {
            log.warn("Failed to send msg into queue: " + topic + ",msg:" + JSON.toJSONString(msg), e);
        }
    }

    /**
     * 发送延迟消息
     *
     * @param topic         topic或exchange
     * @param routingKey    routingKey
     * @param msg           消息
     * @param delay         延时时间
     */
    public void sendMessageWithoutLimiter(String topic, String routingKey, Object msg, long delay) {
        try {
            lendEngineRabbitTemplate.sendMessageWithoutLimiter(topic, routingKey, msg, delay);
        } catch (Exception e) {
            log.warn("Failed to send msg into queue: " + topic + ",msg:" + JSON.toJSONString(msg), e);
        }
    }

    private void sendSplitClusterMsg(String topic, String routingKey, Object msg) {
        try {
            splitClusterRabbitTemplate.convertAndSend(topic, routingKey, msg);
        } catch (Exception e) {
            log.warn("Failed to send msg into queue: " + topic + ",msg:" + JSON.toJSONString(msg), e);
        }
    }

    private String getTrigger(LendResultMsg lendResultMsg) {
        // 中信消金特殊发送
        if (LendSourceService.isSomApi(lendResultMsg.getLendSource(), LendSourceCode.API_ZHONGXIN.name())) {
            if (lendResultMsg.getLendStatus().isLent()) {
                return MessageTrigger.API_ZHONHXIN_LEND_SUCCESS;
            } else if (lendResultMsg.getLendStatus().isLendFailed()) {
                return MessageTrigger.API_ZHONHXIN_LEND_FAILED;
            } else if (lendResultMsg.getLendStatus().isRejected()) {
                return MessageTrigger.API_ZHONHXIN_LEND_REJECTED;
            }
        }
        //light assetId
        if (isUseLightNewTriggerByAssetType(lendResultMsg.getUid(), lendResultMsg.getAssetType())) {
            if (lendResultMsg.getLendStatus().isLent()) {
                return MessageTrigger.LE_LIGHT_LEND_SUCCESS;
            } else if (lendResultMsg.getLendStatus().isLendFailed()) {
                return MessageTrigger.LE_LIGHT_LEND_FAILED;
            } else if (lendResultMsg.getLendStatus().isRejected()) {
                return MessageTrigger.LE_LIGHT_LEND_REJECT;
            }
        }
        return lendResultMsg.getTrigger();
    }

    private boolean isUseLightNewTriggerByAssetType(String uid, String assetType) {
        return StringUtils.equals(assetType, UserAccTypeCode.LIGHT_ASSET.name());
    }


    /**
     * 发送借款结果消息
     *
     * @param lendResultMsg
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SECURITYLEND_LENDRESULT, contextSourceType =
            ContextSourceType.METHOD_PARAM)
    public void sendLendResultMsg(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendResultMsg lendResultMsg) {

        // 处理预借款放款结果状态
        finishPreLendResult(lendResultMsg);

        fillWithFlowNodeInfo(lendResultMsg);

        //发送消息
        boolean isLightAsset = LendUtils.isLightAsset(lendResultMsg.getAssetBank(), configs);
        if (isLightAsset) {
            lendResultMsg.setAssetType(UserAccTypeCode.LIGHT_ASSET.name());
        } else {
            lendResultMsg.setAssetType(UserAccTypeCode.HEAVY_ASSET.name());
        }
        // 设置trigger
        lendResultMsg.setTrigger(getTrigger(lendResultMsg));
        lendResultMsg.setLendResultTime(new Date());
        try {
            lendResultMsg.setRepayAmountByYuan(LendUtils.getRepayAmountByYuan(lendResultMsg));
            lendResultMsg.setLendAmountByYuan(LEUtils.toYuanV2(lendResultMsg.getLendAmount()).toString());
            log.info("le lend result mq message is {}", JSON.toJSONString(lendResultMsg));
        } catch (Exception e) {
            log.warn("build lendResult amount error.", e);
        }
        if (1 == leSwitchConfig.getLeEventSdkSwitch()) {
            log.info(LendengineMsgTopic.EXCHANGE_LEND_RESULT + " send event is {}", JSON.toJSONString(lendResultMsg));
            eventProducer.send(LeEventSdkEnum.USR_LOAN.getCode(), (new Date()).getTime(), lendResultMsg.getUid(),
                    lendResultMsg);
        } else {
            sendMsg(LendengineMsgTopic.EXCHANGE_LEND_RESULT, null, lendResultMsg);
        }
        //兼容发送失败消息
        if (lendResultMsg.getLendStatus().isLendFailed()) {
            if (lendResultMsg.isDlLend()) {
                sendDlLendFailMsg(LendUtils.buildDLLoanFailMsg(lendResultMsg));
            } else {
                sendLoanFailMsg(LendUtils.buildLoanFailMsg(lendResultMsg));
            }
        }

        //兼容发送审核拒绝消息
        if (lendResultMsg.getLendStatus().isRejected()) {
            if (lendResultMsg.isAuditedOvertime()) {
                LendFailMsg lendFailMsg = LendUtils.buildLoanFailMsg(lendResultMsg);
                lendFailMsg.setOrderNo(lendResultMsg.getOrderNo()); //审核拒绝充值为当前订单号
                sendLoanFailMsg(lendFailMsg);
            } else {
                sendLoanAuditRejectMsg(LendUtils.buildAuditRejectMsg(lendResultMsg));
            }
        }

        //兼容发送已借款消息
        if (lendResultMsg.getLendStatus().isLent()) {
            LendSuccessMsg lendSuccessMsg = LendUtils.buildLendSuccessMsg(lendResultMsg);
            if (lendResultMsg.isDlLend()) {
                sendDlLendSuccessMsg(LendUtils.buildDlLendSuccessMsg(lendResultMsg));
            } else {
                sendLendSuccessInfo(lendSuccessMsg);
            }
            sendLendSuccessMessage(lendResultMsg.getUid());
            //小时报
            sendLendSuccessMsg(lendSuccessMsg);
        }

        try {
            //订单终态发送监控消息
            if (lendResultMsg.getLendStatus().isRejected() || lendResultMsg.getLendStatus().isLent() || lendResultMsg.getLendStatus().isLendFailed()) {
                Map<String, Object> orderResultMonitor = Maps.newHashMap();
                orderResultMonitor.put("uid", lendResultMsg.getUid());
                orderResultMonitor.put("orderNo", lendResultMsg.getOrderNo() == null ?
                        lendResultMsg.getFirstOrderNo() : lendResultMsg.getOrderNo());
                orderResultMonitor.put("lendStatus", lendResultMsg.getLendStatus());
                orderResultMonitor.put("bizType", lendResultMsg.getBizType());
                orderResultMonitor.put("assetBank", lendResultMsg.getAssetBank());
                orderResultMonitor.put("assetProductId", lendResultMsg.getAssetProductId());
                orderResultMonitor.put("lendAmount", lendResultMsg.getLendAmount());
                orderResultMonitor.put("tradeStatus", TradeStatus.END.name());
                orderResultMonitor.put("lendSource", lendResultMsg.getLendSource());
                sendLendStepMonitorMsg(MonitorStepEnum.ORDER_RESULT, JSON.toJSONString(orderResultMonitor));
            }
        } catch (Exception e) {
            log.warn("发送订单终态监控消息异常", e);
        }
    }

    /**
     * 填充处理消息发送放款消息动态流程视图埋点数据
     *
     * @param lendResultMsg 放款结果消息数据
     */
    private void fillWithFlowNodeInfo(LendResultMsg lendResultMsg) {
        Map<String, String> bizData = Maps.newHashMap();
        String bizStatus = LoanServiceMapLeSceneEnum.PROCESSING.getCode();
        if (lendResultMsg.getLendStatus().isLendFailed() || lendResultMsg.getLendStatus().isRejected()) {
            bizStatus = LoanServiceMapLeSceneEnum.FAILED.getCode();
        }
        if (lendResultMsg.getLendStatus().isLent()) {
            bizStatus = LoanServiceMapLeSceneEnum.SUCCESS.getCode();
        }
        bizData.put("bizStatus", bizStatus);
        FlowTraceContextThreadLocal.addBizData(bizData);
        FlowTraceContextThreadLocal.addNo(lendResultMsg.getSubmitBizSerial());
        FlowTraceContextThreadLocal.addUid(lendResultMsg.getUid());
    }

    /**
     * 发送异常订单处理结果
     */
    public void sendBlockLendResult(LESetOrderFailReq setOrderFailReq) {
        sendMsg(LendengineMsgTopic.EXCHANGE_BLOCKED_LEND_NOTIFY, null, setOrderFailReq);
    }

    /**
     * 发送放款时效监控消息
     */
    public void sendLendIntervalMsg(LendIntervalMsg lendIntervalMsg) {
        try {
            lendEngineRabbitTemplate.sendMessage(LendengineMsgTopic.EXCHANGE_BLOCKED_DATAANALYSIS_LENDINTERVAL, null,
                    lendIntervalMsg, null);
        } catch (Exception e) {
            log.warn(" sendLendIntervalMsg 消息发送失败, 消息内容:" + JSON.toJSONString(lendIntervalMsg), e);
        }
    }

    /**
     * 发送event最大失败次数
     */
    public void sendMaxEventFailedTimesMsg(EventMaxFailedTimesMsg eventMaxFailedTimesMsg) {
        try {
            lendEngineRabbitTemplate.sendMessage(LendengineMsgTopic.EXCHANGE_EVENT_MAX_FAILED_TIMES, null,
                    eventMaxFailedTimesMsg, null);
        } catch (Exception e) {
            log.warn(" sendMaxEventFailedTimesMsg 消息发送失败, 消息内容:" + JSON.toJSONString(eventMaxFailedTimesMsg), e);
        }
    }

    /**
     * 发送hold帐金额给魔方
     */
    public void sendAmountToMagic(LendHoldAmountMsg lendHoldAmountMsg) {
        sendMsg(LendengineMsgTopic.EXCHANGE_HOLD_AMOUNT, null, lendHoldAmountMsg);
    }

    /**
     * 发送eventId
     */
    public void sendEventIds(List<Long> eventIds) {
        sendMsg(LendengineMsgTopic.EXCHANGE_EVENT_IDS, null, eventIds);
    }

    /**
     * 发送小时报请款消息  APP、二次路由、API、外呼、预借款
     *
     * @param message
     */
    public void sendLendConfirmMsg(LendConfirmMsg message) {
        sendMsg(LendengineMsgTopic.EXCHANGE_LEND_CONFIRM_STATISTICS, null, message);
    }

    /**
     * 新核心
     *
     * @param message
     */
    public void sendNewLendSuccessMsg(LoanSuccessMsg message) {
        sendMsg(LendengineMsgTopic.EXCHANGE_DATAANALYSIS_LOAN_SUCCESS, null, message);
    }

    /**
     * 轮询重路由资方后发送消息
     *
     * @param lendRecordNew
     */
    public void sendSwitchoverRouteBankMsg(LendRecord lendRecordNew) {
        LendRecord lendRecordSend = new LendRecord();
        lendRecordSend.setId(lendRecordNew.getId());
        lendRecordSend.setUid(lendRecordNew.getUid());
        lendRecordSend.setBizType(lendRecordNew.getBizType());
        lendRecordSend.setOrderNo(lendRecordNew.getOrderNo());
        lendRecordSend.setBizSerial(lendRecordNew.getBizSerial());
        lendRecordSend.setAssetBank(lendRecordNew.getAssetBank());
        lendRecordSend.setAssetProductId(lendRecordNew.getAssetProductId());
        lendRecordSend.setLendStatus(lendRecordNew.getLendStatus());
        lendRecordSend.setLendCardId(lendRecordNew.getLendCardId());
        lendRecordSend.setFundTag(lendRecordNew.getFundTag());
        lendRecordSend.setLendAmount(lendRecordNew.getLendAmount());
        sendMsg(LendengineMsgTopic.EXCHANGE_SWITCH_OVER_ROUTE_BANK, null, lendRecordSend);
    }

    /**
     * 重建订单资方后发送消息
     *
     * @param bankInfo
     * @param uid
     * @param bizSerial
     */
    public void sendReBuildOrderRouteBankMsg(LendApplyBo.BankRoute.RouteBankInfo bankInfo, String uid,
                                             String bizSerial) {
        try {
            Map<String, Object> param = Maps.newHashMap();
            param.put("uid", uid);
            param.put("assetBank", bankInfo.getBank());
            param.put("assetProductId", bankInfo.getAssetId());
            param.put("bizSerial", bizSerial);
            sendMsg(LendengineMsgTopic.EXCHANGE_SWITCH_OVER_ROUTE_BANK, null, param);
        } catch (Exception e) {
            log.warn("重建订单资方后发送消息异常", e);
        }
    }

    /**
     * 预借款流程后发送消息
     *
     * @param lendOperationRecordBo 包含预借款操作记录的实体对象，用于消息内容的构建。
     */
    public void sendPreLoanProcessMsg(LendOperationRecordBo lendOperationRecordBo) {
        try {
            // 尝试发送消息到预借款流程消息主题
            sendMsg(LendengineMsgTopic.EXCHANGE_PRE_LOAN_PROCESS, null, lendOperationRecordBo);
        } catch (Exception e) {
            // 捕获并记录消息发送异常
            log.warn("预借款流程发送消息异常", e);
        }
    }


    /**
     * 预借款触达发送
     *
     * @param uid     用户唯一标识符，用于标识消息的接收者。
     * @param msgType 消息类型，定义了消息的具体内容和处理方式，使用PreLoanMsgTypeEnum进行枚举
     */
    public void sendHeavyPreLoanMsg(String uid, PreLoanMsgTypeEnum msgType) {
        Map<String, Object> params = Maps.newHashMap();
        try {
            // 准备消息参数，包括用户ID、消息类型和触发事件的主题
            params.put("uid", uid);
            params.put("msgType", msgType.name());
            params.put("trigger", LendengineMsgTopic.EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG);
            // 发送消息到消息队列
            sendMsg(LendengineMsgTopic.EXCHANGE_LOANPRODUCT_PRE_LOAN_MSG, null, params);
        } catch (Exception e) {
            // 记录消息发送失败的日志
            log.error("Failed to EXCHANGE_PRE_LOAN_MSG into queue: " + JSON.toJSONString(params), e);
        }
    }

    /**
     * 神策 ：借款异常消息推送
     */
    public void sendLendExceptionMsg(LendExceptionMsg lendExceptionMsg) {
        try {
            sendMsg(LendengineMsgTopic.EXCHANGE_LOANPRODUCT_LEND_EXCEPTION, null, lendExceptionMsg);
            MetricsLogger.logJson("lendExceptionMsg", JSON.toJSONString(lendExceptionMsg));
        } catch (Exception e) {
            log.error("sendLendExceptionMsg消息发送失败, 消息内容: " + JSON.toJSONString(lendExceptionMsg), e);
        }
    }

    /**
     * 完成预借款结果的处理。
     * 该方法主要用于在预借款申请完成后，根据贷款状态更新相关的待处理借款请求信息。
     *
     * @param lendResultMsg 借款结果的消息对象，包含贷款的状态等信息。
     */
    public void finishPreLendResult(LendResultMsg lendResultMsg) {
        try {
            // 检查是否为预借款类型，如果不是，则直接返回
            if (!LendTypeCode.isPreLoan(lendResultMsg.getLendType())) {
                return;
            }
            // 根据贷款结果更新待处理的借款请求
            pendingLendRequestService.updateByLendResult(lendResultMsg.getSubmitBizSerial(),
                    convertLendStatus(lendResultMsg.getLendStatus()), lendResultMsg.getLendAmount());
        } catch (Exception e) {
            // 记录预借款放款结果处理异常的日志
            LELog.error(log, e, () -> LogPayLoad.of("预借款放款结果处理异常", lendResultMsg));
        }
    }

    /**
     * 发送订单hold消息
     *
     * @param lendOrderHoldMsg 。订单hold消息对象，包含订单信息、hold信息等
     */
    public void sendLendOrderHoldMsg(LendOrderHoldMsg lendOrderHoldMsg) {
        try {
            sendMsg(LendengineMsgTopic.EXCHANGE_LEND_ORDER_HOLD, null, lendOrderHoldMsg);
        } catch (Exception e) {
            // 记录异常的日志
            LELog.error(log, e, () -> LogPayLoad.of("发送订单hold消息异常", lendOrderHoldMsg));
        }
    }


    /**
     * 发送借贷审核结果消息
     *
     * @param auditMsg 包含审核结果信息的Map对象，键值对表示不同的属性
     *                 包括但不限于申请者ID、审核状态、审核意见等
     */
    public void sendLendAuditResult(Map<String, Object> auditMsg) {
        try {
            // 尝试发送借贷审核结果消息到指定主题
            sendMsg(LendengineMsgTopic.EXCHANGE_LEND_AUDIT_RESULT, null, auditMsg);
        } catch (Exception e) {
            // 当消息发送过程中出现异常时，记录详细的错误信息和堆栈跟踪
            log.warn("sendLendAuditResult发送消息处理异常" + JSON.toJSONString(auditMsg), e);
        }
    }

    /**
     * 将放款状态转换为预借款状态。
     *
     * @param lendStatus 放款状态代码，来自LendStatusCode枚举。
     * @return 预借款状态，根据放款状态不同，返回LEND_SUCCESS（放款成功）或LEND_FAILED（放款失败）。
     */
    private PreLoanStatus convertLendStatus(LendStatusCode lendStatus) {
        // 如果放款状态为已借出，则转换为预借款成功状态
        if (LendStatusCode.isLent(lendStatus)) {
            return PreLoanStatus.LEND_SUCCESS;
            // 如果放款状态为贷款失败或被拒绝，则转换为预借款失败状态
        } else if (LendStatusCode.isLendFailed(lendStatus) || LendStatusCode.isRejected(lendStatus)) {
            return PreLoanStatus.LEND_FAILED;
        }
        // 记录预借款状态异常的日志
        LELog.error(log, null, () -> LogPayLoad.of("预借款放款状态异常，", lendStatus));
        return PreLoanStatus.LEND_FAILED;
    }


    /**
     * 发送放款暂停消息
     *
     * @param bizSerial 业务流水号
     * @param bfKey 业务键
     * @param delayMillis 延迟毫秒数
     */
    public void sendBizFlowDelayPullMsg(String bizSerial, String bfKey, long delayMillis) {
        try {
            BizFlowPullMsg bizFlowPullMsg = BizFlowPullMsg.of(bizSerial, bfKey);
            // 尝试发送借贷审核结果消息到指定主题
            sendMessageWithoutLimiter(LendengineMsgTopic.EXCHANGE_BIZ_FLOW_DELAY_PULL, null, bizFlowPullMsg, delayMillis);
        } catch (Exception e) {
            // 当消息发送过程中出现异常时，记录详细的错误信息和堆栈跟踪
            log.error("sendBizFlowDelayPullMsg发送消息处理异常:{}", bizSerial, e);
        }
    }
}
