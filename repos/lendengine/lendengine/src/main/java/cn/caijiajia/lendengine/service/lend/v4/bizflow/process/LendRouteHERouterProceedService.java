package cn.caijiajia.lendengine.service.lend.v4.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.bo.FundInfoV3;
import cn.caijiajia.lendengine.common.bo.HERouterOutput;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.constant.LendNodeName;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.kafka.KafkaTrackUtil;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Hengine排序策略结果处理
 *
 * @author 付晓飞
 * @date 2024/3/8 3:43 下午
 */
@Slf4j
@Service
public class LendRouteHERouterProceedService extends BizFlowLendService {

    public static final String ASSET_SEPARATOR = "-";

    @Override
    public String getBizNodeName() {
        return "Hengine排序策略结果处理";
    }

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_SORT_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 lendRouteContextV3) {
        Map<String, Object> facts = processContext.getFacts();
        // 获取排序策略输出
        HERouterOutput output = JSON.parseObject(JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect), HERouterOutput.class);
        LELog.printByEnv(log, "排序策略输出：{}", JSON.toJSONString(output));
        lendRouteContextV3.getFundInfoV3().setHerouterOutput(output);
        // 处理结果
        invokeRouterOutput(processContext, output, lendRouteContextV3);
        KafkaTrackUtil.sendCostTimeNode(lendRouteContextV3.getLendRouteBoV3().getCostTrackBizId(),
                LendNodeName.DO_SORT_NODE, lendRouteContextV3.getLendRouteBoV3());
        return createSuccessProcessResult();
    }

    private void invokeRouterOutput(ProcessContext<LendRouteContextV3> processContext, HERouterOutput output, LendRouteContextV3 context) {
        String result = Optional.ofNullable(output).map(HERouterOutput::getOutputAssetId).orElse(LendRouteV3Constants.EMPTY);
        result = result.trim();
        switch (result) {
            case LendRouteV3Constants.EMPTY:
            case LendRouteV3Constants.EMPTY_STRING:
                result = getRouteDefaultAssetId(processContext, output,context);
                break;
            case LendRouteV3Constants.END:
            case LendRouteV3Constants.BLOCKED:
            case LendRouteV3Constants.ERROR:
                // 结果为空或异常时处理：打印warn日志，将设置需要降级
                LELog.warn(log, null, () -> LogPayLoad.of(StringUtils.joinWith(",", "HEngine路由资方校验异常", output.getOutput_describe()),
                        processContext.getRequestParam().getLendRouteBoV3().getBizSerial()));
                resultError(processContext);
                return;
            default:
        }
        // 校验结果
        checkResult(processContext, result);
        // 设置路由成功和路由结果输入项
        mockYiDunResultAccept(processContext);
        mockYiDunResult(processContext, result);
        if (output != null) {
            processContext.getRequestParam().getFundInfoV3().setCanUseEquity(output.getCanUseEquity());
        }
    }

    /**
     * 获取默认兜底资方
     *
     * @param processContext 路由上下文
     * @param output 策略输出
     * @param context 路由参数
     * @return 默认兜底资方
     */
    private String getRouteDefaultAssetId(ProcessContext<LendRouteContextV3> processContext, HERouterOutput output, LendRouteContextV3 context) {
        String routeDefaultAssetId = configs.getRouteDefaultAssetId();
        //配置为资方-资金包格式,这里取资金包作为结果
        String[] parts = routeDefaultAssetId.split(ASSET_SEPARATOR);
        //数组长度小于2,异常处理
        if (parts.length<=1) {
            LELog.warn(log, null, () -> LogPayLoad.of(StringUtils.joinWith(",", "HEngine路由资方校验异常", output.getOutput_describe()),
                    processContext.getRequestParam().getLendRouteBoV3().getBizSerial()));
            resultError(processContext);
            return LendRouteV3Constants.ERROR;
        }
        //打印日志进行路由兜底资方告警
        logWarnDefaultAsset(LendRouteV3Constants.LOG_MONITOR_AD_V3, context);
        return parts[1];
    }

    /**
     * 校验策略结果，不在策略输入的资方池中的资方时，打印异常
     *
     * @param processContext 上下文
     * @param result         策略结果资方
     */
    private void checkResult(ProcessContext<LendRouteContextV3> processContext, String result) {
        final FundInfoV3 fundInfoV3 = processContext.getRequestParam().getFundInfoV3();
        final List<String> list = fundInfoV3.getProcessHitList();
        if (CollectionUtils.isEmpty(list) || !list.contains(fundInfoV3.getAssetIdWithBankAssetIdDict().get(result))) {
            LELog.warn(log, null, () -> LogPayLoad.of("HEngine路由资方校验异常，路出资方不在策略池中", result, list));
        }
    }

    private void resultError(ProcessContext<LendRouteContextV3> processContext) {
        processContext.getFacts().put(LendRouteV3Constants.HENGINE_ROUTER_EXECUTE_ERROR, Boolean.TRUE);
    }

    private void mockYiDunResultAccept(ProcessContext<LendRouteContextV3> processContext) {
        processContext.getFacts().put(LendRouteV3Constants.YI_DUN_DECISION_RESULT, LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT);
    }

    private void mockYiDunResult(ProcessContext<LendRouteContextV3> processContext, String result) {
        processContext.getFacts().put(LendRouteV3Constants.YI_DUN_ROUTE_RESULT, result);
        processContext.getFacts().put(LendRouteV3Constants.HENGINE_ROUTER_EXECUTE_ERROR, Boolean.FALSE);
    }


}
