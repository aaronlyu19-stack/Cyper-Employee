package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.bizevent.enums.TrackingEventCode;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.NewApplyUserFilterConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LeBizActionCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.producer.LendEngineTrackingProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import cn.caijiajia.productconfig.common.constant.CouponTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.time.StopWatch;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class PreFundAdV3Service extends BizFlowLendService {

    Logger logger = LoggerFactory.getLogger(PreFundAdV3Service.class);


    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Autowired
    private LendRouteV3FunctionService lendRouteV3FunctionService;

    @Autowired
    private Configs configs;

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private LendEngineTrackingProducer trackingProducer;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Override
    public String getBizNodeName() {
        return "准入前置节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        StopWatch started = StopWatch.createStarted();
        context.buildBizDuration(started);
        List<String> afterTcAssetIds = context.getFundInfoV3().getProcessAfterTc();
        //准入前置过滤日志
        LinkedHashMap<String, List<String>> logMap = new LinkedHashMap<>();
        List<Map<String, Object>> adBankAssets = new ArrayList<>();
        // 获取该bizType下的所有productCd
        List<String> productCds = lendRouteV3FunctionService.queryProductCdByBizType(BizTypeCode.valueOf(context.getLendRouteBoV3().getBizType()));
        // 获取特殊过滤信息
        Pair<Boolean, List<String>> filteredAndSupportAssetIds = filterAndSupportAssetIds(context);
        afterTcAssetIds
                .forEach(bankAssetId -> {
                    FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bankAssetId);
                    if (preFilter(context, lendConfig, bankAssetId, logMap, productCds, filteredAndSupportAssetIds)) {
                        Map<String, Object> map = Maps.newHashMap();
                        map.put(BizFlowConstants.FACTS_ASSET_ID, bankAssetId);
//						map.put(BizFlowConstants.FACTS_STRATEGY, rule.getStrategy().getYiDunStrategyKey()); // 蚁盾流程已废弃
                        safePutSpStrategyKey(bankAssetId, lendConfig, map);
                        safePutDecisionRouteKey(bankAssetId, lendConfig, map);
                        //map.put(BizFlowConstants.FACTS_SP_STRATEGY, "PF-20210602145911713");
                        adBankAssets.add(map);
                    }
                });
        // 打印准入前筛结果埋点信息
        trackingADRecord(context, null, "sparkingStrategy-preFundAdResult", null, null, null, afterTcAssetIds);
        context.getFundInfoV3().setFrontAdmissionLogMap(logMap);
        //准入资方为空时,抛出异常
        if(CollectionUtils.isEmpty(adBankAssets)){
            warnLog(context);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.PRE_ADMISSION_EMPTY);
        }
        processContext.getFacts().put(BizFlowConstants.FACTS_ADMISSION_LIST, reduceSparklingStrategyKey(adBankAssets));
        processContext.getFacts().put(BizFlowConstants.FACTS_HEAVY_ROUTE_AD_SUBMIT_MS, System.currentTimeMillis());
        return createSuccessProcessResult();
    }

    private List<Map<String, Object>> reduceSparklingStrategyKey(List<Map<String, Object>> adBankAssets) {
        if (CollectionUtils.isEmpty(adBankAssets)) {
            return new ArrayList<>();
        }
        // 遍历资金及对应的策略，将重复的策略进行归并，减少重复送入sparkling
        Map<String, List<String>> sparklingMap = new HashMap<>();
        adBankAssets.forEach(x -> {
            String sparkingStrategyKey = (String) x.get(BizFlowConstants.FACTS_SP_STRATEGY);
            sparklingMap.computeIfAbsent(sparkingStrategyKey, key -> new ArrayList<>());
            sparklingMap.computeIfPresent(sparkingStrategyKey, (key, val) -> {
                val.add((String) x.get(BizFlowConstants.FACTS_ASSET_ID));
                return val;
            });
        });
        List<Map<String, Object>> result = new ArrayList<>();
        sparklingMap.forEach((k, v) -> {
            Map<String, Object> map = new HashMap<>();
            map.put(BizFlowConstants.FACTS_SP_STRATEGY, k);
            map.put(BizFlowConstants.FACTS_ASSET_ID_LIST, v);
            result.add(map);
        });
        return result;
    }

    private void safePutSpStrategyKey(String assetId, FundConfigLendConfig lendConfig, Map<String, Object> map) {
        try {
            map.put(BizFlowConstants.FACTS_SP_STRATEGY, lendConfig.getLendSparklingModule().getSparkingStrategyKey());
        } catch (Exception e) {
            logger.warn("bank do not have spStrategy key,{}", assetId, e);
        }
    }

    private void safePutDecisionRouteKey(String assetId, FundConfigLendConfig lendConfig, Map<String, Object> map) {
        try {
            map.put(BizFlowConstants.FACTS_DECISION_ROUTE_KEY, Optional.ofNullable(lendConfig.getLendSparklingModule()).map(LendSparklingModule::getRouteStrategy).orElse(null));
        } catch (Exception e) {
            logger.warn("bank do not have decisionRouteKey,{}", assetId, e);
        }
    }


    private List<String> excludePollBank(LendRouteV3Bo lendRouteV3Bo) {
        List<String> list = new ArrayList<>();
        if (!StringUtils.isEmpty(lendRouteV3Bo.getExcludePollBank())) {
            list = Stream.of(lendRouteV3Bo.getExcludePollBank().split(","))
                    .map(x -> x.split("-")[0]).collect(Collectors.toList());
        }
        return list;
    }


    private boolean preFilter(LendRouteContextV3 context,
                              FundConfigLendConfig lendConfig,
                              String assetId,
                              Map<String, List<String>> logMap,
                              List<String> productCds,
                              Pair<Boolean, List<String>> filteredAndSupportAssetIds) {
        if (!isHasLendRule(context, lendConfig, assetId, logMap)) {
            return false;
        }
        if (!isFitProductCd(context, lendConfig, assetId, logMap, productCds)) {
            return false;
        }
        if (!isFitChannel(context, lendConfig, assetId, logMap)) {
            return false;
        }
        if (!isHasSparkingStrategyKey(context, lendConfig, assetId, logMap)) {
            // 临时日志，稳定后可以移除
            LELog.warn(log, null, () -> "资金配置中心SparkingStrategyKey设置错误 : " + assetId);
            return false;
        }
        if (!isExcluded(context, assetId, logMap)) {
            return false;
        }
        if (!isCanLendAmountLimit(context, lendConfig, assetId, logMap)) {
            return false;
        }
        if (!isCouponSupport(context, lendConfig, assetId, logMap)) {
            return false;
        }
        if (isLendTypeForPreLoan(context)) {
            if (openAccSupported(context, lendConfig, assetId, logMap, "预借款")) {
                return false;
            }
            if (protocolPaymentSupportedByDocking(context, lendConfig, assetId, logMap, "预借款")) {
                return false;
            }
        }

        Optional<BizTypeTagCode> openAcctTagCode = LeBizTypeTagUtils.intersectionAny(context.getLendRouteBoV3().getBizTypeTagCodeSet(), LeBizTypeTagUtils.NO_SUPPORT_OPEN_ACCT_TAG);
        if (openAcctTagCode.isPresent()) {
            if (openAccSupported(context, lendConfig, assetId, logMap, openAcctTagCode.get().getCaption())) {
                return false;
            }
        }

        Optional<BizTypeTagCode> protocolPaymentSupportedTagCode = LeBizTypeTagUtils.intersectionAny(context.getLendRouteBoV3().getBizTypeTagCodeSet(), LeBizTypeTagUtils.PROTOCOL_PAYMENT_SUPPORTED_TAG);
        if (protocolPaymentSupportedTagCode.isPresent()) {
            if (protocolPaymentSupportedByDocking(context, lendConfig, assetId, logMap, protocolPaymentSupportedTagCode.get().getCaption())) {
                return false;
            }
        }

        // 轮询时过滤
        if (StringUtils.equals(context.getLendRouteBoV3().getLendRouteWay().name(), LendRouteWayEnum.POLL.name())) {
            // 是否支持轮询
            if (!isSupportPoll(context, excludePollBank(context.getLendRouteBoV3()), assetId, lendConfig, logMap)) {
                return false;
            }
            // REQ-34839 息费明细改造：支持路由的资金列表白名单过滤（该列表为空则不过滤，降级同现状）
            if (!isInRoutableFundWhitelist(context, assetId, logMap)) {
                return false;
            }
        }

        // 资金包支持权益过滤
        if (!isNeedEquity(context, assetId, lendConfig, logMap)) {
            return false;
        }

        // 特殊过滤
        if (BooleanUtils.isTrue(filteredAndSupportAssetIds.getKey())) {
            List<String> supportAssetIds = filteredAndSupportAssetIds.getValue();
            if (CollectionUtils.isEmpty(supportAssetIds) || !supportAssetIds.contains(assetId)) {
                recordLog(logMap, "特殊过滤", assetId + "-" + context.getLendRouteBoV3().getLendSource()
                        + "渠道特殊过滤，仅支持资金包：" + String.join(",", supportAssetIds));
                return false;
            }
        }

        return isFuse(context, assetId, logMap);
    }

    private boolean isLendTypeForPreLoan(LendRouteContextV3 context) {
        String lendType = context.getLendRouteBoV3().getLendType();
        return LendTypeCode.PRELOAN.name().equals(lendType);
    }

    private boolean protocolPaymentSupportedByDocking(LendRouteContextV3 context, FundConfigLendConfig lendConfig, String assetId, Map<String, List<String>> logMap, String descLabel) {
        boolean needProtocolPayment = Boolean.TRUE.equals(lendConfig.getFundBasicConfigModule().getProtocolPaymentConfig());
        if (needProtocolPayment) {
            recordLog(logMap, "lendConfig设置", assetId + "资方要求协议支付「" + descLabel + "」");
            trackingADRecord(context, assetId, "protocolPaymentConfig", String.valueOf(lendConfig.getFundBasicConfigModule().getProtocolPaymentConfig()), descLabel, null, null);
        }
        return needProtocolPayment;
    }

    private boolean openAccSupported(LendRouteContextV3 context, FundConfigLendConfig lendConfig, String assetId, Map<String, List<String>> logMap, String descLabel) {
        List<String> productList = Lists.newArrayList();
        try {
            productList = JSON.parseArray(lendConfig.getCustomerPartModule().getSpecialProductFlow(), String.class);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("资金配置中心配置项解析失败，业务可能异常", lendConfig.getCustomerPartModule().getSpecialProductFlow()));
        }
        if (CollectionUtils.isEmpty(productList)) {
            return false;
        }
        if (productList.contains("openAcct")) {
            recordLog(logMap, "lendConfig设置", assetId + "支持特殊产品流程：" + descLabel + " - " + lendConfig.getCustomerPartModule().getSpecialProductFlow());
            trackingADRecord(context, assetId, "specialProductFlow-openAcct", JSON.toJSONString(productList), descLabel, null, null);
            return true;
        }
        return false;
    }

    private boolean isFitChannel(LendRouteContextV3 context, FundConfigLendConfig lendConfig, String assetId, Map<String, List<String>> logMap) {
        List<String> supportChannels = lendConfig.getFundBasicConfigModule().getSupportChannels();
        if (CollectionUtils.isEmpty(supportChannels)) {
            recordLog(logMap, "lendConfig设置", assetId + "支持渠道配置不存在");
            trackingADRecord(context, assetId, "supportChannels", null, null, null, null);
            return false;
        }
        if (!checkSupportChannel(context, supportChannels)) {
            recordLog(logMap, "lendConfig设置", assetId + "支持渠道：" + supportChannels);
            trackingADRecord(context, assetId, "supportChannels", JSON.toJSONString(supportChannels), context.getLendRouteBoV3().getLendSource(), null, null);
            return false;
        }
        return true;
    }


        /**
     * 检查当前上下文中的渠道是否在支持的渠道列表中
     *
     * @param context 贷款路由上下文对象，包含贷款来源信息
     * @param supportChannels 支持的渠道列表
     * @return 如果当前渠道在支持列表中返回true，否则返回false
     */
     public boolean checkSupportChannel(LendRouteContextV3 context, List<String> supportChannels){
        // 首先直接匹配渠道编码
        if(supportChannels.contains(context.getLendRouteBoV3().getLendSource())){
            return true;
        }

        // 开关打开才会用channel在匹配一次，防止出现历史数据多别名对应一个channel:如HNB，APP，STAGESTOR都是HNB
        if (1 == lcConfigs.getLendSupportChannelSwitch()) {
            // 如果直接匹配失败，则通过渠道服务获取渠道名称进行匹配
            return supportChannels.stream().anyMatch(channel ->
                    LendSourceService.getChannel(channel).equalsIgnoreCase(LendSourceService.getChannel(context.getLendRouteBoV3().getLendSource())));
        }
        return false;

    }


    private boolean isFitProductCd(LendRouteContextV3 context,
                                   FundConfigLendConfig lendConfig,
                                   String assetId,
                                   Map<String, List<String>> logMap,
                                   List<String> productCds) {
        if (StringUtils.isEmpty(lendConfig.getFundBasicConfigModule().getFinancialProducts())) {
            recordLog(logMap, "金融产品不支持", assetId + "支持的金融产品类型为空！");
            trackingADRecord(context, assetId, "financialProducts", null, null, null, null);
            return false;
        }
        try {
            JSONArray jsonArray = (JSONArray) JSON.parse(lendConfig.getFundBasicConfigModule().getFinancialProducts());
            String logJsonArray = jsonArray.toJSONString();
            jsonArray.retainAll(productCds);
            boolean flag = jsonArray.isEmpty();
            if (flag) {
                recordLog(logMap, "金融产品不支持", assetId + "支持的金融产品为:" + lendConfig.getFundBasicConfigModule().getFinancialProducts());
                trackingADRecord(context, assetId, "financialProducts", logJsonArray, JSON.toJSONString(productCds), null, null);
            }
            return !flag;
        } catch (Exception e) {
            recordLog(logMap, "金融产品不支持", assetId + "支持的金融产品无法解析！value:" + lendConfig.getFundBasicConfigModule().getFinancialProducts());
            return false;
        }
    }

    /**
     * 服务端埋点记录
     * 主要用于记录和资金配置中心相关的筛选阶段的数据
     *
     * @param context    借贷路由上下文，包含借贷流程中的必要信息
     * @param assetId    资产ID，用于标识特定的资产
     * @param fieldName  字段名称，用于指定需要跟踪的字段
     * @param fieldValue 字段值，字段的具体数值
     * @param userValue1 用户自定义值1，用于跟踪消息的自定义信息
     * @param userValue2 用户自定义值2，另一个自定义信息字段
     */
    public void trackingADRecord(LendRouteContextV3 context, String assetId, String fieldName, String fieldValue,
                                 String userValue1, String userValue2, Object custDataParam) {
        try {
            // 获取用户ID和申请业务序列号
            String uid = context.getLendRouteBoV3().getUid();
            String applyBizSerial = context.getLendRouteBoV3().getLendApplyBizSerial();
            String custData = "";
            if (Objects.nonNull(custDataParam)) {
                Map<String, Object> custDataParams = Maps.newHashMap();
                custDataParams.put(fieldName, custDataParam);
                custData = JSON.toJSONString(custDataParams);
            }
            // 构建跟踪消息
            TrackingMessage trackingMessage =
                    trackingProducer.buildTracking(context, assetId, fieldName, fieldValue, userValue1, userValue2, uid,
                            applyBizSerial, TrackingEventCode.TRADE_SERVER_PREFUNDADFILTER,
                            LeBizActionCode.TRADE_LEND_TRAIL_BANK_FILTER.getBizActionCode(), custData);

            // 计算跟踪消息
            trackingProducer.calc(trackingMessage);
        } catch (Exception e) {
            // 日志记录异常
            LELog.warn(log, e, () -> "trackingADRecord error");
        }
    }


    private boolean isHasLendRule(LendRouteContextV3 context,
                                  FundConfigLendConfig lendConfig,
                                  String assetId,
                                  Map<String, List<String>> logMap) {
        boolean flag = ObjectUtils.isEmpty(lendConfig);
        if (flag) {
            context.getFundInfoV3().getWithOutLendRules().add(assetId);
            recordLog(logMap, "lendConfig设置", assetId + "设置为空");
            trackingADRecord(context, assetId, "lendConfig", "lendConfig-all", null, null, null);
        }
        return !flag;
    }

    private boolean isHasSparkingStrategyKey(LendRouteContextV3 context,
                                             FundConfigLendConfig lendConfig,
                                             String assetId,
                                             Map<String, List<String>> logMap) {
        String strategyKey = Optional.ofNullable(lendConfig)
                .flatMap(r -> Optional.ofNullable(r.getLendSparklingModule()))
                .flatMap(s -> Optional.ofNullable(s.getSparkingStrategyKey()))
                .orElse(null);

        boolean v = StringUtils.isEmpty(strategyKey);
        if (v) {
            context.getFundInfoV3().getWithOutStrategies().add(assetId);
            recordLog(logMap, "SparkingStrategyKey设置", assetId + "设置为空");
            trackingADRecord(context, assetId, "sparkingStrategy-sparkingStrategyKey", null, null, null, null);
        }
        return !v;

    }

    /**
     * 借款金额是否符合资方金额颗粒度要求
     *
     * @param context       借贷路由上下文，包含借贷流程中的必要信息
     * @param lendConfig    资金配置信息
     * @param bankAsset     银行资产信息
     * @param logMap        日志记录Map
     * @return 是否符合金额颗粒度要求
     */
    private boolean isCanLendAmountLimit(LendRouteContextV3 context,
                                         FundConfigLendConfig lendConfig,
                                         String bankAsset,
                                         Map<String, List<String>> logMap) {
        if (ObjectUtils.isEmpty(context.getLendRouteBoV3().getLendAmount())) {
            return true;
        }
        String progressiveUnit = lendConfig.getFundBasicConfigModule().getProgressiveUnit();
        Map<String, Integer> unitMap = configs.getLendAmountUnitMap();
        Integer unit = unitMap.get(progressiveUnit);
        if (ObjectUtils.isEmpty(unit)) {
            recordLog(logMap, "金额颗粒度", bankAsset + "设置为空");
            trackingADRecord(context, bankAsset, "progressiveUnit", progressiveUnit, JSON.toJSONString(unitMap), null, null);
            return false;
        }
        boolean flag = context.getLendRouteBoV3().getLendAmount() % unit == 0;
        if (!flag) {
            recordLog(logMap, "金额颗粒度", bankAsset + ":" + progressiveUnit);
            trackingADRecord(context, bankAsset, "progressiveUnit", progressiveUnit, JSON.toJSONString(unitMap), String.valueOf(context.getLendRouteBoV3().getLendAmount()), null);
        }
        return flag;
    }


    /**
     * REQ-34839 息费明细改造：放款轮询支持路由的资金列表（大列表）白名单过滤。
     *
     * <p>受 LE 统一开关 {@link LEFunSwitchCode#ROUTABLE_FUND_WHITELIST_GRAY} 按 uid 灰度控制：未命中灰度直接放行（不过滤）。
     * <p>命中灰度后，仅当借款确认传入支持路由的资金列表（{@code allowPollAssetIds} 非空 = 支持路由的资金列表 ∪ {ZYB}）时生效：
     * 仅保留 {@code assetId ∈ allowPollAssetIds} 的资金包；不在白名单中的资金包被排除。
     * 白名单为空（旧客户端/历史进件）则不过滤，轮询行为同现状（降级），避免误排除可放款资方。
     *
     * <p>注意：入参为 bank-assetId（来源 {@code processAfterTc}，即 {@code FundInfoV3#assetIdWithBankAssetIdDict} 的 value），
     * 而白名单 {@code allowPollAssetIds} 存的是纯 assetId，故先借助该映射把 bank-assetId 反查为 assetId 再比对，
     * 避免口径不一致导致全部误排除。
     */
    private boolean isInRoutableFundWhitelist(LendRouteContextV3 context, String bankAssetId, Map<String, List<String>> logMap) {
        // REQ-34839 息费明细改造：白名单过滤受 LE 统一开关灰度控制，未命中灰度则不过滤（降级同现状）
        if (!LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.ROUTABLE_FUND_WHITELIST_GRAY,
                context.getLendRouteBoV3().getUid(), configs.getFunGraySwitchNew())) {
            return true;
        }
        List<String> allowPollAssetIds = context.getLendRouteBoV3().getAllowPollAssetIds();
        if (CollectionUtils.isEmpty(allowPollAssetIds)) {
            return true;
        }
        // 入参 bank-assetId 与白名单的纯 assetId 口径不一致，借助路由上下文映射反查 assetId 再比对
        String assetId = resolveAssetIdByBankAssetId(context, bankAssetId);
        if (StringUtils.isBlank(assetId) || !allowPollAssetIds.contains(assetId)) {
            recordLog(logMap, "轮询过滤", bankAssetId + "-不在支持路由的资金列表白名单中");
            trackingADRecord(context, bankAssetId, "routableFundWhitelist", JSON.toJSONString(allowPollAssetIds), assetId, null, null);
            return false;
        }
        return true;
    }

    /**
     * 借助路由上下文的 assetId→bank-assetId 映射（{@code FundInfoV3#assetIdWithBankAssetIdDict}），
     * 把入参 bank-assetId 反查为纯 assetId。
     *
     * <p>{@code processAfterTc} 的元素均取自该映射的 value，故正常必能命中；映射缺失或反查不到时返回 null
     * （由调用方按"不在白名单"处理）。
     */
    private String resolveAssetIdByBankAssetId(LendRouteContextV3 context, String bankAssetId) {
        Map<String, String> assetIdWithBankAssetIdDict = context.getFundInfoV3().getAssetIdWithBankAssetIdDict();
        if (MapUtils.isEmpty(assetIdWithBankAssetIdDict) || StringUtils.isBlank(bankAssetId)) {
            return null;
        }
        return assetIdWithBankAssetIdDict.entrySet().stream()
                .filter(entry -> bankAssetId.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    private boolean isSupportPoll(LendRouteContextV3 context,
                                  List<String> excludeBanks,
                                  String bankAsset, FundConfigLendConfig lendConfig,
                                  Map<String, List<String>> frontAdmissionLogMap) {
        if (!CollectionUtils.isEmpty(excludeBanks)) {
            if (excludeBanks.contains(bankAsset.split("-")[0])) {
                recordLog(frontAdmissionLogMap, "轮询过滤", bankAsset + "-" + "轮询过排除");
                return false;
            }

        }
        if (!lendConfig.getFundBasicConfigModule().getSupportPolling()) {
            recordLog(frontAdmissionLogMap, "轮询过滤", bankAsset + "-" + "不支持轮询");
            trackingADRecord(context, bankAsset, "supportPolling", String.valueOf(lendConfig.getFundBasicConfigModule().getSupportPolling()), null, null, null);
            return false;
        }
        return true;
    }


    private boolean isCouponSupport(LendRouteContextV3 context, FundConfigLendConfig lendConfig, String assetId,
                                    Map<String, List<String>> logMap) {
        if (LendRouteWayEnum.POLL != context.getLendRouteBoV3().getLendRouteWay()) {
            return true;
        }
        //如果没有用券
        String couponType = lendRouteInputKeyV3Service.getUseCouponType(context);

        if (StringUtils.isEmpty(couponType)) {
            return true;
        }

        // 优惠券类型如果是最新的息费优惠券、利率优惠券、利息减免券，校验通过
        if (StringUtils.equals(CouponTypeEnum.YHQ_INTEREST.name(), couponType)
                || StringUtils.equals(CouponTypeEnum.YHQ_FEERATE.name(), couponType)
                || StringUtils.equals(CouponTypeEnum.INTEREST_DISCOUNT_COUPON.name(), couponType)) {
            return true;
        }
        String supportCoupons = lendConfig.getCouponConfigModule().getCouponType();
        //如果当前资方什么券都不支持
        if (StringUtils.isEmpty(supportCoupons)) {
            recordLog(logMap, "优惠券过滤", assetId + "-" + "优惠券配置为空");
            trackingADRecord(context, assetId, "couponType", supportCoupons, null, null, null);
            return false;
        }
        String[] couponTypes = supportCoupons.split(",");
        if (!Arrays.asList(couponTypes).contains(couponType)) {
            recordLog(logMap, "优惠券过滤", assetId + "-" + "不支持优惠券类型" + couponType);
            trackingADRecord(context, assetId, "couponType", supportCoupons, couponType, null, null);
            return false;
        }
        return true;
    }

    /**
     * 使用权益时判断资方是否支持权益
     *
     * @return 如果使用权益且资方不支持，返回false | 否则返回true
     */
    private boolean isNeedEquity(LendRouteContextV3 context, String assetId, FundConfigLendConfig lendConfig, Map<String, List<String>> logMap) {
        if (context.getLendRouteBoV3().isHasUsedEquity()) {
            boolean supportBenefits = lendConfig != null && BooleanUtils.isTrue(lendConfig.getLendSparklingModule().getSupportBenefits());
            if (!supportBenefits) {
                recordLog(logMap, "权益过滤", assetId + "-" + "不支持权益");
                trackingADRecord(context, assetId, "supportBenefits", String.valueOf(false), "hasUsedEquity", null, null);
            }
            return supportBenefits;
        }
        return true;
    }

    private boolean isFuse(LendRouteContextV3 context, String bankAsset, Map<String, List<String>> logMap) {
        if (MapUtils.isEmpty(context.getFundInfoV3().getFuseMap())) {
            logger.warn(ErrorRspCode.GET_FUND_FUSE_EMPTY_ERROR.getMsg());
            //忽略过滤效果
            return true;
        }
        boolean isFuse = context.getFundInfoV3().getFuseMap().get(bankAsset);
        if (ObjectUtils.isEmpty(isFuse)) {
            logger.warn("{}-{}", bankAsset, ErrorRspCode.GET_FUND_FUSE_ASSET_NOT_EXISTS.getMsg());
            //忽略过滤效果
            return true;
        }
        if (isFuse) {
            recordLog(logMap, "熔断过滤", bankAsset + "-" + "熔断取值为 false");
        }
        return !isFuse;
    }


    private boolean isExcluded(LendRouteContextV3 context, String assetId, Map<String, List<String>> logMap) {
        List<String> excludeList = context.getLendRouteBoV3().getExcludeBanks();
        //special
        String bank = null;
        try {
            if (assetId.contains("-")) {
                bank = assetId.split("-")[0];
            } else {
                bank = context.getFundInfoV3().getAssetIdWithBankDict().get(assetId);
            }
        } catch (Exception e) {
            logger.error("isExcluded trans assetId error ", e);
        }
        boolean flag = CollectionUtils.isEmpty(excludeList) || !excludeList.contains(bank);
        if (!flag) {
            recordLog(logMap, "前置排除过滤(全部过滤)", assetId);
        }
        return flag;
    }

    private void recordLog(Map<String, List<String>> logMap, String key, String value) {
        if (ObjectUtils.isEmpty(logMap.get(key))) {
            List<String> list = Lists.newArrayList();
            logMap.put(key, list);
        }
        logMap.get(key).add(value);
    }

    /**
     * 是否需要过滤及需要过滤时支持的资金包列表
     * @param context       路由上下文
     * @return  key:是否需要过滤，value:需要过滤时支持的资金包
     */
    private Pair<Boolean, List<String>> filterAndSupportAssetIds(LendRouteContextV3 context) {
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        // 1. 判断过滤灰度
        if (!LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.NEW_APPLY_USER_FILTER_GRAY, lendRouteBoV3.getUid(), configs.getFunGraySwitchNew())) {
            // 灰度外直接返回不过滤
            return Pair.of(false, null);
        }
        // 2. 获取过滤配置
        NewApplyUserFilterConfig newApplyUserFilterConfig = configs.getNewApplyUserFilterConfig();
        if (newApplyUserFilterConfig == null
                || CollectionUtils.isEmpty(newApplyUserFilterConfig.getLendSourcesToFilter())
                || StringUtils.isBlank(newApplyUserFilterConfig.getFeatureCode())) {
            // 需要过滤的渠道或特征为空时，不过滤
            return Pair.of(false, null);
        }
        // 3. 判断需要过滤的渠道
        if (!CollectionUtils.contains(newApplyUserFilterConfig.getLendSourcesToFilter().iterator(), lendRouteBoV3.getLendSource())) {
            // 未在需要过滤的渠道，返回不过滤
            return Pair.of(false, null);
        }
        // 4. 判断特征是否命中
        Object value = featureQueryServiceDelegator.getFeatureValue(lendRouteBoV3.getUid(), newApplyUserFilterConfig.getFeatureCode());
        if (value == null || !StringUtils.equals("1", String.valueOf(value))) {
            // 未命中特征，返回不过滤
            return Pair.of(false, null);
        }
        // 返回需要过滤
        return Pair.of(true, newApplyUserFilterConfig.getSupportAssetIds());
    }

    /**
     * 异常日志打印
     *
     * @param context 上下文
     */
    private void warnLog(LendRouteContextV3 context) {
        if (org.apache.commons.lang3.StringUtils.equals(LendRouteWayEnum.POLL.name(), context.getLendRouteBoV3().getLendRouteWay().name())) {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AD_V3_POLL, ErrorRspCode.PRE_ADMISSION_EMPTY.getMsg(), context);
        } else {
            logWarn(LendRouteV3Constants.LOG_MONITOR_AD_V3, ErrorRspCode.PRE_ADMISSION_EMPTY.getMsg(), context);
        }
    }

}
