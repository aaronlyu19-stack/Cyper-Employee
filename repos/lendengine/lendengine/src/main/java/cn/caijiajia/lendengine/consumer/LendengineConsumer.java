package cn.caijiajia.lendengine.consumer;

import cn.caijiajia.contract.common.resp.ContractCreatedRespV2;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.base.LELogger;
import cn.caijiajia.lendengine.bo.PayBo;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.LESwitchConfig;
import cn.caijiajia.lendengine.constant.FunSwitchCode;
import cn.caijiajia.lendengine.constant.HLMType;
import cn.caijiajia.lendengine.constant.ProductContractSceneEnum;
import cn.caijiajia.lendengine.domain.TLendEquity;
import cn.caijiajia.lendengine.lendapply.ILendApplyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.service.bizflowclient.ILendBizFlowClient;
import cn.caijiajia.lendengine.lendapply.service.applycenter.ApplyCenterProxyClient;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.BizFlowIdentifierUtils;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.impl.event.handler.RetryEventDcpMsgHandler;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.job.EventHandleJob;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendfaillog.ILendFailLogService;
import cn.caijiajia.lendengine.service.lendfaillog.LendFailLog;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.orderpayoff.IOrderPayOffService;
import cn.caijiajia.lendengine.service.orderpayoff.OrderPayOff;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.service.route.ICreditSparklingService;
import cn.caijiajia.lendengine.util.CutLineModeEnumUtil;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @Auther: houjun
 * @Date: 2018/5/23 11:26
 * @Description:
 */
@Component
@Slf4j
public class LendengineConsumer {

    public static final String LIMIT_REVIEW_SCENE_LOAN_IN_PROCESS_SUPPLEMENT = "LIBJ";
    public static final String LIMIT_REVIEW_ROUTING_CUSTOMER_LOAN_BEFORE = "LB_SMHCS";
    /**
     * HLM 客群标签
     */
    private static final String HLM_MAGIC_KEY_DEFAULT = "r_listhub_r_hlm_by_scene";
    private static final int MAGIC_SUCCESS_CODE = 200;
    @Autowired
    private Configs configs;
    @Autowired
    private ILendFailLogService lendFailLogService;
    @Autowired
    private ILendRecordService lendRecordService;
    @Autowired
    private EventHandleJob eventHandleJob;
    @Autowired
    private IEventService eventService;
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private LendFunctionService lendFunctionService;
    @Autowired
    private ILendApplyCommitService lendApplyCommitService;
    @Autowired
    private RetryEventDcpMsgHandler retryEventDcpMsgHandler;
    @Autowired
    private IOrderPayOffService orderPayOffService;
    @Autowired
    private ICreditSparklingService creditSparklingService;
    @Autowired
    private MagicQueryApiService magicQueryApiService;
    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;
    @Autowired
    private LESwitchConfig switchConfig;
    @Autowired
    private ApplyCenterProxyClient applyCenterProxyClient;
    @Autowired
    private PreLoanManageService preLoanManageService;

    @Autowired
    private EquityService equityService;

    @Autowired
    private ILendBizFlowClient lendBizFlowClient;

    public void receiveLoanAuditResult(@Payload LoanAuditMsg loanAuditMsg) {

        if (loanAuditMsg == null) {
            log.warn("接收消息内容错误:method :receiveLoanAuditResult");
            return;
        }
        if (!"lendengine".equals(loanAuditMsg.getRequestChannel())) {
            return;
        }

        PayBo payBo = JSON.parseObject(loanAuditMsg.getExtInfo(), PayBo.class);

        if (payBo == null) {
            //风控审核时当前record必然只有一条数据，所以此时可以通过orderNo查询，其他场景不能使用orderNo查询
            LendRecord lendRecord = lendRecordService.getByOrderNo(loanAuditMsg.getOrderNo());
            payBo = JSON.parseObject(lendRecord.getLendSnapshot(), PayBo.class);
        }

        Preconditions.checkNotNull(payBo);
        payBo.setExtendResult(loanAuditMsg.getExtendResult());

        // BizFlow新版业务流程处理
        if (BizFlowIdentifierUtils.isCommonLendApplyForBizFlow(payBo.getLeFlowIdentifier())) {
            lendApplyCommitService.receiveLoanAuditResultProceed(loanAuditMsg);
            return;
        }
        LeBizUtils.entryDeprecated(log, "receiveLoanAuditResult", loanAuditMsg);
        throw ExceptionUtils.newClientException(ErrorRspCode.ENTRY_DEPRECATED, "receiveLoanAuditResult");
    }

