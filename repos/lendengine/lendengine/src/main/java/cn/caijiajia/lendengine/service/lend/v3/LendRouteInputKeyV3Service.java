package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.LendSparklingModule;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.card.common.resp.CardVo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.coupon.common.domain.vo.CouponVo;
import cn.caijiajia.coupon.feignclient.CouponFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.fundwall.common.bo.FundAssetIdBo;
import cn.caijiajia.fundwall.common.bo.HeavyLoanTimeMedianBo;
import cn.caijiajia.fundwall.common.req.QueryAssetConfigReq;
import cn.caijiajia.fundwall.feignclient.FundWallFeignClient;
import cn.caijiajia.lendengine.bo.BankParamBo;
import cn.caijiajia.lendengine.bo.LightAllBankParamBo;
import cn.caijiajia.lendengine.bo.RepayCardChannelBo;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.RepayCardChannelReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.InputKeysService;
import cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendHoldConfigService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.light.LightLendParamService;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteConstants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v4.bizflow.constants.LendRouteBizFlowFactEnum;
import cn.caijiajia.lendengine.service.lend.v4.service.passmodel.PassModelCacheService;
import cn.caijiajia.lendengine.service.route.ICreditSparklingService;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.*;
import static cn.caijiajia.lendengine.lendapply.util.LeBizUtils.concatBizTypeTagCodeSet;
import static cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService.LAST_1H_TOTAL_SUFFIX;
import static cn.caijiajia.lendengine.lendcommonservice.service.input.TcInputMySqlSalveService.TOTAL_SUFFIX;

/**
 * 路由输入项构建服务
 * 用来根据路由的不同阶段，构建不同的输入项
 *
 * @author 付晓飞
 * @date 2024/4/9 10:22 上午
 */
@Slf4j
@Service
public class LendRouteInputKeyV3Service implements InitializingBean {

    @Autowired
    private CouponFeignClient couponFeignClient;

    @Autowired
    private CardFeignClient cardFeignClient;

    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;

    @Autowired
    LendengineFunctions functions;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private EquityService equityService;

    /**
     * 准入阶段的输入项的获取方法集合
     */
    @Getter
    private Map<String, Function<LendRouteContextV3, Object>> admissionInput;

    /**
     * 准入阶段的输入项的获取方法集合（断直连）
     */
    @Getter
    private Map<String, Function<LendRouteContextV3, Object>> admissionCutLineInput;

    /**
     * 策略阶段的输入项的获取方法集合
     */
    @Getter
    private Map<String, Function<LendRouteContextV3, Object>> strategyInput;

    /**
     * 轻资产路由的输入项的获取方法集合
     */
    @Getter
    private Map<String, Function<LightLendRouteContext, Object>> lightRouteInput;

    /**
     * 轻资产路由排序阶段的输入项的获取方法集合
     */
    @Getter
    private Map<String, Function<LightLendRouteContext, Object>> lightRouteSortInput;

    /**
     * 轻资产路由前筛阶段的输入项的获取方法集合
     */
    @Getter
    private Map<String, Function<LightLendRouteContext, Object>> lightRoutePreFilterInput;

    /**
     * 轻资产路由对客话术输入项的获取方法集合
     */
    @Getter
    private Map<String, Function<LightLendRouteContext, Object>> lightRouteVtInput;

    @Autowired
    private InputKeysService inputKeysService;

    @Autowired
    TcInputMySqlSalveService tcInputMySqlSalveService;

    @Autowired
    @Qualifier("asyncLogThreadPoolTaskExecutor")
    ThreadPoolTaskExecutor executor;

    @Autowired
    Configs configs;

    @Autowired
    private LcConfigs lcConfigs;

    @Autowired
    private ICreditSparklingService creditSparklingService;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    @Autowired
    private ILendHoldConfigService lendHoldConfigService;

    @Autowired
    private FundWallFeignClient fundWallFeignClient;

    @Autowired
    private AssetFeatureHubService assetFeatureHubService;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private PassModelCacheService passModelCacheService;

    @Autowired
    private LightLendParamService lightLendParamService;


    private static String ERR_DEFAULT_VALUE = "D#999";


