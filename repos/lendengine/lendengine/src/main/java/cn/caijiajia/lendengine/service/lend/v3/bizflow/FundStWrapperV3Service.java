package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.HERouterOutput;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v4.bizflow.constants.LendRouteBizFlowFactEnum;
import cn.caijiajia.lendengine.service.lend.v4.service.passmodel.PassModelCacheService;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants.FUND_ROUTER_STRATEGY;
import static cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants.FUND_SORT;

/**
 * 资金排序策略后置处理
 *
 * @author 付晓飞
 * @date 2025/10/30 15:48
 */
@Slf4j
@Service
public class FundStWrapperV3Service extends BizFlowLendService {

    @Autowired
    private TrackingService trackingService;

    @Autowired
    private PassModelCacheService passModelCacheService;

    @Override
    public String getBizNodeName() {
        return "策略节点封装";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        TraceMonitor.addStep(context.getLendRouteBoV3().getTraceSerial(), FUND_ROUTER_STRATEGY);
        validateAndSetStrategyBank(processContext, context);
        // 耗时埋点
        TraceMonitor.addStep(context.getLendRouteBoV3().getTraceSerial(), FUND_SORT);
        // 打印排序后置节点资方结果信息（经过了排序策略）
        trackingService.trackingSTRecord(context, null, "postFundStResult", null, null, null, context.getFundInfoV3().getAssetId());
        // 保存通过率模型结果
        savePassModelResult(processContext, context);
        return createSuccessProcessResult();
    }


    private void validateAndSetStrategyBank(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        Map<String, Object> facts = processContext.getFacts();
        if (StringUtils.equals(String.valueOf(facts.get(LendRouteV3Constants.ST_PROCESS_FLAG)), LendRouteV3Constants.ST_PROCESS_F)) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_ASSET_V3, ErrorRspCode.STRATEGY_RESULT_EMPTY.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.STRATEGY_RESULT_EMPTY);
        }
        if (!StringUtils.equals(String.valueOf(facts.get(LendRouteV3Constants.YI_DUN_DECISION_RESULT)), LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT)
                && !context.getLendRouteBoV3().getLendRouteWay().equals(LendRouteWayEnum.POLL)
                && !LeBizUtils.lendRoutePreLend(context.getLendRouteBoV3())
        ) {
            facts.put(LendRouteV3Constants.ST_PROCESS_FLAG, LendRouteV3Constants.ST_PROCESS_D);
            return;
        }
        if (!StringUtils.equals(String.valueOf(facts.get(LendRouteV3Constants.YI_DUN_DECISION_RESULT)), LendRouteV3Constants.YI_DUN_DECISION_STATUS_ACCEPT)
                && (context.getLendRouteBoV3().getLendRouteWay().equals(LendRouteWayEnum.POLL)
                || LeBizUtils.lendRoutePreLend(context.getLendRouteBoV3()))
        ) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_ASSET_V3, ErrorRspCode.STRATEGY_RESULT_EMPTY.getMsg(), context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.STRATEGY_RESULT_EMPTY);
        }
        pass(context, facts);
    }

    private void pass(LendRouteContextV3 context, Map<String, Object> facts) {
        String assetId = String.valueOf(facts.get(LendRouteV3Constants.YI_DUN_ROUTE_RESULT));
        String bank = context.getFundInfoV3().getAssetIdWithBankDict().get(assetId);
        if (StringUtils.isEmpty(bank)) {
            LELog.warn(log, null, () -> ErrorRspCode.STRATEGY_RESULT_ERROR.getMsg() + " : " + assetId);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.STRATEGY_RESULT_ERROR);
        }
        riskAdDetect(context);
        context.getFundInfoV3().setBank(bank);
        context.getFundInfoV3().setAssetId(assetId);
        context.getFundInfoV3().setCanUseEquity(context.getFundInfoV3().getCanUseEquity());
        // REQ-34839 息费明细改造：可排序资金列表（列表1）= 策略排序输出（HERouterOutput.sortable_asset_ids）原顺序，供合成支持路由的资金列表
        captureSortableFundList(context);
        facts.put(LendRouteV3Constants.ST_PROCESS_FLAG, LendRouteV3Constants.ST_PROCESS_P);
    }

    /**
     * REQ-34839 息费明细改造：捕获可排序资金列表（列表1，排序命中、可放款的 assetId 有序列表）。
     * 直接取 HEngine 路由策略输出 {@link HERouterOutput#getSortable_asset_ids()} 顺序，不二次重排；
     * 做防御性拷贝避免后续节点修改原列表。策略输出为空时不覆盖，保留默认空列表。
     */
    private void captureSortableFundList(LendRouteContextV3 context) {
        HERouterOutput herouterOutput = context.getFundInfoV3().getHerouterOutput();
        if (herouterOutput == null) {
            return;
        }
        List<String> sortableAssetIds = herouterOutput.getSortable_asset_ids();
        if (CollectionUtils.isNotEmpty(sortableAssetIds)) {
            context.getFundInfoV3().setSortableFundAssetIds(new java.util.ArrayList<>(sortableAssetIds));
        }
    }

    private void riskAdDetect(LendRouteContextV3 context) {
        if (CollectionUtils.isNotEmpty(context.getFundInfoV3().getProcessAfterAdmission())
                && context.getFundInfoV3().getProcessAfterAdmission().size() == 1) {
            warnLog(context);
        }
    }

    private void warnLog(LendRouteContextV3 context) {
        if (StringUtils.equals(LendRouteWayEnum.POLL.name(), context.getLendRouteBoV3().getLendRouteWay().name())) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AFTER_AD_1_V3_POLL, ErrorRspCode.V3_AFTER_AD_LEFT_1_ASSET_ID_PLL.getMsg(), context);
        } else {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AFTER_AD_1_V3, ErrorRspCode.V3_AFTER_AD_LEFT_1_ASSET_ID.getMsg(), context);
        }
    }

    /**
     * 保存模型执行结果
     *
     * @param processContext    bizflow上下文
     * @param context   路由上下文
     */
    private void savePassModelResult(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        try {
            // 1. 如果已经使用了模型执行结果的缓存，则不需要缓存
            Optional<Boolean> modelResultCachedFlag = BizFlowContextUtils.getFactBoolean(processContext, LendRouteBizFlowFactEnum.USE_CACHED_PASS_MODEL_RESULT_FLAG);
            if (modelResultCachedFlag.orElse(false)) {
                return;
            }
            Optional<String> modelResult = BizFlowContextUtils.getFactString(processContext, LendRouteBizFlowFactEnum.PASS_MODEL_RESULT);
            // 2. 判断模型执行结果是否为空
            if (modelResult.isEmpty()) {
                return;
            }
            passModelCacheService.savePassModelCache(context.getLendRouteBoV3().getUid(), modelResult.get());
        } catch (Exception e) {
            LELog.warn(log, e, () -> "保存模型执行结果异常");
        }
    }
}