    public void receiveRiskBizCodeAuditResult(@Payload RiskBizCoreAuditResultMsg riskBizCoreAuditResultMsg) {
        if (riskBizCoreAuditResultMsg == null) {
            log.warn("接收消息内容错误:method :receiveRiskBizCodeAuditResult");
            return;
        }
        if (StringUtils.isBlank(riskBizCoreAuditResultMsg.getBizSerialNo())) {
            return;
        }

        //风控审核时当前record必然只有一条数据，所以此时可以通过orderNo查询，其他场景不能使用orderNo查询
        LendApply lendApply = lendApplyService.getByOrderNo(riskBizCoreAuditResultMsg.getBizSerialNo(), false);

        if (lendApply == null || !CutLineModeEnumUtil.isCutLineMode(lendApply.getCutLineMode())) {
            return;
        }
        lendApplyCommitService.resumeRunHeavyBizFlow(lendApply.getBizSerial());
    }

    /**
     * 借款失败原因
     *
     * @param lendFailReasonMsg
     */
    public void receiveLendFailReason(@Payload LendFailReasonMsg lendFailReasonMsg) {
        if (lendFailReasonMsg == null) {
            log.warn("接收消息内容错误:method :receiveLendFailReason");
            return;
        }
        try {
            LendFailLog lendFailLog = buildLendFailLog(lendFailReasonMsg);
            if (lendFailLogService.isRepetitionLendFailLog(lendFailLog)) {
                return;
            }
            lendFailLogService.save(lendFailLog);
            // 断直连订单重新拉起
            LendApply lendApply = lendApplyService.getByOrderNo(lendFailReasonMsg.getStageOrderNo(), false);
            if (lendApply == null || !CutLineModeEnumUtil.isCutLineMode(lendApply.getCutLineMode())) {
                return;
            }
            lendApplyCommitService.resumeRunHeavyBizFlow(lendApply.getBizSerial());
        } catch (Exception e) {
            LELogger.getInstance().logWarn(e, "借款失败原因msg,message:%s", JSON.toJSONString(lendFailReasonMsg));
            throw e;
        }

    }

    /**
     * event处理消息接收
     *
     * @param eventIds
     */
    public void receiveEventDeal(@Payload List<Long> eventIds) throws InterruptedException {
        if (CollectionUtils.isEmpty(eventIds)) {
            return;
        }
        List<Event> events = eventService.queryEventsByEventIds(eventIds);
        if (!CollectionUtils.isEmpty(events)) {
            eventHandleJob.dealEvent(events);
        }
    }

    /**
     * 处理docking放款消息接收
     *
     * @param message
     */
    public void receiveDockingNotifyResult(@Payload JSONObject message) {
        if (CollectionUtils.isEmpty(message)) {
            log.warn("docking notify message is empty");
            return;
        }

        log.info("docking notify message is {}", JSON.toJSONString(message));
        String bizSerial = message.getString("transSerial");
        LendRecord lendRecord = lendRecordService.getByBizSerial(bizSerial, true);

        if (lendRecord == null || lendRecord.getLendStatus().isLent() || lendRecord.getLendStatus().isLendFailed()) {
            log.warn("query lend record is null or termination bizSerial is {}", bizSerial);
            return;
        }

        if (!configFunctions.isSwitchOn(FunSwitchCode.RECEIVE_DOCKING_LEND_MSG_SWITCH, lendRecord.getAssetBank())
                || !configFunctions.isSwitchOn(FunSwitchCode.RECEIVE_DOCKING_LEND_MSG_UID_SWITCH, lendRecord.getUid())) {
            log.info("bank [{}] or uid [{}] is not in receive lend msg gray", lendRecord.getAssetBank(), lendRecord.getUid());
            return;
        }
        // BizFlow新版业务流程处理
        if (LendApplyEntranceBuilder.useBizFlow(lendRecord.getLendSnapshot())) {
            LendApplyBo lendApplyBo = JSON.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);
            lendApplyCommitService.receiveDockingNotifyResultProceed(bizSerial, message, lendApplyBo.getExtField());
            return;
        }