    @Override
    public void afterPropertiesSet() {
        admissionInput = Maps.newHashMap();
        admissionCutLineInput = Maps.newHashMap();
        strategyInput = Maps.newHashMap();
        lightRouteInput = Maps.newHashMap();
        lightRouteSortInput = Maps.newHashMap();
        lightRoutePreFilterInput = Maps.newHashMap();
        lightRouteVtInput = Maps.newHashMap();
        // 填充各个阶段的所有输入项的获取方法
        admissionInput.put(InputKey.METHOD_TYPE_FUSE, this::getFundFuseInfo);
        admissionInput.put(InputKey.METHOD_TYPE_CARD, this::getCardInfo);
        admissionInput.put(InputKey.METHOD_TYPE_REPAY, this::getRepayCardNo);
        admissionInput.put(InputKey.TC_VALUES, this::getTcValues);
        admissionInput.put(InputKey.METHOD_TYPE_FUSE_INPUT, this::getFundFuseInfoInput);
        // 预借款透传客户协议支付通道
        admissionInput.put(InputKey.REPAY_CARD_NO_SIGN_CHANNELS, this::getRepayCardChannels);
        admissionInput.put(InputKey.HIT_EQUITY_FLAG, this::isHitEquityFlag);
//        admissionInput.put(InputKey.HAS_USED_EQUITY, this::hasUsedEquity);
        admissionInput.put(InputKey.RISK_PRICING, this::getRiskPricing);
        admissionCutLineInput.put(InputKey.CREDIT_SPARKLING_RESULT_INPUT, this::getCreditSparklingResult);

//        strategyInput.put(InputKey.METHOD_TYPE_REPAY, this::getRepayCardNo);
//        strategyInput.put(InputKey.TC_VALUES, this::getTcValues);
        strategyInput.put(InputKey.TC_INFOS, this::getTcInfos);
        strategyInput.put(InputKey.TC_INFOS_NOT_BY_BANK, this::getTcInfoNotByBank);
//        strategyInput.put(InputKey.AI_ROUTE_WAY, this::getRouterWay);
//        strategyInput.put(InputKey.METHOD_TYPE_FUSE_INPUT, this::getFundFuseInfoInput);
        strategyInput.put(InputKey.FUND_SCHEDULE_CONFIGS, this::getFundScheduleConfigs);
        strategyInput.put(InputKey.HEAVY_LEND_INFO, this::getHeavyLendInfo);
        strategyInput.put(InputKey.PASS_MODEL_RESULT_CACHE, this::getPassModelResultCache);

//        lightRouteInput.put(InputKey.SOURCE, this::getSourceLightRoute);
//        lightRouteInput.put(InputKey.UID, this::getUidLightRoute);
//        lightRouteInput.put(InputKey.IV, this::getIV);
//        lightRouteInput.put(InputKey.ALLOW_PRELOAN, this::getAllowPreLoan);

//        lightRouteSortInput.put(InputKey.BANK_NAME_LIST, this::getSortBankList);
//        lightRouteSortInput.put(InputKey.SORT_FUND_SOURCE, this::getSortFundSource);
//        lightRouteSortInput.put(InputKey.REJECT_NO_LIST, this::getRejectNoList);
//        lightRouteSortInput.put(InputKey.REJECT_REASON_LIST, this::getRejectReasonList);
        // 排序策略输入项配置
        lightRouteSortInput.put(InputKey.LIGHT_ROUTE_SORT_INPUT, this::getLightRouteSortInput);
        lightRouteSortInput.put(InputKey.FUND_CONFIGS, this::getFundConfigs);

        // 前筛策略输入项配置
        lightRoutePreFilterInput.put(InputKey.LIGHT_ASSET_CONFIG_INFOS, this::getLightAssetConfigInfos);

//        lightRouteVtInput.put(InputKey.BANK_NAME_LIST, this::getSortBankList);
//        lightRouteVtInput.put(InputKey.REJECT_NO_LIST, this::getRejectNoList);
//        lightRouteVtInput.put(InputKey.REJECT_REASON_LIST, this::getRejectReasonList);
        lightRouteVtInput.put(InputKey.LIGHT_ROUTE_VT_INPUT, this::getLightRouteVtInput);
    }

    public String getUseCouponType(LendRouteContextV3 context) {
        if (!Strings.isNullOrEmpty(context.getLendRouteBoV3().getCouponId())) {
            CouponVo couponDetails = couponFeignClient.getCouponDetails(context.getLendRouteBoV3().getCouponId());
            if (couponDetails != null) {
                return couponDetails.getType();
            }
        }
        return null;
    }

