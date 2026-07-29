package cn.caijiajia.lendengine.service.lend.light.v2.p070stagebuild;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LeBizActionCode;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.constant.LightRouteFilterReasonEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.process.resume.decision.LightReRouteSupportService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.tracking.TrackingService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 轻资产资方分期构建节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:09 上午
 */
@Service
@Slf4j
public class LightFundStageBuildService extends AbstractBizFlowLendService {

    @Autowired
    private LightLendFunctionService lightLendFunctionService;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LightReRouteSupportService lightReRouteSupportService;

    @Autowired
    private TrackingService trackingService;

    @Override
    public String getBizNodeName() {
        return "轻资产资方分期构建节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 获取资方信息
        log.info("轻资产资方分期构建节点:开始-bizSerial-{}", context.getLendRouteReq().getBizSerial());
        List<String> processAfterSortBank = context.getLightFundInfo().getProcessAfterSort();
        if (CollectionUtils.isEmpty(processAfterSortBank)) {
            logWarn(LightFundRouteStepEnum.SORT, ErrorRspCode.LIGHT_ROUTE_SORT_ADMISSION_RESULT_EMPTY.getMsg(), context, true);
            // 直接返回话术
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.LIGHT_ROUTE_SORT_ADMISSION_RESULT_EMPTY);
        }

        // 重转轻场景和轻资产轮询场景，分期构建后置在授信后，此处暂时不处理
        if (lightReRouteSupportService.h2LAndPollingScene(processContext)) {
            return createSuccessProcessResult();
        }
        Map<String, FundsPartner> fundsPartnerConfig = lendBizCacheProxyService.safetyFundsPartnerFromFundConfig(context.getLendRouteReq().getBizSerial(), null);
        List<FundsPartner> fundsPartners = fundsPartnerConfig.values().stream()
                .filter(fundsPartner -> AssetAttributeEnum.LIGNT_ASSET.getCode().equals(fundsPartner.getAssetsAttribute()))
                .filter(fundsPartner -> processAfterSortBank.contains(fundsPartner.getAssetId())).collect(Collectors.toList());

        // 1. 查询额度
        log.info("轻资产资方分期构建节点:查询额度开始-bizSerial-{}", context.getLendRouteReq().getBizSerial());
        Map<String, Integer> availableLimit = lightLendFunctionService.getAvailableLimit(context, fundsPartners);
        context.setAssetIdAvailableLimitMapping(availableLimit);
        log.info("轻资产资方分期构建节点:查询额度结束-bizSerial-{}", context.getLendRouteReq().getBizSerial());
        // 2. 查询资方分期
        lightLendFunctionService.bankSupportStageBuildLendRoute(fundsPartners, context);
        log.info("轻资产资方分期构建节点:查询分期结束-bizSerial-{}", context.getLendRouteReq().getBizSerial());


        // 3. 额度同分期筛选，并构建支持的分期列表
        // 预借款直接返回，过滤分期放在结果构建时(因为需要先过滤不可用资方)
        if (context.getLightFundInfo().getLightSortSparklingContext() != null && context.getLightFundInfo().getLightSortSparklingContext().isLightPreLoan()) {
            log.info("轻资产资方分期构建节点:isLightPreLoan-bizSerial-{}", context.getLendRouteReq().getBizSerial());
            return createSuccessProcessResult();
        }
        Map<String, List<PeriodAmountMapping>> stageMap = Optional.ofNullable(context.getMixAfterAssetIdPeriodMapping()).orElseGet(HashMap::new);
        stageFilterAndBuild(processContext, context, availableLimit, stageMap);
        context.setMixAfterAssetIdPeriodMapping(stageMap);
        log.info("轻资产资方分期构建节点:结束-bizSerial-{}", context.getLendRouteReq().getBizSerial());
        return createSuccessProcessResult();
    }


    /**
     * 旧逻辑：分期下限过滤 & 组装分期信息
     *
     * @param context        轻资产借款流程上下文
     * @param availableLimit 可用额度集合
     * @param stringListMap  过滤组装后的分期信息
     */
    private void stageFilterAndBuild(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context, Map<String, Integer> availableLimit, Map<String, List<PeriodAmountMapping>> stringListMap) {
        context.getLendRuleAndBgwPeriodList().entrySet().forEach(entry -> {
            Map<Integer, PeriodAmountMapping> periodAmountMappingMap = entry.getValue();
            if (periodAmountMappingMap != null) {
                String assertId = entry.getKey();
                List<PeriodAmountMapping> canUserStages = periodAmountMappingMap.values().stream()
                        .filter(periodAmountMapping -> {
                            Integer limit = Optional.ofNullable(availableLimit.get(assertId)).orElse(0);
                            // 判断用户可用额度是否小于最小区间
                            return stageFilter(processContext, context, periodAmountMapping, limit, assertId);
                        }).collect(Collectors.toList());

                if (CollectionUtils.isEmpty(canUserStages)) {
                    return;
                }
                stringListMap.put(assertId, canUserStages);
            }
        });
    }

    /**
     * 分期过滤
     *
     * @param context             上下文
     * @param periodAmountMapping 分期列表
     * @param availableLimit      额度
     * @param assertId            资方
     * @return
     */
    private boolean stageFilter(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context, PeriodAmountMapping periodAmountMapping, Integer availableLimit, String assertId) {
        // 如果分期上下限不是从策略来的，则需要走过滤逻辑，否则直接以策略返回为准
        if (BooleanUtils.isFalse(context.isPeriodAmountMappingFromHengine()) && new BigDecimal(availableLimit).compareTo(periodAmountMapping.getMinAmt()) < 0) {
            context.getLightFundInfo().addFilterLog(LightFundRouteStepEnum.STAGE_BUILD, LightRouteFilterReasonEnum.STAGE_MIN_LIMIT.getDecs(), assertId + "_" + periodAmountMapping.getPeriod());
            // 打印分期过滤下限埋点
            trackingService.trackingSparklingRecord(processContext, periodAmountMapping, availableLimit, LeBizActionCode.TRADE_LEND_FIRST_STAGE_FILTER_DOWN);
            return false;
        }
        return true;
    }


}
