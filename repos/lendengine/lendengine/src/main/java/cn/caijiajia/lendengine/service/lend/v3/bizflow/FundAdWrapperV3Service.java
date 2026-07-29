package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.bo.AdSparklingExecuteMonitorLog;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.BizFlowConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FundAdWrapperV3Service extends BizFlowLendService {

    public static final String FACTS_ADMISSION_RESULT = "leAdmissionResultList";
    public static final String FACTS_RISK_DEAD_KEY = "originalObject";
    public static final String FACTS_ASSET_ID = "assetId";
    public static final String FACTS_ADMISSION_LIST = "leAdmissionList";


    @Override
    public String getBizNodeName() {
        return "准入封装节点";
    }

    @Override
    @FlowOrder
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SP_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 context) {
        monitorAdSparkling(processContext, context);
        validateAndSetAdmissionList(processContext, context);
        return createSuccessProcessResult();
    }

    /**
     * 准入日志监控
     *
     * @param processContext
     */
    private void monitorAdSparkling(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        try {
            // 构建sparkling 准入监控日志实体
            AdSparklingExecuteMonitorLog monitorLog = new AdSparklingExecuteMonitorLog();
            // 基础信息
            monitorLog.setUid(context.getLendRouteBoV3().getUid());
            monitorLog.setBizSerial(context.getLendRouteBoV3().getBizSerial());
            monitorLog.setTraceId(MDC.get("traceId"));
            // 请求时间
            monitorLog.setRequestTime(new Date());
            // 耗时
            long l = System.currentTimeMillis() - (long) processContext.getFacts().get(BizFlowConstants.FACTS_HEAVY_ROUTE_AD_SUBMIT_MS);
            monitorLog.setConsumingMillisecond(l);
            // 准入策略输入
            List<Map<String, Object>> adInputFundInfos = (List<Map<String, Object>>) processContext.getFacts().get(FACTS_ADMISSION_LIST);
            if (!CollectionUtils.isEmpty(adInputFundInfos)) {
                List<String> adInputFunds = adInputFundInfos.stream().map(x -> (String) x.get(BizFlowConstants.FACTS_ASSET_ID)).collect(Collectors.toList());
                monitorLog.setAdInputFunds(adInputFunds);
                monitorLog.setAdInputFundSize(adInputFunds.size());
            } else {
                monitorLog.setAdInputFundSize(0);
            }
            // 准入策略输出
            Object result = processContext.getFacts().get(FACTS_ADMISSION_RESULT);
            List<Map<String, Map<String, Object>>> resultList = (List<Map<String, Map<String, Object>>>) result;
            if (!CollectionUtils.isEmpty(resultList)) {
                List<String> adOutputFunds = buildAdSpOutput(resultList, processContext);
                monitorLog.setAdOutputFunds(adOutputFunds);
                monitorLog.setAdOutputFundSize(adOutputFunds.size());
            } else {
                monitorLog.setAdInputFundSize(0);
            }
            LogMonitorUtil.log(LogMonitorUtil.LOG_MONITOR_HEAVY_ROUTE_AD_EXECUTE, () -> monitorLog);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("准入策略监控日志打印错误", context.getLendRouteBoV3().getBizSerial()));
        }
    }


    @SuppressWarnings("unchecked")
    private void validateAndSetAdmissionList(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Object result;
        List<String> listPassAdmission;
        //准入结果为空走兜底资方
        if (ObjectUtils.isEmpty(result = processContext.getFacts().get(FACTS_ADMISSION_RESULT))) {
            listPassAdmission = getDefaultAssetId();
            context.getFundInfoV3().setProcessAfterAdmission(listPassAdmission);
            logWarnDefaultAsset(LendRouteV3Constants.LOG_MONITOR_AD_V3, context);
            return;
        }

        context.getFundInfoV3().setYiDunResult(result);
        List<Map<String, Map<String, Object>>> resultList = (List<Map<String, Map<String, Object>>>) result;
        //经过准入策略处理后的输出结果(含被拒绝的,分析使用)
		context.getFundInfoV3().setProcessAfterAdmissionOutput(buildAdSpOutput(resultList, processContext));

        //检查资方准入结果并过滤出准入成功的资方
        listPassAdmission = dealWithAdmissionResultByAssetId(resultList, processContext, context);

        context.getFundInfoV3().setProcessAfterAdmission(listPassAdmission);
    }

    /**
     * 处理策略输出结果，获取准入通过的资金包列表
     * 当所有资金包的准入结果既不是accept也不是reject，走兜底逻辑
     *
     * @param resultList 策略输出结果
     * @param processContext 资金路由上下文
     * @param context bizflow流程参数
     * @return 资金包列表
     */
    private List<String> dealWithAdmissionResultByAssetId(List<Map<String, Map<String, Object>>> resultList, ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {

        List<String> listPassAdmission;
        //判断是否有任一准入结果为accept或reject
        //如果所有的策略结果既不是accept,也不是reject,则进行准入结果兜底
        boolean hasRejectOrAccept = hasRejectOrAccept(resultList);
        if(hasRejectOrAccept){
            //非兜底,正常过滤成功的资方
            listPassAdmission = filterAcceptAssetIds(resultList, processContext);
        }else{
            //兜底资方
            listPassAdmission = getDefaultAssetId();
            logWarnDefaultAsset(LendRouteV3Constants.LOG_MONITOR_AD_V3, context);
        }

        //结果为空抛出异常
        if (ObjectUtils.isEmpty(listPassAdmission)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AD_V3, ErrorRspCode.ADMISSION_RESULT_EMPTY.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.ADMISSION_RESULT_EMPTY);
        }

        return listPassAdmission;
    }

    /**
     * 获取准入兜底资金包
     *
     * @return 兜底资金包
     */
    private List<String> getDefaultAssetId() {
        List<String> listPassAdmission;
        String defaultAssetId = configs.getRouteDefaultAssetId();
        listPassAdmission = new ArrayList<>();
        listPassAdmission.add(defaultAssetId);
        return listPassAdmission;
    }

    /**
     * 获取准入通过的资金包列表
     * 过滤结果为accept的资金包
     *
     * @param resultList 策略输出结果
     * @param processContext 资金路由上下文
     * @return 准入通过的资金包列表
     */
    private  List<String> filterAcceptAssetIds(List<Map<String, Map<String, Object>>> resultList, ProcessContext<LendRouteContextV3> processContext) {
        List<String> listPassAdmission;
        listPassAdmission = resultList
                .stream()
                .filter(x -> StringUtils.equals(String.valueOf(x.get(LendRouteV3Constants.YI_DUN_DECISION_RESULT))
                        , LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT)
                        && x.get(FACTS_RISK_DEAD_KEY).get(BizFlowConstants.FACTS_ASSET_ID_LIST) != null)
                .map(x -> (List<String>) x.get(FACTS_RISK_DEAD_KEY).get(BizFlowConstants.FACTS_ASSET_ID_LIST))
                .collect(ArrayList::new, ArrayList::addAll, ArrayList::addAll);
        return listPassAdmission;
    }

    /**
     * 判断任一准入结果是否有reject或者accept
     *
     * @param resultList 策略输出结果
     * @return 任一准入结果是否有reject或者accept
     */
    private boolean hasRejectOrAccept(List<Map<String, Map<String, Object>>> resultList) {
        return resultList.stream()
                .map(x -> String.valueOf(x.get(LendRouteV3Constants.YI_DUN_DECISION_RESULT)))
                .anyMatch(result -> LendRouteV3Constants.YI_DUN_DECISION_STATUS_REJECT.equals(result) ||
                        LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT.equals(result));
    }

    private List<String> buildAdSpOutput(List<Map<String, Map<String, Object>>> resultList, ProcessContext<LendRouteContextV3> processContext) {
        List<String> listPassAdmissionLogicOutput;
        listPassAdmissionLogicOutput = resultList.stream()
                .map(x -> (List<String>) x.get(FACTS_RISK_DEAD_KEY).get(BizFlowConstants.FACTS_ASSET_ID_LIST))
                .collect(ArrayList::new, ArrayList::addAll, ArrayList::addAll);
		return listPassAdmissionLogicOutput;
    }

}
