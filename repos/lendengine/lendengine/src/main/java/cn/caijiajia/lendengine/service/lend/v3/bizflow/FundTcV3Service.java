package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService.WENA_FUND_SCHEDULE_LIMIT;
import static cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants.FUNDS_GET_TC;

@Service
public class FundTcV3Service extends BizFlowLendService {

    private static final int W_50_INT = 500000;
    Logger logger = LoggerFactory.getLogger(FundTcV3Service.class);
    @Autowired
    TcInputMySqlSalveService tcInputMySqlService;

    @Autowired
    Configs configs;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public String getBizNodeName() {
        return "资金头寸节点";
    }

    @Override
    @FlowOrder
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_FUND_TC, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 context) {
        FlowTraceContextThreadLocal.addBizData(LendEngineServiceMapConstant.BIZ_FLOW_BIZ_SERIAL, processContext.getBizSerial());
        KafkaTrackUtil.startNode(context.getLendRouteBoV3().getCostTrackBizId(), LendNodeName.QUERY_FUND_POSITION_NODE);
        doTcFilterAction(context);
        KafkaTrackUtil.sendCostTimeNode(context.getLendRouteBoV3().getCostTrackBizId(),
                LendNodeName.QUERY_FUND_POSITION_NODE, context.getLendRouteBoV3());
        TraceMonitor.addStep(context.getLendRouteBoV3().getTraceSerial(), FUNDS_GET_TC);
        return createSuccessProcessResult();
    }


    private Map<String, Integer> getCurAssetIdTcValueFromMysql() {
        return tcInputMySqlService.getTcAssetTotalValue(true);
    }

    private Map<String, Integer> getWeNaTcMap(LendRouteContextV3 context) {
        validateTc(context);
        Map<String, Integer> tcMap;
        context.getFundInfoV3().setTcWeNaAssetMap(tcMap = buildTcWeNaAssetMap(context));
        return tcMap;

    }

    private void validateTc(LendRouteContextV3 context) {
        context.getFundInfoV3().setProcessSourceTc(new ArrayList<>(configFunctions.getWeNaScheduleFundsLimitWithLogMonitor().keySet()));
    }


    private void doTcFilterAction(LendRouteContextV3 context) {
        filterAction(getLeTcLeMap(context), getWeNaTcMap(context), context);

    }

    private void filterAction(Map<String, Integer> tcCurMysqlMap, Map<String, Integer> tcWeNaMap, LendRouteContextV3 context) {
        // 排期兜底逻辑： 1. 排期为空；2. 排期和为0；3. 可用头寸和小于50w
        Integer tcSum = tcWeNaMap.values().stream().reduce(0, Integer::sum);
        Integer tcEnable = tcWeNaMap.entrySet().stream()
                .filter(e -> transSafeInteger(tcWeNaMap.get(e.getKey())) > transSafeInteger(tcCurMysqlMap.get(e.getKey())))
                .map(e -> transSafeInteger(tcWeNaMap.get(e.getKey())) - transSafeInteger(tcCurMysqlMap.get(e.getKey())))
                .reduce(0, Integer::sum);
        Map<String, Object> reqFacts = context.getLendRouteBoV3().fetchReqFacts();
        if (tcWeNaMap.isEmpty() || tcSum == 0 || tcEnable < W_50_INT) {
            configFunctions.getWeNaScheduleFundsLimitBottom(tcWeNaMap);
            reqFacts.put(LendRouteInputKeyV3Service.InputKey.HEAVY_ROUTE_TC_ZYB_BOTTOM, true);
        }
        List<String> listAfterTc = tcWeNaMap.keySet().stream()
                .filter(k -> transSafeInteger(tcWeNaMap.get(k)) > transSafeInteger(tcCurMysqlMap.get(k))).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(listAfterTc)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_TC_V3, ErrorRspCode.ASSET_FILTER_LIMIT_OUT.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.ASSET_FILTER_LIMIT_OUT);
        }
        tcWeNaMap.forEach((key, value) -> reqFacts.put(StringUtils.substringAfter(key, "-") + WENA_FUND_SCHEDULE_LIMIT, value));
        context.getFundInfoV3().setProcessAfterTc(listAfterTc);
        riskAdDetect(context);
    }

    private void riskAdDetect(LendRouteContextV3 context) {
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(context.getFundInfoV3().getProcessAfterTc())
                && context.getFundInfoV3().getProcessAfterTc().size() == 1) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AFTER_TC_1_V3, ErrorRspCode.V3_AFTER_TC_LEFT_1_ASSET_ID.getMsg(), context);
        }
    }

    private Integer transSafeInteger(Integer tcValue) {
        if (ObjectUtils.isEmpty(tcValue)) {
            return 0;
        }
        return tcValue;
    }


    private Map<String, Integer> buildTcWeNaAssetMap(LendRouteContextV3 context) {
        Map<String, Integer> assetTcMap = new HashMap<>();
        Set<Map.Entry<String, String>> scheduleLimits = configFunctions.getWeNaScheduleFundsLimit().entrySet();
        if (CollectionUtils.isEmpty(scheduleLimits)) {
            return assetTcMap;
        }
        for (Map.Entry<String, String> entry : scheduleLimits) {
            String k = entry.getKey();
            String v = entry.getValue();
            String bankAssetId;
            if (StringUtils.isEmpty(bankAssetId = context.getFundInfoV3().getAssetIdWithBankAssetIdDict().get(k))) {
                logger.warn("头寸信息映射有误,assetId:{},value:{}", k, v);
                continue;
            }
            try {
                assetTcMap.put(bankAssetId, new BigDecimal(v).multiply(new BigDecimal(1_00_00)).intValue());
            } catch (Exception e) {
                logger.warn("维纳头寸数值异常! assetId:{},value:{}", k, v);
            }
        }
        return assetTcMap;
    }


    private Map<String, Integer> getLeTcLeMap(LendRouteContextV3 context) {
        Map<String, Integer> tcCurMysqlMap = getCurAssetIdTcValueFromMysql();
        Map<String, Integer> map = new HashMap<>(tcCurMysqlMap.size());
        if (MapUtils.isNotEmpty(tcCurMysqlMap)) {
            for (Map.Entry<String, Integer> entry : tcCurMysqlMap.entrySet()) {
                String k = entry.getKey();
                Integer v = entry.getValue();
                String bankAssetId;
                if (StringUtils.isEmpty(bankAssetId = context.getFundInfoV3().getAssetIdWithBankAssetIdDict().get(k))) {
                    continue;
                }
                try {
                    map.put(bankAssetId, new BigDecimal(v).intValue());
                } catch (Exception e) {
                    logger.warn("借款引擎头寸数值异常! assetId:{},value:{}", k, v);
                }
            }

        }
        context.getFundInfoV3().setTcAssetIdLeMap(map);
        return map;
    }


}
