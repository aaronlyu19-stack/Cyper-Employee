package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.IBizFlowDeclaration;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.BizPredicateEnum;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.utils.LeLogMonitorIndicatorCalculator;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendBasePredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.BlockScenePayload;
import cn.caijiajia.lendengine.util.DateUtil;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.caijiajia.risktool.ExceptionCodeEnum;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Arrays;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Optional;

/**
 * @author limingliang
 */
public class LeLogMonitor {

    private static final String DEFAULT = "DEFAULT";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    /**
     * bizFlow超时时间间隔「分钟」
     */
    private static final int BF_TIMEOUT_INTERVAL_MINUTE = 5;
    /**
     * bizFlow并发请求异常
     */
    private static final String ERROR_MSG_BIZ_FLOW_CONCURRENT_REQUEST = ExceptionCodeEnum.CONCURRENT_REQUEST.toString();

    private LeLogMonitor() {
    }

    private static void log(LeLogMonitorKey key, Object payload) {
        MetricsLogger.logJson(key.getKey(), payload);
    }

    /**
     * bizFlow流程节点抛出异常
     */
    public static void bizFlowModuleException(IBizFlowDeclaration flowDeclaration, ProcessContext<?> processContext, String errorMessage) {
        JSONObject payload = new JSONObject();
        assembleBfCommon(flowDeclaration, processContext, payload);
        payload.put("errorMessage", StringUtils.trimToEmpty(errorMessage));

        log(LeLogMonitorKey.BIZ_FLOW_MODULE_EXCEPTION, payload);
    }

    /**
     * bizFlow流程节点抛出异常
     */
    public static void bizFlowModuleException(IBizFlowDeclaration flowDeclaration, ProcessContext<?> processContext, Exception e) {
        JSONObject payload = new JSONObject();
        assembleBfCommon(flowDeclaration, processContext, payload);
        payload.put("errorMessage", StringUtils.trimToEmpty(e.getMessage()));

        log(LeLogMonitorKey.BIZ_FLOW_MODULE_EXCEPTION, payload);
    }

    /**
     * bizFlow流程节点执行超时
     */
    public static void bizFlowTimeout(IBizFlowDeclaration flowDeclaration, ProcessContext<?> processContext, Date startTime) {
        LocalDateTime launchTime = DateUtil.parseLocalDateTime(startTime);
        Duration duration = Duration.between(launchTime, LocalDateTime.now());
        long minutes = duration.toMinutes();
        if (minutes <= BF_TIMEOUT_INTERVAL_MINUTE) {
            return;
        }

        JSONObject payload = new JSONObject();
        assembleBfCommon(flowDeclaration, processContext, payload);
        payload.put("launchTime", DATE_TIME_FORMATTER.format(launchTime));
        payload.put("minutes", minutes);
        payload.put("tag", LeLogMonitorIndicatorCalculator.calcTagForBizFlowTimeout(duration));

        log(LeLogMonitorKey.BIZ_FLOW_TIMEOUT, payload);
    }

    /**
     * bizFlow参数校验节点，校验失败拦截
     */
    public static void bfModuleDataCheckBlocked(BizPredicateEnum bizPredicate, IBizFlowDeclaration flowDeclaration, ProcessContext<?> processContext, ILendBasePredicate<?, ?> predicateService, BlockScenePayload blockScenePayload) {
        if (blockScenePayload == null) {
            blockScenePayload = new BlockScenePayload();
        }
        String predicateName = predicateService == null ? "NonePredicate" : predicateService.getClass().getSimpleName();

        JSONObject payload = new JSONObject();
        assembleBfCommon(flowDeclaration, processContext, payload);
        payload.put("predicateName", predicateName);
        payload.put("bizPredicateKey", bizPredicate.getKey());
        payload.put("bizPredicateDesc", bizPredicate.getCaption());

        payload.put("errorCode", blockScenePayload.getErrorCode());
        payload.put("errorMessage", StringUtils.trimToEmpty(blockScenePayload.getErrorMessage()));

        log(LeLogMonitorKey.BIZ_FLOW_DATA_CHECK_BLOCKED, payload);
    }

    /**
     * 流程入口处理异常
     */
    public static void entranceException(EntranceExceptionTraceDto exceptionTraceDto) {
        JSONObject payload = new JSONObject();
        payload.put("entranceKey", exceptionTraceDto.getEntranceKey().getKey());
        payload.put("entranceKeyDesc", exceptionTraceDto.getEntranceKey().getCaption());

        payload.put("bizFlowKey", Optional.ofNullable(exceptionTraceDto.getBizFlowKey()).map(BizFlowKeyEnum::getBizKey).orElse(DEFAULT));
        payload.put("bizFlowKeyDesc", Optional.ofNullable(exceptionTraceDto.getBizFlowKey()).map(BizFlowKeyEnum::getCaption).orElse(DEFAULT));
        payload.put("bizFlowBizSerial", exceptionTraceDto.getBizFlowBizSerial());

        payload.put("errorCode", exceptionTraceDto.getErrorCode());
        payload.put("errorMessage", StringUtils.trimToEmpty(exceptionTraceDto.getErrorMsg()));

        arrangePayLoad(payload, exceptionTraceDto);

        log(LeLogMonitorKey.ENTRANCE_EXCEPTION, payload);
    }

    private static void arrangePayLoad(JSONObject payload, EntranceExceptionTraceDto exceptionTraceDto) {
        if (StringUtils.equals(ERROR_MSG_BIZ_FLOW_CONCURRENT_REQUEST, payload.getString("errorMessage"))) {
            payload.put("entranceKey", LeLogMonitorEntranceKey.BIZ_FLOW_CONCURRENT_REQUEST.getKey());
            payload.put("entranceKeyDesc", LeLogMonitorEntranceKey.BIZ_FLOW_CONCURRENT_REQUEST.getCaption());
            payload.put("rawEntranceKey", exceptionTraceDto.getEntranceKey().getKey());
            payload.put("rawEntranceKeyDesc", exceptionTraceDto.getEntranceKey().getCaption());
        }
    }

    private static void assembleBfCommon(IBizFlowDeclaration flowDeclaration, ProcessContext<?> processContext, JSONObject payload) {
        if (flowDeclaration == null) {
            flowDeclaration = BizFlowDeclarationEnum.DEFAULT;
        }
        payload.put("moduleName", flowDeclaration.getModuleName());
        payload.put("moduleDesc", flowDeclaration.getModuleDescription());
        payload.put("bizFlowKey", calcBizFlowKey(processContext));
        payload.put("bizFlowBizSerial", processContext.getBizSerial());
    }

    private static String calcBizFlowKey(ProcessContext<?> processContext) {
        return BizFlowContextUtils.getFactString(processContext, BizFlowFactEnum.FLOW_SELECTED)
                .map(flowFlag -> StringUtils.join(Arrays.array(processContext.getBizKey(), flowFlag), "-"))
                .orElseGet(processContext::getBizKey);
    }
}