    private Map<String, Object> getRepayCardNo(LendRouteContextV3 context) {
        Map<String, Object> map;
        if (!Strings.isNullOrEmpty(context.getLendRouteBoV3().getRepayCardId())) {
            CardWrapper cardWrapper;
            String uid = context.getLendRouteBoV3().getUid();
            if (GrayUtil.inGray(uid)) {
                cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, context.getLendRouteBoV3().getRepayCardId());
            } else {
                cardWrapper = cardFeignClient.getCard(context.getLendRouteBoV3().getRepayCardId());
            }
            if (cardWrapper != null && cardWrapper.getCard() != null) {
                map = new HashMap<>();
                map.put(InputKey.REPAY_CARD, cardWrapper.getCard().getCardNo());
                return map;
            }
        }
        return null;
    }

    @Deprecated
    private Map<String, Object> getFirstLend(LendRouteContextV3 context) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put(InputKey.FIRST_LEND, functions.isFirstLend(context.getLendRouteBoV3().getUid()));
        return facts;
    }

    private Map<String, Object> getCardInfo(LendRouteContextV3 context) {
        Map<String, Object> facts = null;
        if (!Strings.isNullOrEmpty(context.getLendRouteBoV3().getLendCardId())) {
            CardWrapper cardWrapper;
            String uid = context.getLendRouteBoV3().getUid();
            if (GrayUtil.inGray(uid)) {
                cardWrapper = customerCardFeignClientProxy.getCardByCardId(uid, context.getLendRouteBoV3().getRepayCardId());
            } else {
                cardWrapper = cardFeignClient.getCard(context.getLendRouteBoV3().getRepayCardId());
            }
            if (cardWrapper != null && cardWrapper.getCard() != null) {
                CardVo cardVo = cardWrapper.getCard();
                facts = new HashMap<>();
                facts.put(InputKey.CARD_BANK, cardVo.getBankName());
                facts.put(InputKey.CARD_BIN, cardVo.getCardBin());
            }
        }
        return facts;
    }

    private static Map<String, Object> getAnnualFeeRate(LendRouteContextV3 context) {
        if (context.getLendRouteBoV3().getLendRouteWay().equals(LendRouteWayEnum.POLL)) {
            Map<String, Object> map = Maps.newHashMap();
            map.put(InputKey.ANNUAL_FEE_RATE, context.getLendRouteBoV3().getAnnualFeeRate());
            return map;
        }
        return Maps.newHashMap();
    }


    /**
     * 默认输入项构建
     *
     * @param context 路由上下文
     * @return 输入项集合
     */
    public static Map<String, Object> defaultFacts(LendRouteContextV3 context) {
        Map<String, Object> facts = new HashMap<>();
        facts.put(InputKey.BUSINESS_TYPE, context.getLendRouteBoV3().getBizType());
        facts.put(InputKey.HOUR_OF_DAY, new DateTime().getHourOfDay());
        facts.put(InputKey.LEND_SOURCE, context.getLendRouteBoV3().getLendSource());
        facts.put(InputKey.WEEK_DAY, new DateTime().getDayOfWeek());
        facts.put(InputKey.PRINCIPLE, context.getLendRouteBoV3().getLendAmount());
        facts.put(InputKey.IV, ParameterThreadLocal.getIv());
        facts.put(InputKey.OS, ParameterThreadLocal.getOs());
        facts.put(InputKey.UID, context.getLendRouteBoV3().getUid());
        facts.put(InputKey.LEND_ROUTE_WAY, context.getLendRouteBoV3().getLendRouteWay().name());
        facts.put(InputKey.STAGE, context.getLendRouteBoV3().getStage());
        facts.put(InputKey.EXCLUDED_LEND_BANK, context.getLendRouteBoV3().getExcludePollBank());
        facts.put(InputKey.BANK_FAIL_REASONS, context.getLendRouteBoV3().getBankFailReasons());
        facts.put(InputKey.COUPON_ID, context.getLendRouteBoV3().getCouponId());
        facts.put(InputKey.LEND_TYPE, context.getLendRouteBoV3().getLendType());
        facts.put(InputKey.HAS_USED_EQUITY, context.getLendRouteBoV3().isHasUsedEquity());
        facts.putAll(map);
        facts.put(InputKey.BIZ_TYPE_TAG_CODE_SET, concatBizTypeTagCodeSet(context.getLendRouteBoV3().getBizTypeTagCodeSet()));

        facts.putAll(getAnnualFeeRate(context));
        facts.putAll(convertBusinessType(context));

        return facts;
    }

    /**
     * do not use sub thread
     *
     * @param context context
     * @return map
     */
    public static Map<String, Object> defaultFactsLight(LightLendRouteContext context) {
        Map<String, Object> facts = new HashMap<>();
        facts.put(InputKey.BUSINESS_TYPE, context.getLendRouteReq().getBizType());
        facts.put(InputKey.HOUR_OF_DAY, new DateTime().getHourOfDay());
        facts.put(InputKey.LEND_SOURCE, context.getLendRouteReq().getLendSource());
        facts.put(InputKey.WEEK_DAY, new DateTime().getDayOfWeek());
        facts.put(InputKey.IV, ParameterThreadLocal.getIv() == null ? LightRouteConstants.ERR_DEFAULT_VALUE : ParameterThreadLocal.getIv());
        facts.put(InputKey.OS, ParameterThreadLocal.getOs());
        facts.put(InputKey.UID, context.getLendRouteReq().getUid());
        facts.put(InputKey.SOURCE, context.getLendRouteReq().getLendSource());
        facts.put(InputKey.ALLOW_PRELOAN, context.getLendRouteReq().getAllowPreLoan());
        return facts;
    }

    private Map<String, Boolean> getFundFuseInfo(LendRouteContextV3 context) {
        try {
            Map<String, Boolean> map = inputKeysService.getFusingKeysByAllAssetId(true);
            if (MapUtils.isNotEmpty(map)) {
                context.getFundInfoV3().setFuseMap(map);
            }
            return Maps.newHashMap();
        } catch (Exception e) {
            log.warn(ErrorRspCode.GET_FUND_FUSE_ERROR.getMsg(), e);
            return Maps.newHashMap();
        }
    }

    private Map<String, Boolean> getFundFuseInfoInput(LendRouteContextV3 context) {
        try {
            Map<String, Boolean> map;
            if (MapUtils.isNotEmpty(context.getFundInfoV3().getFuseMap())) {
                map = context.getFundInfoV3().getFuseMap();
            } else {
                map = getFundFuseInfo(context);
            }
            return Optional.ofNullable(map).map(Map::entrySet).orElse(new HashSet<>()).stream()
                    .collect(Collectors.toMap(entry -> Optional.of(entry.getKey())
                            .map(s -> StringUtils.substringAfterLast(s, "-"))
                            .filter(s -> !StringUtils.isEmpty(s))
                            .map(s -> StringUtils.join(s, InputKey.FUSE_SUFFIX))
                            .orElse(StringUtils.join(entry.getValue(), InputKey.FUSE_SUFFIX)), Map.Entry::getValue, (v1, v2) -> v1));
        } catch (Exception e) {
            log.warn(ErrorRspCode.GET_FUND_FUSE_ERROR.getMsg(), e);
            return Maps.newHashMap();
        }

    }

    private Map<String, Integer> getTcValues(LendRouteContextV3 contextV3) {
        return tcInputMySqlSalveService.getTcAssetTotalValue(true);
    }


    private static Map<String, String> convertBusinessType(LendRouteContextV3 context) {
        Map<String, String> paramsMap = Maps.newHashMap();
        // 重资产bizType 就是 productCd, 只有还享花的需要特殊处理
        paramsMap.put(InputKey.PRODUCT_CD, context.getLendRouteBoV3().getBizType());
        if (BizTypeCode.isEnjoyPay(context.getLendRouteBoV3().getBizType()) || BizTypeCode.isFLASH_PAY(context.getLendRouteBoV3().getBizType())
                || BizTypeCode.isFLASH_PAY_EMPLOYEE(context.getLendRouteBoV3().getBizType())) {
            paramsMap.put(InputKey.BUSINESS_TYPE, BusinessTypeEnum.ENJOY_PAY.name());
            paramsMap.put(InputKey.PRODUCT_CD, context.getLendRouteBoV3().getProduct());
        }

        String productCd = context.getLendRouteBoV3().getProductCd();
        if (StringUtils.isNotBlank(productCd)) {
            paramsMap.put(InputKey.PRODUCT_CD, productCd);
        } else {
            LELog.warn(log, null, () -> LogPayLoad.of("丘比特路由未传入productCd，可能存在错误", context.getLendRouteBoV3()));
        }
        return paramsMap;
    }

    private Map<String, Object> getTcInfos(LendRouteContextV3 contextV3) {
        return JSON.parseObject(JSON.toJSONString(tcInputMySqlSalveService.getTcAssetInfoValue(true)));
    }

    private Map<String, String> getTcInfoNotByBank(LendRouteContextV3 contextV3) {
        return tcInputMySqlSalveService.getTcInfoNotByBank(true);
    }

    /**
     * 路由策略默认 RO
     */
    private static final Map<String, String> map = ImmutableMap.of(InputKey.AI_ROUTE_WAY, LendRouteV3Constants.ROUTER_WAY_RO);

    /**
     * 返回路由策略
     *
     * @param contextV3 路由上下文
     * @return 路由策略：RO
     */
    private Map<String, String> getRouterWay(LendRouteContextV3 contextV3) {
        return map;
    }

    /**
     * 无锁获取小贷资信策略结果
     *
     * @param context 上下文
     * @return
     */
    private Object getCreditSparklingResult(LendRouteContextV3 context) {
        return creditSparklingService.getCreditSparklingResult(context.getLendRouteBoV3().getUid(), false, ParameterThreadLocal.getRequestChannel(), true);
    }

    private Object getVtBankList(LightLendRouteContext context) {
        return context.getLightFundInfo().getLightSortSparklingContext() == null ?
                null : context.getLightFundInfo().getLightSortSparklingContext().getBankNameList();
    }

    private Object getSortFundSource(LightLendRouteContext context) {
        return context.getLightFundInfo().getLightSortSparklingContext().getFundSource().name();
    }

    private Object getSortBankList(LightLendRouteContext context) {
        return context.getLightFundInfo().getLightSortSparklingContext() == null ?
                null : context.getLightFundInfo().getLightSortSparklingContext().getBankNameList();
    }

    private Object getRejectReasonList(LightLendRouteContext context) {
        return context.getLightFundInfo().getRejectReasonList();
    }

    /**
     * 获取轻资产排序策略输入项
     *
     * @param context 轻资产路由上下文
     * @return 轻资产排序策略输入项
     */
    private Object getLightRouteSortInput(LightLendRouteContext context) {
        Map<String, Object> lightRouteSortInput = new HashMap<>(4);
        lightRouteSortInput.put(InputKey.BANK_NAME_LIST, this.getSortBankList(context));
        lightRouteSortInput.put(InputKey.SORT_FUND_SOURCE, this.getSortFundSource(context));
        lightRouteSortInput.put(InputKey.REJECT_NO_LIST, this.getRejectNoList(context));
        lightRouteSortInput.put(InputKey.REJECT_REASON_LIST, this.getRejectReasonList(context));
        return lightRouteSortInput;
    }

    /**
     * 获取轻资产排序策略输入项
     *
     * @param context 轻资产路由上下文
     * @return 轻资产排序策略输入项
     */
    private Object getLightRouteVtInput(LightLendRouteContext context) {
        Map<String, Object> lightRouteSortInput = new HashMap<>(4);
        lightRouteSortInput.put(InputKey.BANK_NAME_LIST, this.getVtBankList(context));
        lightRouteSortInput.put(InputKey.REJECT_NO_LIST, this.getRejectNoList(context));
        lightRouteSortInput.put(InputKey.REJECT_REASON_LIST, this.getRejectReasonList(context));
        return lightRouteSortInput;
    }

    /**
     * 获取轻资产前筛策略特征数据
     *
     * @param context 轻资产路由上下文
     * @return 资方配置特征信息
     */
    private Object getLightAssetConfigInfos(LightLendRouteContext context) {
        try {
            // 获取基础资方列表
            List<BankParamBo> baseAssetIds = context.getLightFundInfo().getBaseBanks();

            if (CollectionUtils.isEmpty(baseAssetIds)) {
                log.warn("获取轻资产前筛特征: 基础资方列表为空, 流水-{}", context.getLendRouteReq().getBizSerial());
                return null;
            }
            List<FundAssetIdBo> assetIdList = baseAssetIds.stream().map(bankParamBo ->
                    FundAssetIdBo.builder().fund(bankParamBo.getBank()).assetId(bankParamBo.getAssetId()).build()).collect(Collectors.toList());
            // 调用 FundWallFeignClient.queryLightAssetConfigInfos 接口
            return fundWallFeignClient.queryLightAssetConfigInfos(QueryAssetConfigReq.builder().assetIdList(assetIdList).build());
        } catch (Exception e) {
            log.error("获取轻资产前筛特征异常: 流水-{}, uid-{}",
                    context.getLendRouteReq().getBizSerial(),
                    context.getLendRouteReq().getUid(), e);
            return null;
        }
    }

    /**
     * 获取资方授信信息
     *
     * @param context 路由上下文
     * @return true 表示需要获取资方授信信息, false 表示不需要获取资方授信信息
     */
    private Object getLightCreditInfo(LightLendRouteContext context) {
        // 1.获取需要授信信息的资方
        List<BankParamBo> bankBoList = getBankBoList(context);
        if (CollectionUtils.isEmpty(bankBoList)) {
            return null;
        }
        // 2.获取资方授信信息
        String uid = context.getLendRouteReq().getUid();
        String bizSerial = context.getLendRouteReq().getBizSerial();
        List<LightAllBankParamBo> lightAllCreditInfo = lightLendParamService.queryLightCreditInfo(bankBoList, uid, bizSerial);
        // 3.放入资方授信信息
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put(FACTS_ALL_BANKS_CREDIT_INFO_LIST, lightAllCreditInfo);
        resultMap.put(FACTS_ALL_BANKS_CREDIT_INFO_LIST_STR, JSON.toJSONString(lightAllCreditInfo));
        return resultMap;
    }

    /**
     * 排序节点获取资方信息
     *
     * @param context 路由上下文
     * @return 资方列表
     */
    private List<BankParamBo> getBankBoList(LightLendRouteContext context) {
        List<BankParamBo> baseBanks = context.getLightFundInfo().getBaseBanks();
        if (CollectionUtils.isEmpty(baseBanks) || context.getLightFundInfo() == null) {
            return Lists.newArrayList();
        }

        // 白名单资方场景
        if (context.getLightFundInfo().getWhiteListSparklingResult() != null) {
            List<String> whiteBankList = context.getLightFundInfo().getWhiteListSparklingResult().getBankNameList();
            if (CollectionUtils.isNotEmpty(whiteBankList)) {
                return getBankBoListByAssetIds(baseBanks, whiteBankList);
            }
        }

        return Lists.newArrayList();
    }

    /**
     * 根据资金包列表获取对应的资方列表
     *
     * @param baseBanks 基础资方列表
     * @param assetIds  资金包列表
     * @return 资方列表
     */
    private List<BankParamBo> getBankBoListByAssetIds(List<BankParamBo> baseBanks, List<String> assetIds) {
        List<BankParamBo> result = Lists.newArrayList();
        for (String assetId : assetIds) {
            baseBanks.stream()
                    .filter(bankParamBo -> assetId.equals(bankParamBo.getAssetId()))
                    .findFirst().ifPresent(result::add);
        }
        return result;
    }

    private Object getFundConfigs(LightLendRouteContext context) {
        List<Map<String, Object>> result = new ArrayList<>();
        List<String> nameList = context.getLightFundInfo().getLightSortSparklingContext().getBankNameList();
        for (String assetId : nameList) {
            String bankCode = context.getOriginAvailableAssetIdAndBankMapping().get(assetId).getBankCode();
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bankCode, assetId);
            if (lendConfig == null) {
                continue;
            }
            Map<String, Object> config = new HashMap<>();
            config.put("assetId", assetId);
            config.put("bank", bankCode);

            config.put("cooperationState", lendConfig.getFundBasicConfigModule().getCooperationState());
            config.put("useNewBindCardInterface", lendConfig.getFundBasicConfigModule().getUseNewBindCardInterface());
            config.put("supportPolling", lendConfig.getFundBasicConfigModule().getSupportPolling());
            config.put("multiLendFundDarkPeriod", lendConfig.getDarkPeriodModule().getMultiLendFundDarkPeriod());
            config.put("darkPeriod", lendHoldConfigService.isDarkPeriod(assetId, assetId, lendConfig));
            config.put("supportCards", lendConfig.getCardConfigModule().getSupportCards());
            config.put("cardList", lendConfig.getCardConfigModule().getCardList());
            config.put("creditRules", lendConfig.getCreditBasicConfigModule().getCreditRules());
            config.put("prohibitionPeriod", lendConfig.getCreditBasicConfigModule().getProhibitionPeriod());
            config.put("capitalLendTrial", lendConfig.getFundBasicConfigModule().getCapitalLendTrial());
            config.put("protocolPaymentConfig", lendConfig.getFundBasicConfigModule().getProtocolPaymentConfig());
            config.put("supportChannels", lendConfig.getFundBasicConfigModule().getSupportChannels());
            config.put("periodAmountMapping", lendConfig.getFundBasicConfigModule().getPeriodAmountMapping());
            result.add(config);
        }
        return result;
    }

    private Object getRejectNoList(LightLendRouteContext context) {
        return context.getLightFundInfo().getRejectNoList();
    }

    /**
     * 获取用户是否命中权益客群
     *
     * @param lendRouteContextV3 借款路由上下文
     * @return true 命中权益客群 | false 未命中权益客群
     */
    private Boolean isHitEquityFlag(LendRouteContextV3 lendRouteContextV3) {
        LendRouteV3Bo lendRouteBoV3 = lendRouteContextV3.getLendRouteBoV3();
        return equityService.isHitEquityFlag(lendRouteBoV3.getUid(), lendRouteBoV3.getBizSerial(),
                lendRouteBoV3.getLendSource(), lendRouteBoV3.isSupportEquity());
    }

    /**
     * 获取风控定价
     *
     * @param context 重资产路由上下文
     * @return 风控定价
     */
    private String getRiskPricing(LendRouteContextV3 context) {
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        String lendSourceCode = LendSourceService.transferToAlias(lendRouteBoV3.getLendSource());
        if (lendRouteBoV3.getStage() != null) {
            return loanCorePricingProxyService.safetyFetchRiskPricing(lendRouteBoV3.getUid(),
                    lendRouteBoV3.getProductCd(), lendRouteBoV3.getStage(), lendSourceCode);
        } else {
            return loanCorePricingProxyService.safetyFetchRiskPricingFirstStage(lendRouteBoV3.getUid(),
                    lendRouteBoV3.getProductCd(), lendSourceCode);
        }
    }

    /**
     * 异步并行执行输入项获取方法，获取输入项，返回 map（每个输入项获取会有 10s 超时时间）
     * 可以使用 executorService.invokeAll 批量获取，这样防止每个输入项获取都是 5 s，但最终超时
     *
     * @param context   重资产路由上下文
     * @param functions 输入项获取方法
     * @return 输入项集合
     */
    @SuppressWarnings("unchecked")
    public Map<String, Object> getRouteInputKeys(LendRouteContextV3 context, Map<String, Function<LendRouteContextV3, Object>> functions) {
        Map<String, Object> facts = Maps.newHashMap();
        Map<String, CompletableFuture<Object>> futures = buildInputKeySyncList(context, functions);
        futures.forEach((k, future) -> {
            Object o;
            long start = System.currentTimeMillis();
            try {
                o = future.get(10, TimeUnit.SECONDS);
                if (o == null) {
                    return;
                }
                if (o instanceof Map<?, ?>) {
                    facts.putAll((Map<String, Object>) o);
                } else {
                    facts.put(k, o);
                }
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of("InputKeyV3Service.getRouteInputKeys get error", k));
            } finally {
                // 打印耗时
                log.debug("{\"key\": \"{}\", \"cost\":{}", k, System.currentTimeMillis() - start);
            }
        });
        return facts;
    }

    public Map<String, Object> getLightRouteInputKeys(LightLendRouteContext context, Map<String, Function<LightLendRouteContext, Object>> functions) {
        Map<String, Object> facts = Maps.newHashMap();
        Map<String, CompletableFuture<Object>> futures = buildInputKeySyncList(context, functions);
        futures.forEach((k, future) -> {
            Object o;
            try {
                o = future.get(10, TimeUnit.SECONDS);
                if (o instanceof Map<?, ?>) {
                    facts.putAll((Map<String, Object>) o);
                } else {
                    facts.put(k, o);
                }
            } catch (Exception e) {
                LELog.warn(log, e, () -> LogPayLoad.of("InputKeyV3Service.getRouteInputKeys get error", k));
            }
        });
        return facts;
    }

    private <T> Map<String, CompletableFuture<Object>> buildInputKeySyncList(T context, Map<String, Function<T, Object>> functions) {
        Map<String, CompletableFuture<Object>> results = Maps.newHashMap();
        if (MapUtils.isNotEmpty(functions)) {
            functions.forEach((k, v) -> results.put(k, CompletableFuture.supplyAsync(() -> {
                try {
                    return v.apply(context);
                } catch (Exception e) {
                    log.warn("InputKeyV3Service.getRouteInputKeys {} error", k, e);
                    return Maps.newHashMap();
                }
            }, executor)));
        }
        return results;
    }

    /**
     * 获取还款卡协议支付通道
     *
     * @param context 上下文
     * @return
     */
    private Object getRepayCardChannels(LendRouteContextV3 context) {
        String bizSerial = context.getLendRouteBoV3().getBizSerial();
        String repayCardId = context.getLendRouteBoV3().getRepayCardId();
        if (StringUtils.isEmpty(repayCardId)) {
            return null;
        }
        List<RepayCardChannelBo> repayCardChannelBos;
        try {
            repayCardChannelBos = lendBizCacheProxyService.repayCardChannels(bizSerial,
                    RepayCardChannelReq.builder()
                            .repayCardId(repayCardId)
                            .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE).orElse(null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> "获取还款卡协议支付通道异常,默认上送：D#999");
            return ERR_DEFAULT_VALUE;
        }
        if (CollectionUtils.isEmpty(repayCardChannelBos)) {
            return StringUtils.EMPTY;
        }
        return repayCardChannelBos.stream().map(RepayCardChannelBo::getChannel).collect(Collectors.joining(","));
    }

    /**
     * 获取重资产放款情况
     *
     * @param context 重资产路由上下文
     * @return 当前放款情况
     */
    private Object getHeavyLendInfo(LendRouteContextV3 context) {
        return tcInputMySqlSalveService.getHeavyLendInfo(true);
    }

    /**
     * 获取通过率模型结果缓存结果
     *
     * @param context 重资产路由上下文
     * @return 缓存结果
     */
    private Object getPassModelResultCache(LendRouteContextV3 context) {
        // 1. 获取缓存，校验缓存是否有效
        String passModelCache = passModelCacheService.getPassModelCache(context.getLendRouteBoV3().getUid());
        if (StringUtils.isBlank(passModelCache)) {
            // 缓存结果为空直接返回
            return null;
        }
        // 2. 获取缓存结果并设置缓存使用标识为true
        Map<String, Object> result = new HashMap<>(2);
        result.put(LendRouteBizFlowFactEnum.PASS_MODEL_RESULT.getKey(), passModelCache);
        result.put(LendRouteBizFlowFactEnum.USE_CACHED_PASS_MODEL_RESULT_FLAG.getKey(), true);
        return result;
    }

    /**
     * 获取排期配置信息，只获取通过准入的资方
     * 排序策略使用
     */
    private Object getFundScheduleConfigs(LendRouteContextV3 context) {
        Map<String, Map<String, Object>> scheduleConfigs = lcConfigs.getFundScheduleConfigs();
        if (scheduleConfigs == null || scheduleConfigs.isEmpty()) {
            return null;
        }
        List<String> afterAdmissionFunds = context.getFundInfoV3().getProcessAfterAdmission();
        List<Map<String, Object>> result = new ArrayList<>(afterAdmissionFunds.size());
        final Map<String, String> assetIdDict = context.getFundInfoV3().getAssetIdWithBankAssetIdDict();
        final Map<String, String> bankDict = context.getFundInfoV3().getAssetIdWithBankDict();
        final Map<String, Integer> tcValues = tcInputMySqlSalveService.getTcAssetTotalValue(true);
        List<String> assetIds = new ArrayList<>(afterAdmissionFunds.size());
        scheduleConfigs.forEach((k, v) -> {
            if (afterAdmissionFunds.contains(assetIdDict.get(k))) {
                Map<String, Object> map = new HashMap<>();
                map.put("assetId", k);
                map.put(TOTAL_SUFFIX, tcValues.get(k));
                map.put(LAST_1H_TOTAL_SUFFIX, tcValues.get(tcInputMySqlSalveService.assetIdConcat(k, LAST_1H_TOTAL_SUFFIX)));
                map.put("scheduleLimit", context.getFundInfoV3().getTcWeNaAssetMap().get(assetIdDict.get(k)));
                final String bank = bankDict.get(k);
                map.put("bank", bank);
                map.put("preLoanTag", context.getLendRouteBoV3().getPreLoanTag());
                FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, k);
                FundConfigBasicConfig basicConfig = fundConfigService.getBasicConfig(bank, k);
                buildFundConfigInput(basicConfig, lendConfig, k, bank, map);
                map.putAll(v);
                assetIds.add(k);
                result.add(map);
            }
        });
        final Set<String> set = getAllHoldAssetIds();
        Map<String, Map<String, Object>> featureHubMap = assetFeatureHubService.getFeatureHub(context.getLendRouteBoV3().getUid());
        result.forEach(item -> {
            String assetId = (String) item.get("assetId");
            item.put("hold", set.contains(assetId));
            try {
                if (featureHubMap != null && featureHubMap.containsKey(assetId)) {
                    item.putAll(featureHubMap.get(assetId));
                }
            } catch (Exception ex) {
                LELog.warn(log, ex, () -> "获取资金放款标签异常");
            }
        });
        // 20241119重资产资方时效特征需求
        loaTimeMedian(context, result);
        return JSON.parseArray(JSON.toJSONString(result));
    }

    /**
     * 加载放款时效中位数信息
     * 该方法用于获取并设置给定列表中每个资产的放款时效中位数
     * 它首先检查是否应该根据灰度策略获取这些数据，然后查询放款时效中位数，
     * 并将其对应地添加到结果列表中的每个资产项中
     *
     * @param context LendRouteContextV3上下文对象，包含借贷路由的相关信息
     * @param result  包含资产信息的列表，该方法将放款时效中位数添加到这个列表中
     */
    private void loaTimeMedian(LendRouteContextV3 context, List<Map<String, Object>> result) {
        try {
            // 获取用户ID
            String uid = context.getLendRouteBoV3().getUid();
            // 如果线程本地存储中没有UID，设置UID
            if (StringUtils.isBlank(ParameterThreadLocal.getUid())) {
                ParameterThreadLocal.setUid(uid);
            }
            // 查询放款时效中位数信息
            List<HeavyLoanTimeMedianBo> loanTimeMedianBos = fundWallFeignClient.query();
            // 如果查询结果为空，直接返回
            if (CollectionUtils.isEmpty(loanTimeMedianBos)) {
                return;
            }
            // 遍历结果列表，为每个资产添加放款时效中位数信息
            result.forEach(item -> {
                String assetId = String.valueOf(item.get("assetId"));
                HeavyLoanTimeMedianBo medianBo = loanTimeMedianBos.stream()
                        .filter(it -> assetId.equals(it.getAssetId())).findFirst().orElse(null);
                // 如果没有找到对应的放款时效中位数信息，跳过当前资产
                if (null == medianBo || StringUtils.isEmpty(medianBo.getLoaTimeMedian())) {
                    return;
                }
                // 将放款时效中位数信息添加到资产项中
                item.put("loaTimeMedian", Double.parseDouble(medianBo.getLoaTimeMedian()));
            });
        } catch (Exception e) {
            // 记录获取放款时效中位数信息时的异常
            LELog.warn(log, e, () -> "获取资方放款时效，重资产交易理由传参异常");
        }
    }

    /**
     * 构建资金配置输入参数。
     * 根据借款规则和账务规则，为特定资金包配置资金输入参数。
     *
     * @param lendConfig 借款规则，用于获取相关的配置信息。
     * @param assetId    资产ID，指定资金配置的资产。
     * @param bank       银行标识，指定资金配置的银行。
     * @param map        用于存储资金配置输入参数的映射表。
     */
    private void buildFundConfigInput(FundConfigBasicConfig basicConfig, FundConfigLendConfig lendConfig,
                                      String assetId, String bank, Map<String, Object> map) {
        if (lendConfig == null || basicConfig == null) {
            return;
        }
        map.put("darkPeriod", lendHoldConfigService.isDarkPeriod(bank, assetId, lendConfig));
        map.put("guaranteeCompany", basicConfig.getPartnerBasicConfigModule().getGuaranteeCompany());
        map.put("marginRate", basicConfig.getCommercialConditionModule().getMarginRate());
        List<PeriodAmountMapping> mapping = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping();
        if (CollectionUtils.isNotEmpty(mapping) && mapping.get(0) != null) {
            PeriodAmountMapping amountMapping = mapping.get(0);
            map.put("minInterestRate", amountMapping.getMinInterestRate());
            map.put("maxInterestRate", amountMapping.getMaxInterestRate());
            map.put("comprehensiveCapitalCost", amountMapping.getComprehensiveCapitalCost());
        }
        if (lendConfig.getFundBasicConfigModule() != null) {
            FundBasicConfigModule fundBasicConfigModule = lendConfig.getFundBasicConfigModule();
            map.put("paymentSignChannel", fundBasicConfigModule.getPaymentSignChannel());
            // 提前结清收费挡板
            map.put("defaultFeeRule", fundBasicConfigModule.getDefaultFeeRule());
            // 资金包是否有AMC费用
            map.put("containAMCFee", BooleanUtils.isTrue(fundBasicConfigModule.getContainAMCFee()));
             map.put("customerRateCap", lendConfig.getFundBasicConfigModule().getCustomerRateCap());
        }
        if (lendConfig.getCreditBasicConfigModule() != null) {
            map.put("prohibitionPeriod", lendConfig.getCreditBasicConfigModule().getProhibitionPeriod());
        }

        // 资金包是否支持权益字段传参
        LendSparklingModule lendSparklingModule = lendConfig.getLendSparklingModule();
        map.put("supportBenefits", lendSparklingModule != null && BooleanUtils.isTrue(lendSparklingModule.getSupportBenefits()));
    }

    private Set<String> getAllHoldAssetIds() {
        final List<String> banks = lendHoldConfigService.queryAllHoldConfigByCache();
        if (CollectionUtils.isEmpty(banks)) {
            return Collections.emptySet();
        }
        return new HashSet<>(banks);
    }

    /**
     * 输入项常量
     * 待重构为 Enum 类型
     */
    public static class InputKey {
        public static final String METHOD_TYPE_FUSE = "fuseInputType";
        public static final String METHOD_TYPE_CARD = "cardInputType";
        public static final String METHOD_TYPE_REPAY = "repayCardType";
        public static final String METHOD_TYPE_FUSE_INPUT = "fuseAssetIdInputType";
        public static final String USER_RISK_LAYER = "userRiskLayer";
        public static final String CREDIT_SPARKLING_RESULT_INPUT = "creditSparklingResult";
        public static final String REPAY_CARD_NO_SIGN_CHANNELS = "repayCardNoSignChannels";

        /**
         * default
         */
        public static final String BUSINESS_TYPE = "businessType";
        public static final String HOUR_OF_DAY = "hourOfDay";
        public static final String LEND_SOURCE = "lendSource";
        public static final String WEEK_DAY = "weekDay";
        public static final String PRINCIPLE = "principle";
        public static final String STAGE = "stage";
        public static final String IV = "iv";
        public static final String OS = "os";
        public static final String UID = "uid";
        public static final String LEND_ROUTE_WAY = "lendRouteWay";
        public static final String EXCLUDED_LEND_BANK = "excludedLendBanks";
        public static final String BANK_FAIL_REASONS = "bankFailReasons";
        public static final String TC_VALUES = "tcValues";
        public static final String PRODUCT_CD = "productCd";
        public static final String TC_INFOS = "tcInfos";
        public static final String TC_INFOS_NOT_BY_BANK = "tcInfosNotByBank";
        public static final String COUPON_ID = "couponId";
        public static final String LEND_TYPE = "lendType";
        public static final String BIZ_TYPE_TAG_CODE_SET = "bizTypeTagCodeSet";

        /**
         * admission
         */
        public static final String FIRST_LEND = "firstLend";

        /**
         * strategy
         */
        public static final String CARD_BANK = "cardBank";
        public static final String CARD_BIN = "cardBin";
        public static final String REPAY_CARD = "repayCardNo";

        public static final String AI_ROUTE_WAY = "aiRouteWay";
        public static final String ANNUAL_FEE_RATE = "annualFeeRate";

        public static final String FUSE_SUFFIX = "Fuse";
        public static final String FUND_SCHEDULE_CONFIGS = "fundScheduleConfigs";
        public static final String HEAVY_LEND_INFO = "heavyLendInfo";
        public static final String PASS_MODEL_RESULT_CACHE = "passModelResultCache";
        public static final String PASS_MODEL_KEY = "ai_heavy_route_loan_pass_model_v4_result";
        public static final String PASS_MODEL_USE_CACHE_FLAG = "passModelResultUseCachedPassFlag";
        // 命中24权益输入项key
        public static final String HIT_EQUITY_FLAG = "hitEquityFlag";
        public static final String HAS_USED_EQUITY = "hasUsedEquity";
        public static final String RISK_PRICING = "riskPricing";

        public static final String HENGINE_ROUTER_GRAY = "hengineRouterGray";

        /**
         * 轻资产路由
         */
        public static final String SOURCE = "source";
        public static final String ALLOW_PRELOAN = "allowPreLoan";
        public static final String BANK_NAME_LIST = "bankNameList";
        public static final String LIGHT_ROUTE_SORT_INPUT = "lightRouteSortInput";
        public static final String LIGHT_ROUTE_VT_INPUT = "lightRouteVtInput";
        public static final String SORT_FUND_SOURCE = "fundSource";
        public static final String REJECT_REASON_LIST = "rejectReasonList";
        public static final String REJECT_NO_LIST = "rejectNoList";
        public static final String FUND_CONFIGS = "fungConfigs";
        public static final String LIGHT_ASSET_CONFIG_INFOS = "lightAssetConfigInfos";
        //轻资产资方授信信息
        public static final String LIGHT_CREDIT_INFO = "lightCreditInfo";


        /**
         * 重资产路由头寸ZYB兜底
         */
        public static final String HEAVY_ROUTE_TC_ZYB_BOTTOM = "heavyRouteTcZybBottom";

    }

    /**
     * 获取排序策略输入项的方法映射（根据上下文自动判断场景并动态添加特征）
     *
     * @param processContext 流程上下文
     * @return 排序策略输入项获取方法映射
     */
    public Map<String, Function<LightLendRouteContext, Object>> getLightSortInputMapWithDynamicFeatures(ProcessContext<LightLendRouteContext> processContext) {
        // 判断是否是白名单场景
        boolean isWhiteList = checkIfWhiteList(processContext);

        // 获取基础的排序输入项（创建新 HashMap 避免修改原始对象）
        Map<String, Function<LightLendRouteContext, Object>> inputFunctionMap = new HashMap<>(lightRouteSortInput);

        // 白名单场景下，动态添加缺少的特征
        if (isWhiteList) {
            // 添加授信信息特征
            inputFunctionMap.put(InputKey.LIGHT_CREDIT_INFO, this::getLightCreditInfo);
            // 添加轻资产配置信息特征
            inputFunctionMap.put(InputKey.LIGHT_ASSET_CONFIG_INFOS, this::getLightAssetConfigInfos);
        }

        return inputFunctionMap;
    }

    /**
     * 判断是否是白名单场景
     *
     * @param processContext 流程上下文
     * @return true 是白名单场景, false 不是白名单场景
     */
    private boolean checkIfWhiteList(ProcessContext<LightLendRouteContext> processContext) {
        Object whiteListFlag = processContext.getFacts().get(WHITE_LIST_NOT_EMPTY);
        return Boolean.TRUE.equals(whiteListFlag);
    }

}
