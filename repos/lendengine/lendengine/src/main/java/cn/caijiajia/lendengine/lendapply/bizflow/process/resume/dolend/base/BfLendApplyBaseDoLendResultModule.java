package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend.base;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.bo.BankGateWayResult;
import cn.caijiajia.lendengine.bo.CoopInfo;
import cn.caijiajia.lendengine.bo.TransResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.bizcommon.lendstatusdesc.util.LendDescUtils;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.DockingNotifyResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.logmonitor.LogMonitorService;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_RESULT)
public class BfLendApplyBaseDoLendResultModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private Configs configs;

    @Autowired
    private LogMonitorService logMonitorService;

    private static QueryTradeReq buildQueryTradeReq(LendApplyCommitInput input, LendApplyBo lendApplyBo, UserInfo userInfo) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();

        QueryTradeReq queryTradeReq = new QueryTradeReq();
        queryTradeReq.setBizSerial(lendRecordDataBo.getBizSerial());
        queryTradeReq.setStageOrderNo(lendApplyBo.getStageOrderNo());
        queryTradeReq.setAccountNo(userInfo.getCustomerNo());
        queryTradeReq.setUid(input.getUid());
        queryTradeReq.setBank(lendRecordDataBo.getBank());
        return queryTradeReq;
    }

    private static String fetchRawDockingReason(Map<String, Object> queryResult) {
        Optional<String> reason = calcLendFailReason(queryResult.get("reason"));
        if (reason.isPresent()) {
            return reason.get();
        }
        Optional<String> message = calcLendFailReason(queryResult.get("message"));
        if (message.isPresent()) {
            return message.get();
        }
        return null;
    }

    private static Optional<String> calcLendFailReason(Object reasonObj) {
        if (reasonObj == null) {
            return Optional.empty();
        }
        String reason = StringUtils.trimToNull(reasonObj.toString());
        if (reason == null || StringUtils.equals("null", reason)) {
            return Optional.empty();
        }
        return Optional.of(reason);
    }

    private static String calcReason(String rawReason) {
        rawReason = StringUtils.trimToNull(rawReason);
        if (rawReason == null) {
            return LendDescUtils.bgPrefix() + "未返回描述";
        }
        if (StringUtils.equals("null", rawReason)) {
            return LendDescUtils.bgPrefix() + "未返回描述";
        }
        return LendDescUtils.bgPrefix() + rawReason;
    }

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        Map<String, Object> queryResult = queryDockingNotifyResult(input, lendApplyBo, userInfo, processContext);
        TransResult transResult = getTransResult(queryResult, processContext);

        lendApplyBo.fetchTime().setDockingLendResultQueryCount(lendApplyBo.fetchTime().getDockingLendResultQueryCount() + 1);
        boolean resultNotFound = updateTransResultForNotFound(transResult, lendApplyBo.fetchTime(), lendApplyBo);
        if (resultNotFound) {
            BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.DOCKING_LOAN_CALL_SUCCESS);
        }
        sendMonitorMsg(input, lendApplyBo, userInfo, transResult);
        lendApplyBo.updateLendResultReason(transResult.getLendFailReason());
        lendApplyBo.fetchLendRecordDataBo().fetchDockingResult().setRawReason(transResult.getRawReason());

        // 轻资产轮询灰度
        processContext.getFacts().put(BizFlowConstants.LIGHT_RE_ROUTE_LENT_FLAG,
                LEGraySwitchUtil.isSwitchOn(
                        LEFunSwitchCode.LIGHT_RE_ROUTE_LENT_GRAY,
                        context.getInput().getUid(),
                        configs.getFunGraySwitchNew()));
        switch (transResult.getResult()) {
            case SUCCESS:
                updateLendApplyBoByResult(lendApplyBo, queryResult, transResult);
                BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.TRUE);
                return createSuccessProcessResult();
            case FAILED:
                BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS, Boolean.FALSE);
                return createSuccessProcessResult();
            default:
                BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.DOCKING_LOAN_SUCCESS);
                return createPausedProcessResult("放款结果查询中:" + transResult.getResult());
        }
    }

    public Map<String, Object> queryDockingNotifyResult(LendApplyCommitInput input, LendApplyBo lendApplyBo, UserInfo userInfo, ProcessContext<LendApplyCommitContext> processContext) {
        // 如果当前有存储浮动利率为空的标识，则以资金查询的放款结果为准
        Boolean variableInterestRateWithNull = false;
        if (Objects.nonNull(processContext)) {
            variableInterestRateWithNull = BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.VARIABLE_INTEREST_RATE_WITH_NULL).orElse(false);
        }
        if (BooleanUtils.isTrue(variableInterestRateWithNull)) {
            return queryTradeStatusFromBG(input, lendApplyBo, userInfo);
        }
        Optional<DockingNotifyResultMsgResp> dockingNotifyResultMsgRespOptional = lendBizCacheProxyService.dockingNotifyResultMsgResp(input.getBizSerial(), lendApplyBo.fetchLendRecordDataBo().getBizSerial(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_CACHE)
                .filter(item -> BooleanUtils.isNotTrue(item.getResolved()));
        if (dockingNotifyResultMsgRespOptional.isPresent()) {
            DockingNotifyResultMsgResp dockingNotifyResultMsgResp = dockingNotifyResultMsgRespOptional.get();
            dockingNotifyResultMsgResp.setResolved(Boolean.TRUE);
            return dockingNotifyResultMsgResp.getReceivedMsg();
        }
        Map<String, Object> result = receiveDockingNotifyResultByBxCallback(processContext);
        if (MapUtils.isNotEmpty(result)) {
            return result;
        }
        return queryTradeStatusFromBG(input, lendApplyBo, userInfo);
    }

    /**
     * 根据bizSerial查询放款结果
     *
     * @param input       借款提交参数
     * @param lendApplyBo 借款申请信息
     * @param userInfo    用户信息
     * @return 放款结果
     */
    private Map<String, Object> queryTradeStatusFromBG(LendApplyCommitInput input, LendApplyBo lendApplyBo, UserInfo userInfo) {
        QueryTradeReq queryTradeReq = buildQueryTradeReq(input, lendApplyBo, userInfo);
        Map<String, Object> queryResult = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
        LELog.info(log, () -> LogPayLoadInvoke.of("bankGatewayProxyService#queryTradeStatus", queryTradeReq, queryResult));
        return queryResult;
    }

    /**
     * 根据上下文的facts取放款结果回调信息（bizflow 1.5 ）
     *
     * @param processContext bizflow上下文
     * @return 放款结果消息
     */
    private Map<String, Object> receiveDockingNotifyResultByBxCallback(ProcessContext<LendApplyCommitContext> processContext) {
        if (Objects.isNull(processContext)) {
            return null;
        }
        Optional<String> dockingNotifyResultMsg = BizFlowContextUtils.getFactString(processContext, BizFlowFactEnum.CALL_BACK_MSG);
        if (dockingNotifyResultMsg.isPresent()) {
            BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.CALL_BACK_MSG);
            return JSON.parseObject(dockingNotifyResultMsg.get());
        }
        return null;
    }

    private void sendMonitorMsg(LendApplyCommitInput input, LendApplyBo lendApplyBo, UserInfo userInfo, TransResult transResult) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        try {
            if (TransResultStatus.SUCCESS.equals(transResult.getResult()) || TransResultStatus.FAILED.equals(transResult.getResult())) {
                Map<String, Object> syncStatusMonitor = Maps.newHashMap();
                syncStatusMonitor.put("uid", input.getUid());
                syncStatusMonitor.put("bizSerial", lendRecordDataBo.getBizSerial());
                syncStatusMonitor.put("accountNo", userInfo.getCustomerNo());
                syncStatusMonitor.put("stageOrderNo", lendApplyBo.getStageOrderNo());
                syncStatusMonitor.put("result", transResult.getResult());
                syncStatusMonitor.put("bindCardNo", transResult.getBindCardNo());
                syncStatusMonitor.put("bizType", lendApplyBo.fetchAccount().getBizType());
                syncStatusMonitor.put("assetBank", lendRecordDataBo.getBank());
                syncStatusMonitor.put("assetProductId", lendRecordDataBo.getAssetId());
                syncStatusMonitor.put("lendSource", lendApplyBo.getLendSource());
                syncStatusMonitor.put("lendAmount", BizFlowFieldGetter.lendAmount(input, lendApplyBo));
                syncStatusMonitor.put("stage", BizFlowFieldGetter.stage(input, lendApplyBo));
                syncStatusMonitor.put("applyTime", lendApplyBo.fetchTime().getApplyTime());
                syncStatusMonitor.put("parentBizSerial", BizFlowFieldGetter.parentBizSerial(input, lendApplyBo));
                syncStatusMonitor.put("createAt", System.currentTimeMillis());
                facadeMonitorProducer.sendLendStepMonitorMsg(MonitorStepEnum.SYNC_STATUS, syncStatusMonitor);
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> "发送同步放款状态监控消息异常");
        }
    }

    private boolean updateTransResultForNotFound(TransResult transResult, LendApplyBo.Time time, LendApplyBo lendApplyBo) {
        if (TransResultStatus.NOT_FOUND != transResult.getResult()) {
            return false;
        }

        int minutes = configFunctions.bgwNotFoundMinutes();
        int times = configFunctions.bgwNotFoundTimes();

        Date doLendTime = time.getDoLendTime();
        if (doLendTime == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("放款时间丢失", lendApplyBo.getParentBizSerial()));
            if (time.getDockingLendResultQueryCount() > 2 * minutes) {
                transResult.setResult(TransResultStatus.FAILED);
                transResult.setLendFailReason("放款超时置失败:" + times + ":" + minutes);
                return true;
            }
        }
        Duration duration = DateUtil.durationBetweenNow(doLendTime);
        logMonitor(lendApplyBo, duration);

        if (DateUtil.overtime(duration, minutes) &&
                time.getDockingLendResultQueryCount() > times) {
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setLendFailReason("放款超时置失败:" + times + ":" + minutes);
            return true;
        }
        return false;
    }

    private void logMonitor(LendApplyBo lendApplyBo, Duration duration) {
        if (duration.toMinutes() > 60) {
            LogMonitorUtil.log(LogMonitorUtil.FUNDCORE_STATUS_NOT_FOUND, () -> {
                Map<String, Object> jsonMap = Maps.newHashMap();
                jsonMap.put("orderNo", lendApplyBo.getStageOrderNo());
                jsonMap.put("bank", lendApplyBo.fetchLendRecordDataBo().getBank());
                jsonMap.put("assetId", lendApplyBo.fetchLendRecordDataBo().getAssetId());
                jsonMap.put("times", 1);
                return jsonMap;
            });
        }
    }

    private void updateLendApplyBoByResult(LendApplyBo lendApplyBo, Map<String, Object> queryResult, TransResult transResult) {
        LendApplyBo.LendRecordDataBo.DockingResult dockingResult = lendApplyBo.fetchLendRecordDataBo().fetchDockingResult();

        // 获取实际放款方
        if (queryResult.containsKey("lendFundCode") && queryResult.get("lendFundCode") != null) {
            dockingResult.setLendFundCode((String) queryResult.get("lendFundCode"));
        }

        dockingResult.setBankStageOrderBo(transResult.getBankStageOrderBo());
        updateBizDate(transResult, dockingResult);

        // docking扩展参数
        if (queryResult.containsKey("ext") && queryResult.get("ext") != null) {
            lendApplyBo.getExtField().put("dockingResult", queryResult.get("ext"));
        }

        dockingResult.setEachPeriodPayable(transResult.getEachPeriodPayable());
        dockingResult.setServiceCall(transResult.getServiceCall());
        dockingResult.setInterestRate(transResult.getInterestRate());
        dockingResult.setCoopName(transResult.getCoopName());
        dockingResult.setInsuFeeRate(transResult.getInsuFeeRate());
        dockingResult.setInsuName(transResult.getInsuName());
        dockingResult.setFundInterestRate(transResult.getFundInterestRate());
        dockingResult.setIsVariableInterestRate(transResult.getIsVariableInterestRate());

        checkAndFixDockingResult(dockingResult, lendApplyBo);
    }

    public void updateBizDate(TransResult transResult, LendApplyBo.LendRecordDataBo.DockingResult dockingResult) {
        if (transResult.getBizDate() != null) {
            dockingResult.setBizDate(transResult.getBizDate());
            return;
        }
        if (dockingResult.getBizDate() != null) {
            LELog.error(log, null, () -> LogPayLoad.of("资方放款时间已存在，未进行处理，需要人工排查其正确性", transResult));
        }
    }

    private void checkAndFixDockingResult(LendApplyBo.LendRecordDataBo.DockingResult dockingResult, LendApplyBo lendApplyBo) {
        if (dockingResult.getBizDate() == null) {
            LELog.warn(log, null, () -> "资方放款结果响应内容有误, 缺少字段 bizDate, 修复为当前系统时间 : "
                    + lendApplyBo.fetchLendRecordDataBo().getBank() + " : " + lendApplyBo.fetchLendRecordDataBo().getAssetId());
            dockingResult.setBizDate(Date.from(Instant.now()));
        }
    }

    public TransResult getTransResult(Map<String, Object> queryResult, ProcessContext<LendApplyCommitContext> processContext) {
        BankGateWayResult bankGateWayResult = JSON.toJavaObject(new JSONObject(queryResult), BankGateWayResult.class);

        TransResult transResult = new TransResult();
        TransResultStatus stageOrderStatus = bankGateWayResult.getStageOrderStatus();
        if (stageOrderStatus == null) {
            stageOrderStatus = bankGateWayResult.getResult();
        }
        transResult.setBindCardNo(bankGateWayResult.getBindCardNo());
        transResult.setResult(stageOrderStatus);
        transResult.setMerchSerial(bankGateWayResult.getMerchSerial());
        transResult.setRawReason(fetchRawDockingReason(queryResult));
        transResult.setLendFailReason(calcReason(transResult.getRawReason()));
        if (queryResult.get("bank") != null) {
            transResult.setBank(String.valueOf(queryResult.get("bank")));
        }
        if (queryResult.get("bankStageOrderBo") != null) {
            BankStageOrderBo bankStageOrderBo = JSON.parseObject(queryResult.get("bankStageOrderBo").toString(), BankStageOrderBo.class);
            transResult.setBankStageOrderBo(bankStageOrderBo);
            if (BooleanUtils.isTrue(bankStageOrderBo.getIsVariableInterestRate()) && Objects.isNull(bankStageOrderBo.getFundInterestRate())) {
                // 如果当前是浮动利率，但是资金返回利率为空，需要hold住并告警
                logMonitorService.variableInterestRateWithNull(queryResult);

                // 流程上下文存利率获取异常标识，用以下次消息重试时标识去接口获取
                if (Objects.nonNull(processContext)) {
                    processContext.getFacts().put(BizFlowFactEnum.VARIABLE_INTEREST_RATE_WITH_NULL.getKey(), true);
                }
                throw ExceptionUtils.newClientException(ErrorRspCode.VARIABLE_INTEREST_RATE_WITH_NULL);
            }
            transResult.setFundInterestRate(bankStageOrderBo.getFundInterestRate());
            transResult.setIsVariableInterestRate(bankStageOrderBo.getIsVariableInterestRate());
        }
        try {
            if (queryResult.get("bizDate") != null) {
                transResult.setBizDate(new Date((Long) queryResult.get("bizDate")));
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> "convert date error.");
        }
        // 先加try
        try {
            Map extMap = MapUtils.getMap(queryResult, "ext");
            if (extMap != null) {
                transResult.setEachPeriodPayable(MapUtils.getInteger(extMap, "eachPeriodPayable"));
                transResult.setServiceCall(MapUtils.getString(extMap, "serviceCall"));
                transResult.setInterestRate((BigDecimal) (MapUtils.getObject(extMap, "interestRate")));
                if (extMap.get("coopInfo") != null) {
                    List<CoopInfo> coopInfo = JSONObject.parseArray(JSONObject.toJSONString(extMap.get("coopInfo")), CoopInfo.class);
                    if (CollectionUtils.isNotEmpty(coopInfo)) {
                        String coopName = coopInfo.stream().map(CoopInfo::getCoopName).collect(Collectors.joining(","));
                        transResult.setCoopName(coopName);
                    }
                }
                transResult.setInsuFeeRate((BigDecimal) (MapUtils.getObject(extMap, "insuFeeRate")));
                transResult.setInsuName(MapUtils.getString(extMap, "insuName"));
            }
        } catch (Exception e) {
            LELog.warn(log, e, () -> "convert extMap error");
        }
        return transResult;
    }

}
