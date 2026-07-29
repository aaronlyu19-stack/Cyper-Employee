package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor;

import cn.caijiajia.lendengine.common.bo.LendRouteCacheBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.common.constant.LendBlockSupplierEnum;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorKey;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.constants.LendPhaseConstants;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.MDC;

/**
 * @author limingliang
 */
public class LeLogMonitorLendRouteV4 {

    private LeLogMonitorLendRouteV4() {
    }

    private static void log(LeLogMonitorKey key, Object payload) {
        MetricsLogger.logJson(key.getKey(), payload);
    }


    public static void customerStrategyNormal(CustomerStrategyV4Req req) {
        JSONObject payload = buildForCustomerStrategy(req);
        payload.put("downGrade", false);
        log(LeLogMonitorKey.CUSTOMER_STRATEGY, payload);
    }

    public static void customerStrategyDownGrade(CustomerStrategyV4Req req, String dataSrc) {
        JSONObject payload = buildForCustomerStrategy(req);
        payload.put("downGrade", true);
        payload.put("dataSrc", dataSrc);
        log(LeLogMonitorKey.CUSTOMER_STRATEGY, payload);
    }

    public static void riskBlockForLendMatchV2(LendRiskBlockOutputForLendMatch lendRiskBlockOutput, LendMatchV2Input lendMatchV2Input) {
        JSONObject payload = new JSONObject(true);
        payload.put("bizSerial", lendMatchV2Input.getBizSerial());
        payload.put("uid", lendMatchV2Input.getUid());
        payload.put("fused", lendRiskBlockOutput.getFused());
        payload.put("desc", lendRiskBlockOutput.getDesc());
        payload.put("riskBlockType", lendRiskBlockOutput.getRiskBlockType());
        payload.put("traceId", MDC.get("traceId"));
        payload.put("phase", LendPhaseConstants.KEY_LEND_MATCH_V2);
        log(LeLogMonitorKey.RISK_BLOCK, payload);

    }

    public static void riskBlockForLendSubmit(LendRiskBlockOutputForLendSubmit lendRiskBlockOutput, LendApplyInput lendApplyInput) {
        blockForLendSubmit(lendRiskBlockOutput, lendApplyInput, LendBlockSupplierEnum.RISK);
    }

    public static void bankBlockForLendSubmit(LendRiskBlockOutputForLendSubmit lendBankBlockOutput, LendApplyInput lendApplyInput) {
        blockForLendSubmit(lendBankBlockOutput, lendApplyInput, LendBlockSupplierEnum.BANK);
    }

    private static void blockForLendSubmit(LendRiskBlockOutputForLendSubmit lendRiskBlockOutput,
                                           LendApplyInput lendApplyInput,
                                           LendBlockSupplierEnum supplier) {
        JSONObject payload = new JSONObject(true);
        payload.put("bizSerial", lendApplyInput.getBizSerial());
        payload.put("uid", lendApplyInput.getUid());
        payload.put("fused", lendRiskBlockOutput.getFused());
        payload.put("desc", lendRiskBlockOutput.getDesc());
        payload.put("riskBlockType", lendRiskBlockOutput.getRiskBlockType());
        payload.put("traceId", MDC.get("traceId"));
        payload.put("phase", LendPhaseConstants.KEY_LEND_SUBMIT);
        payload.put("supplier", supplier.name());
        log(LeLogMonitorKey.RISK_BLOCK, payload);
    }

    public static void lendRouteV4CacheHead(LendRouteContextV3 context) {
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        LendRouteCacheBo lendRouteCacheBo = context.fetchLendRouteCacheBo();
        JSONObject payload = lendRouteV4CacheCommon(lendRouteBoV3, lendRouteCacheBo);

        payload.put("cacheStatus", lendRouteCacheBo.getHeadCacheStatus());
        payload.put("statusDesc", lendRouteCacheBo.getHeadCacheDesc());
        payload.put("phase", "head");
        log(LeLogMonitorKey.LEND_ROUTE_V4_CACHE, payload);
    }

    public static void lendRouteV4CacheTail(LendRouteContextV3 context) {
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        LendRouteCacheBo lendRouteCacheBo = context.fetchLendRouteCacheBo();
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        JSONObject payload = lendRouteV4CacheCommon(lendRouteBoV3, lendRouteCacheBo);

        payload.put("cacheStatus", lendRouteCacheBo.getTailCacheStatus());
        payload.put("statusDesc", lendRouteCacheBo.getTailSaveDesc());
        payload.put("routeBank", StringUtils.isNotBlank(lendRouteV3Resp.getAssetBank()));
        payload.put("phase", "tail");
        log(LeLogMonitorKey.LEND_ROUTE_V4_CACHE, payload);
    }

    private static JSONObject lendRouteV4CacheCommon(LendRouteV3Bo lendRouteBoV3, LendRouteCacheBo lendRouteCacheBo) {
        JSONObject payload = new JSONObject(true);
        payload.put("bizSerial", lendRouteBoV3.getBizSerial());
        payload.put("uid", lendRouteBoV3.getUid());
        payload.put("lendAmount", lendRouteBoV3.getLendAmount());
        payload.put("stage", lendRouteBoV3.getStage());
        payload.put("repayType", lendRouteBoV3.getRepayType());
        payload.put("productCd", lendRouteBoV3.getProductCd());
        payload.put("lendType", lendRouteBoV3.getLendType());
        payload.put("asyncRoute", BooleanUtils.isTrue(lendRouteBoV3.getAsyncRoute()));
        payload.put("firstTimeRoute", BooleanUtils.isTrue(lendRouteBoV3.getFirstTimeRoute()));
        payload.put("supportEquity", lendRouteBoV3.isSupportEquity());
        payload.put("hasUsedEquity", lendRouteBoV3.isHasUsedEquity());
        payload.put("cacheKey", lendRouteCacheBo.getCacheKey());
        payload.put("cachedDateTime", lendRouteCacheBo.getHeadDateTime());
        payload.put("traceId", MDC.get("traceId"));
        return payload;
    }

    private static JSONObject buildForCustomerStrategy(CustomerStrategyV4Req req) {
        JSONObject payload = new JSONObject(true);
        payload.put("bizSerial", req.getBizSerial());
        payload.put("uid", req.getUid());
        payload.put("traceId", MDC.get("traceId"));
        payload.put("phase", req.getPhase());
        return payload;
    }
}