        LeBizUtils.entryDeprecated(log, "receiveDockingNotifyResult", message);
        throw ExceptionUtils.newClientException(ErrorRspCode.ENTRY_DEPRECATED, "receiveDockingNotifyResult");
    }

    /**
     * 接收轻资产订单结清消息
     *
     * @param message
     */
    public void receiveLightAssetPayoffMsg(@Payload JSONObject message) {
        if (null == message) {
            log.warn("接收消息内容错误:method :receiveLightAssetPayoffMsg");
            return;
        }
        String orderNo = message.getString("orderNo");
        String status = message.getString("orderStatus");
        if (!"PAY_OFF".equals(status)) {
            log.warn("接收轻资产订单结清消息内容错误:status : {}", status);
            return;
        }
        try {
            LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
            //是否是lent状态
            if (lendApply == null || !LendApplyStatus.lent.name().equals(lendApply.getApplyStatus().name())) {
                log.info("该订单状态异常, orderNo: {}", orderNo);
                return;
            }
            OrderPayOff orderPayOff = new OrderPayOff();
            orderPayOff.setUid(lendApply.getUid());
            orderPayOff.setOrderNo(lendApply.getOrderNo());
            orderPayOff.setOrderStatus(LendApplyStatus.payoff);
            orderPayOff.setCreateBy("结清消息");
            orderPayOff.setUpdateBy("结清消息");
            orderPayOffService.saveNoError(orderPayOff);

        } catch (Exception e) {
            log.error("receiveLightAssetPayoffMsg update status error, orderNo:{}", orderNo);
            throw e;
        }
    }

    /**
     * 接收百信订单回调消息
     *
     * @param message
     */
    public void receiveBxOrderNotifyResult(@Payload JSONObject message) {
        log.info("receive bxOrderResult is {}", JSON.toJSONString(message));
        if (null == message) {
            log.warn("接收消息内容错误:method :receiveBxOrderNotifyResult");
            return;
        }
        String orderNo = message.getString("orderNo");
        String orderStatus = message.getString("orderStatus");
        String bizSerial = message.getString("seqNo");
        try {
            lendFunctionService.updateBxOrderEventStatus(orderNo, orderStatus, bizSerial);
        } catch (Exception e) {
            log.error("receiveBxOrderNotifyResult update status error, orderNo:{}", orderNo);
            retryEventDcpMsgHandler.saveEvent(message);
        }
    }

    /**
     * 接收用户接入APP的消息，调用小贷环境资信策略拿到结果进行缓存
     *
     * @param message 消息体内容
     */
    public void receiveClientBootingMsg(@Payload JSONObject message) {
        // 1. 解析消息内容
        if (null == message) {
            log.warn("接收消息内容错误:method :receiveClientBootingMsg");
            return;
        }

        // 2. 判断消息类型，是否为指定事件
        String uid = message.getString("uid");
        String channel = message.getString("requestChannel");
        ParameterThreadLocal.setUid(uid);
        ParameterThreadLocal.setRequestChannel(channel);
        try {
            // 3. 获取断直灰度，判断用户客群
            if (Boolean.FALSE.equals(switchConfig.getLendCutLineSwitch())) {
                return;
            }
            // {"uid":"4df529ed-18e1-41fd-857e-9b99b9560a4e","scene":"homePage"}
            Map<String, Object> params = new HashMap<>();
            params.put("uid", uid);
            params.put("scene", "homePage");

            String hlmMagicKey = Optional.ofNullable(configs.getCreditSparklingConfig().getHlmMagicKey()).orElse(HLM_MAGIC_KEY_DEFAULT);
            String hlmType = featureQueryServiceDelegator.getFeatureValue(uid, hlmMagicKey, params);
            if (!HLMType.hasHeavyType(hlmType)) {
                return;
            }
            // 4. 判断是否为断直连模式
            if (!CutLineModeEnumUtil.isCutLineMode(applyCenterProxyClient.cutLineModeRouterRoute(uid).getCutLineMode())) {
                return;
            }
            // 5. 调用接口进行数据获取和缓存
            creditSparklingService.getCreditSparklingResult(uid, true, channel, false);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("接入APP的消息小贷环境资信策略缓存处理异常", uid));
        }
    }

    /**
     * 协议生成结果处理
     *
     * @param contractCreateMsg 协议生成结果消息
     */
    public void receiveContractSignResult(@Payload ContractCreatedRespV2 contractCreateMsg) {
        if (contractCreateMsg == null) {
            log.warn("接收消息内容错误:method :receiveContractSignResult");
            return;
        }
        try {
            // 只处理借款产品授信的协议消息
            if (CollectionUtils.isEmpty(contractCreateMsg.getScenePeriods())) {
                return;
            }
            boolean b = contractCreateMsg.getScenePeriods().stream().anyMatch(x -> StringUtils.equals(x, ProductContractSceneEnum.CREDIT_PRODUCT.name()));
            if (!b) {
                return;
            }
            final String uid = contractCreateMsg.getUid();
            // 接入协议SDK生成协议时，订单号 为 snapshotRespList 中的 bizSerial
            String orderNo = contractCreateMsg.getSnapshotRespList().get(0).getBizSerial();
            LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
            if (lendApply == null) {
                return;
            }
            // 重新拉起 bizflow
            lendApplyCommitService.resumeRunHeavyBizFlow(lendApply.getBizSerial());
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("借款产品授信的协议消息处理失败", contractCreateMsg));
        }

    }

    /**
     * 预借款放款处理（接风险审核消息）
     *
     * @param message 用户审核数据
     */
    public void dealWithAuditResult(@Payload Object message) {
        try {
            if (message == null) {
                log.error(PreLoanConstant.RECEIVE_NULL_MSG + "method :dealWithAuditResult");
                return;
            }
            JSONObject jsonObject = JSON.parseObject(message.toString());
            String uid = jsonObject.get("uid").toString();
            String result = jsonObject.get("messageType").toString();

            if (StringUtils.isBlank(result)) {
                log.error(PreLoanConstant.RECEIVE_NULL_MSG + "method :dealWithAuditResult, 消息内容:{}", JSON.toJSONString(jsonObject));
                return;
            }

            // 预借款
            ParameterThreadLocal.setUid(uid);
            // 执行放款
            log.info("异步放款流程-走LE放款处理开始:uid-{}", uid);
            preLoanManageService.preLoanConsumerManage(uid, result);
        } catch (Exception e) {
            log.error("预借款-接风险审核消息放款处理失败,message:{}", message, e);
            throw e;
        }
    }

    /**
     * 重审客户预借款放款处理
     *
     * @param message 审核结果
     */
    public void receiveLimitReviewResult(@Payload Object message) {
        if (Objects.isNull(message)) {
            log.error(PreLoanConstant.RECEIVE_NULL_MSG + "method :receiveLimitReviewResult");
            return;
        }
        JSONObject jsonObject = JSON.parseObject(message.toString());
        String uid = jsonObject.get("uid").toString();
        ParameterThreadLocal.setUid(uid);
        //如果额度重审后预借款开关关闭，则不处理
        if (configs.getLimitReviewPreloanGrayConfig() == 0) {
            return;
        }
        try {
            String status = jsonObject.get("status").toString();
            String scene = jsonObject.get("scene").toString();
            String routingCustomer = jsonObject.get("routingCustomer").toString();
            String supplementSerial = jsonObject.get("bizSerialNo").toString();
            //如果场景为贷中补件且routingCustomer为贷前重申,并且补件流水号不为空,则处理消息
            if (LIMIT_REVIEW_SCENE_LOAN_IN_PROCESS_SUPPLEMENT.equals(scene) && LIMIT_REVIEW_ROUTING_CUSTOMER_LOAN_BEFORE.equals(routingCustomer) && StringUtils.isNotBlank(supplementSerial)) {
                preLoanManageService.preLoanByLimitReviewResult(uid, status, supplementSerial);
            }
        } catch (Exception e) {
            log.error("额度重审后预借款-接风险审核消息放款处理失败,message:{}", message, e);
            throw e;
        }
    }

    /**
     * 接收权益订单生成消息，生成权益订单
     * @param equityOrderCreateMsg      权益订单生成消息
     */
    public void receiveEquityOrderCreateMsg(@Payload EquityOrderCreateMsg equityOrderCreateMsg) {
        if (equityOrderCreateMsg == null) {
            log.warn("接收消息内容错误:method :receiveEquityOrderGenerateMsg");
            return;
        }
        if (!equityOrderCreateMsg.isLendEquityOrder()) {
            // 非借款权益订单
            return;
        }
        String parentBizSerial = equityOrderCreateMsg.getRelationSerial();
        if (StringUtils.isBlank(parentBizSerial)) {
            return;
        }
        List<LendApply> lendApplies = lendApplyService.getByBizSerialList(Collections.singletonList(parentBizSerial));
        if (CollectionUtils.isEmpty(lendApplies)) {
            log.warn("权益订单生成异常，未找到对应的借款订单, 借款流水号：{}", parentBizSerial);
            return;
        }
        LendApply apply;
        apply = getLendApply(lendApplies);
        if (!StringUtils.contains(apply.getBizTypeTag(), BizTypeTagCode.USED_EQUITY.getTag())) {
            log.warn("权益订单生成异常，该借款订单未使用权益, 借款流水号：{}", apply.getBizSerial());
            return;
        }
        TLendEquity tLendEquity = new TLendEquity();
        tLendEquity.setUid(equityOrderCreateMsg.getUid());
        tLendEquity.setBizSerial(parentBizSerial);
        tLendEquity.setOrderNo(apply.getOrderNo());
        tLendEquity.setEquityProductCode(equityOrderCreateMsg.getProductCode());
        tLendEquity.setEquityOrderNo(equityOrderCreateMsg.getOrderNo());
        tLendEquity.setEquityValue(equityOrderCreateMsg.getAmount());
        equityService.createOrUpdateEquity(tLendEquity);
    }

    /**
     * 接收权益订单变更消息，更新权益订单
     * @param equityOrderChangeMsg      权益订单变更消息
     */
    public void receiveFundEquityOrderChangeMsg(@Payload FundEquityOrderChangeMsg equityOrderChangeMsg) {
        if (equityOrderChangeMsg == null) {
            log.warn("接收资金权益订单变更消息内容错误:method :receiveFundEquityOrderChangeMsg");
            return;
        }
        if (StringUtils.isBlank(equityOrderChangeMsg.getEquityOrderNo()) || equityOrderChangeMsg.getEquityAmount() == null) {
            log.warn("接收资金权益订单变更消息异常，参数错误:method :receiveFundEquityOrderChangeMsg");
            return;
        }
        try {
            boolean update = equityService.updateEquityAmount(equityOrderChangeMsg.getEquityOrderNo(), equityOrderChangeMsg.getEquityAmount());
            if (!update) {
                log.warn("接收资金权益订单变更消息异常，未更新成功数据，权益订单号:{}", equityOrderChangeMsg.getEquityOrderNo());
            }
        } catch (Exception e) {
            log.warn("接收资金权益订单变更消息异常，更新权益异常，权益订单号:{}", equityOrderChangeMsg.getEquityOrderNo(), e);
        }
    }

    /**
     * 业务流拉取
     *
     * @param bizFlowPullMsg 订单业务流拉取消息
     */
    public void bizFlowPull(@Payload BizFlowPullMsg bizFlowPullMsg) {
        try {
            lendBizFlowClient.resumeRun(null, bizFlowPullMsg.getBizSerial(), null);
        } catch (Exception e) {
            log.warn("业务流拉取消息处理异常，业务流水号:{}", bizFlowPullMsg.getBizSerial(), e);
        }
    }

    /**
     * 获取订单申请信息
     *
     * @param lendApplies 订单申请信息列表
     * @return 订单申请信息
     */
    private LendApply getLendApply(List<LendApply> lendApplies) {
        LendApply apply;
        if (lendApplies.size() > 1) {
            Optional<LendApply> lentApply = lendApplies.stream().filter(lendApply -> lendApply.getApplyStatus() == LendApplyStatus.lent).findFirst();
            apply = lentApply.orElseGet(() -> lendApplies.stream().max(Comparator.comparing(LendApply::getCreatedAt)).get());
        } else {
            apply = lendApplies.get(0);
        }
        return apply;
    }


    private LendFailLog buildLendFailLog(LendFailReasonMsg lendFailReasonMsg) {

        return LendFailLog.builder()
                .assetBank(getAssetBank(lendFailReasonMsg))
                .orderNo(lendFailReasonMsg.getStageOrderNo() == null ? "null" : lendFailReasonMsg.getStageOrderNo())
                .failedReason(lendFailReasonMsg.getFailReason() == null ? "null" : StringUtils.left(lendFailReasonMsg.getFailReason(), 255))
                .uid(lendFailReasonMsg.getUid() == null ? "null" : lendFailReasonMsg.getUid())
                .assetProductId(lendFailReasonMsg.getAssetId() == null ? "null" : lendFailReasonMsg.getAssetId())
                .content(JSONObject.toJSONString(lendFailReasonMsg))
                .build();
    }

    private String getAssetBank(LendFailReasonMsg lendFailReasonMsg) {
        String assetBank = lendFailReasonMsg.getBank();
        if (StringUtils.isBlank(assetBank)) {
            if (StringUtils.isNotBlank(lendFailReasonMsg.getAssetId())) {
                String bank = configs.getMappingBank().get(lendFailReasonMsg.getAssetId());
                if (StringUtils.isNotBlank(bank)) {
                    assetBank = BankEnum.valueOf(bank).name();
                }
            }
        }
        return assetBank;
    }
}
