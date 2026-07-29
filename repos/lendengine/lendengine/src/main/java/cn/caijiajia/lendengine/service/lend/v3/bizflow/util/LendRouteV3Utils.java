package cn.caijiajia.lendengine.service.lend.v3.bizflow.util;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.field.PeriodAmountMapping;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.bo.*;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.req.LightLendRouteReq;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.HeavyRouteResultType;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.routecache.util.LendRouteCacheKeyBuilder;
import cn.caijiajia.lendengine.lendfront.constants.LFConstants;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.LeBizTypeTagUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.hash.HashCode;
import com.google.common.hash.HashFunction;
import com.google.common.hash.Hashing;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class LendRouteV3Utils {


    public static final String LEND_V3_CACHE_KEY = "LENDENGINE:V3:ROUTE";
    public static final String LEND_V4_CACHE_KEY = "LENDENGINE:V4:ROUTE";
    public static final String LEND_V4_LOCK_KEY = "LENDENGINE:V4:ROUTE:LOCK";
    public static final String LEND_V4_CUSTOMER_STRATEGY_CACHE_KEY = "LENDENGINE:V4:C_S";
    public static final String LEND_PLAN_CUSTOMER_STRATEGY_CACHE_KEY = "LENDENGINE:LENDPLAN";
    public static final String LEND_PLAN_CUSTOMER_STRATEGY_BUSINESS_CACHE_KEY = "LENDENGINE:LENDPLAN_BUSINESS";
    public static final Integer TIMEOUT_5M = 5 * 60;
    public static final Integer TIMEOUT_1M = 60;
    public static final String COLON = ":";
    public static final String LINE = "-";

    public static void assembleLeReqFacts(Map<String, Object> leReqFacts, Map<String, Object> contextFacts) {
        if (MapUtils.isEmpty(leReqFacts)) {
            return;
        }
        contextFacts.putAll(leReqFacts);
    }

    public static RepayTypeBoV3 buildRepayTypeBoV3(RepaymentEnum repaymentEnum) {
        RepayTypeBoV3 planRepayBo = new RepayTypeBoV3();
        planRepayBo.setRepayTypCode(repaymentEnum.name());
        planRepayBo.setRepayTypName(repaymentEnum.getCaption());
        planRepayBo.setStageBoV3List(new ArrayList<>());
        return planRepayBo;
    }


    public static LendRouteV3Bo transReqToBo(LendRouteV3Req req) {
        LendRouteV3Bo bo = new LendRouteV3Bo();
        bo.setUid(req.getUid());
        bo.setBizType(req.getBizType());
        bo.setProductCd(req.getProductCd());
        bo.setLendType(req.getLendType());
        bo.setLendSource(req.getLendSource());
        bo.setLendAmount(req.getLendAmount());
        bo.setStage(req.getStage());
        bo.setRepayType(req.getRepayType());
        bo.setLendApplyBizSerial(req.getBizSerial());
        bo.setBizSerial(req.getBizSerial());
        bo.setAssetType(req.getAssetType());
        bo.setBank(req.getBank());
        bo.setAssetId(req.getAssetId());
        bo.setCouponId(req.getCouponId());
        bo.setReqBizType(req.getBizType());
        bo.setExcludeBanks(req.getExcludeBanks());
        bo.setBizTypeTagCodeSet(LeBizTypeTagUtils.parseBizTypeTag(req.getBizTypeTag()));
        bo.setFirstTimeRoute(req.getFirstTimeRoute());
        //设置额度重审用户标识
        bo.setPreLoanTag(req.getPreLoanTag());

        // 组装路由方式
        assembleLeLendRouteWay(req.getLendRouteWay(), bo, req);

        // 预借款透传客户协议支付通道
        String repayCardId = req.getRepayCardId();
        if (StringUtils.isNotEmpty(repayCardId)) {
            bo.setRepayCardId(repayCardId);
        }
        bo.setTraceSerial(req.getTraceSerial());
        // REQ-26756重资产借款路由匹配专项
        bo.setAmountOverSecondReRouteFlag(req.getAmountOverSecondReRouteFlag());
        bo.setLimitLessGrayFlag(req.getLimitLessGrayFlag());
        // 借款耗时埋点流水，用于关联loanDeal的流水
        bo.setCostTrackBizId(req.getCostTrackBizId());
        // 权益相关参数组建，默认 false
        bo.setSupportEquity(BooleanUtils.isTrue(req.getSupportEquity()));
        bo.setHasUsedEquity(BooleanUtils.isTrue(req.getHasUsedEquity()));
        // 上游传参券后利率
        if (StringUtils.isNotBlank(req.getActualAnnualFeeRate())) {
            bo.setAnnualFeeRate(new BigDecimal(req.getActualAnnualFeeRate()));
        }
        return bo;
    }


    public static LendRouteV3Bo transV1toV3(TrialInput input) {
        LendRouteV3Bo bo = new LendRouteV3Bo();
        bo.setUid(input.getUid());
        bo.setBizType(input.getBizType().name());
        bo.setLendSource(LendSourceCode.APP.name());
        bo.setLendAmount(input.getLendAmount());
        bo.setStage(input.getStage());
        bo.setRepayType(RepaymentEnum.PLAN_REPAY.name());
        bo.setBizSerial(UUID.randomUUID().toString());
        bo.setAssetType(AssetTypeEnum.HEAVY.name());
        bo.setReqBizType(bo.getBizType());
        bo.setLendRouteWay(LendRouteWayEnum.OUT_ST);
        bo.setBizSerial(input.getBizSerial());
        return bo;
    }

    public static LightLendRouteReq transV1toV3(LendRouteV2Bo lendRouteV2Bo) {
        LightLendRouteReq bo = new LightLendRouteReq();
        bo.setUid(lendRouteV2Bo.getUid());
        bo.setBizType(lendRouteV2Bo.getBizType());
        bo.setLendSource(LendSourceCode.APP.name());
        bo.setLendAmount(lendRouteV2Bo.getLendAmount());
        bo.setStage(lendRouteV2Bo.getStage());
        bo.setRepayType(RepaymentEnum.PLAN_REPAY.name());
        bo.setBizSerial(UUID.randomUUID().toString());
        bo.setAssetType(AssetTypeEnum.HEAVY.name());
        bo.setLendRouteWay(LendRouteWayEnum.OUT_ST);
        return bo;
    }

    public static String buildCacheKey(String bizType, String bizSerial, String repayType, Integer stage, Integer lendAmount) {
        return LEND_V3_CACHE_KEY + COLON + bizType + COLON + bizSerial + COLON +
                COLON + repayType + LINE + stage + LINE + lendAmount;
    }

    public static String buildCacheKey(String bizType, String bizSerial) {
        return LEND_V3_CACHE_KEY + COLON + bizType + COLON + bizSerial;
    }

    public static String buildCacheKeyV4(String bizSerial, String hashCode) {
        return LEND_V4_CACHE_KEY + COLON + bizSerial + COLON + hashCode;
    }

    /**
     * 构建缓存的key
     *
     * @param lendRouteV3Bo     路由请求
     * @return      缓存和锁的key
     */
    public static String buildOrGetCacheKey(LendRouteV3Bo lendRouteV3Bo) {
        if (lendRouteV3Bo == null) {
            return null;
        }
        if (StringUtils.isBlank(lendRouteV3Bo.getLendElementsHashKey())) {
            String hashCode = calcHashKey(lendRouteV3Bo);
            lendRouteV3Bo.setLendElementsHashKey(hashCode);
        }
        return LEND_V4_CACHE_KEY + COLON + lendRouteV3Bo.getBizSerial() + COLON + lendRouteV3Bo.getLendElementsHashKey();
    }

    /**
     * 构建路由锁的key
     *
     * @param lendRouteV3Bo     路由请求
     * @return      锁的key
     */
    public static String buildOrGetLockKey(LendRouteV3Bo lendRouteV3Bo) {
        if (lendRouteV3Bo == null) {
            return null;
        }
        if (StringUtils.isBlank(lendRouteV3Bo.getLendElementsHashKey())) {
            String hashCode = calcHashKey(lendRouteV3Bo);
            lendRouteV3Bo.setLendElementsHashKey(hashCode);
        }
        return LEND_V4_LOCK_KEY + COLON + lendRouteV3Bo.getBizSerial() + COLON + lendRouteV3Bo.getLendElementsHashKey();
    }

    /**
     * 计算接口路由的hash key
     *
     * @param lendRouteV3Bo     路由请求
     * @return      hash key
     */
    private static String calcHashKey(LendRouteV3Bo lendRouteV3Bo) {
        HashFunction hashFunction = Hashing.sha256();
        HashCode hashCodeObj = hashFunction.newHasher()
                .putObject(lendRouteV3Bo, LendRouteCacheKeyBuilder.FUNNEL)
                .hash();
        return hashCodeObj.toString();
    }

    public static String buildCacheKeyCustomerStrategyV4(String uid, BizTypeCode bizType, LendTypeCode lendType) {
        return LEND_V4_CUSTOMER_STRATEGY_CACHE_KEY + COLON + uid + COLON + bizType.name() + COLON + lendType.name();
    }

    public static String buildCacheKeyLendPlan(String uid, String loanLifeToken) {
        return LEND_PLAN_CUSTOMER_STRATEGY_CACHE_KEY + COLON + uid + COLON + loanLifeToken;
    }

    public static String buildCacheKeyBusinessLendPlan(String uid, String loanLifeToken) {
        return LEND_PLAN_CUSTOMER_STRATEGY_BUSINESS_CACHE_KEY + COLON + uid + COLON + loanLifeToken;
    }

    public static void setNeedStrategyAssetIdsToYiDun(ProcessContext<LendRouteContextV3> processContext, List<String> list) {
        processContext.getFacts().put(LendRouteV3Constants.YI_DUN_STRATEGY_BANK_LIST_KEY,
                list.stream().map(bankAsset -> {
                    try {
                        return bankAsset.split("-")[1];
                    } catch (Exception e) {
                        return bankAsset;
                    }
                }).collect(Collectors.joining(",")));
    }


    public static String getRouteVersion(LendConfirmReq req) {
        try {
            return req.isNewRouteFlag() ? LendRouteVersionEnum.V2.name() :
                    StringUtils.equals(
                            Optional.ofNullable(req.getExtField()).map(m -> MapUtils.getString(m, "routeVersion")).orElse(null)
                            , LendRouteVersionEnum.V3.name())
                            ? LendRouteVersionEnum.V3.name() : LendRouteVersionEnum.V1.name();
        } catch (Exception e) {
            return LendRouteVersionEnum.V1.name();
        }
    }

    public static long getPreInputCost(Map<String, Object> map, String key) {
        try {
            String cost = MapUtils.getString(map, key);
            if (StringUtils.isNumeric(cost)) {
                return Long.parseLong(cost);
            }
            return 0L;
        } catch (Exception e) {
            return 0L;
        }
    }

    /**
     * 根据路由信息获取对应的路由结果类型
     *
     * @param context 路由上下文
     * @return
     */
    public static HeavyRouteResultType getHeavyRouteResultType(LendRouteContextV3 context) {
        // 1. 路由成功
        if (context.getLendRouteV3Resp().isSuccess()) {
            // 是否重转轻
            if (context.getLendRouteV3Resp().isHeavyToLight()) {
                return HeavyRouteResultType.HEAVY_TO_LIGHT;
            }
            // 是否降级
            LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
            // 还款方式不同
            if ((StringUtils.isNotBlank(lendRouteBoV3.getRepayType())
                    && !StringUtils.equals(lendRouteBoV3.getRepayType(), context.getFundInfoV3().getRepayTyeCode()))) {
                return HeavyRouteResultType.REPAY_TYPE_DOWNGRADE;
            }
            // 分期不同
            if ((lendRouteBoV3.getStage() != null
                    && !lendRouteBoV3.getStage().equals(context.getFundInfoV3().getStage()))) {
                return HeavyRouteResultType.STAGE_DOWNGRADE;
            }
            return HeavyRouteResultType.SUCCESS;
        }
        // 头寸结果为空
        if (CollectionUtils.isEmpty(context.getFundInfoV3().getProcessAfterTc())) {
            return HeavyRouteResultType.TC_REFUSE;
        }
        // 准入结果为空
        if (CollectionUtils.isEmpty(context.getFundInfoV3().getProcessAfterAdmissionOutput())) {
            return HeavyRouteResultType.AD_REFUSE;
        }
        // 策略结果为空
        if (StringUtils.isBlank(context.getLendRouteV3Resp().getAssetProductId())) {
            return HeavyRouteResultType.STRATEGY_RESULT_EMPTY;
        }
        return HeavyRouteResultType.OTHER_ERROR;
    }

    /**
     * 判断是否有重资产路由结果为空的标识
     *
     * @param facts
     * @return 有：true 没有：false
     */
    public static boolean haveHeavyStEmptyTag(Map<String, Object> facts) {
        Object resultEmptyTag = facts.get(LendRouteV3Constants.HEAVY_ROUTE_STAGE_RESULT_EMPTY);
        return !(resultEmptyTag == null || !((boolean) resultEmptyTag));
    }

    /**
     * 通过productCd构建资方支持的借款方案
     *
     * @param context
     */
    public static void buildFundRepayTypesByProductCd(LendRouteContextV3 context, FundConfigService fundConfigService) {
        List<RepayTypeBoV3> defaultRepayTypes = new ArrayList<>();

        // 1. 获取营销方案配置的productCd
        Map<String, String> repayTypeProductCdMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();

        FundInfoV3 fundInfo = context.getFundInfoV3();
        Map<String, RepayTypeBoV3> repayMap = new HashMap<>();
        // 2. 遍历准入资金池，根据资金包获取资金配置
        for (String bankAssetId : fundInfo.getProcessAfterAdmission()) {
            FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bankAssetId);
            if (!ObjectUtils.isEmpty(fundConfigService)) {
                List<StageBoV3> stageList = lendConfig.getFundBasicConfigModule().getPeriodAmountMapping().stream().map(LendRouteV3Utils::transToStageV3).toList();
                // 3. 根据资金配置中的支持产品，取营销方案配置的productCd的交集
                List<String> supportProducts = JSON.parseArray(lendConfig.getFundBasicConfigModule().getFinancialProducts(), String.class);
                supportProducts.retainAll(repayTypeProductCdMap.values());
                supportProducts.forEach(productCd -> {
                    // 4. 遍历交集，根据该productCd在营销方案中对应的还款方式，构建资方支持的借款方案
                    // 只有还款方式没有放入时才会放入
                    Set<String> repayTypeSet = LEUtils.mapGetKeysByValue(productCd, repayTypeProductCdMap);
                    for (String repayType : repayTypeSet) {
                        RepayTypeBoV3 repayTypeBoV3 = repayMap.computeIfAbsent(repayType, key -> {
                            RepayTypeBoV3 bo = LendRouteV3Utils.buildRepayTypeBoV3(RepaymentEnum.valueOf(key));
                            defaultRepayTypes.add(bo);
                            return bo;
                        });
                        repayTypeBoV3.getStageBoV3List().addAll(stageList);
                    }
                });
            }
        }
        fundInfo.setAssetRepayTypes(defaultRepayTypes);
    }

    /**
     * 转换为stageBoV3
     *
     * @param period        资金配置中心的分期计划
     * @return   stageBoV3
     */
    private static StageBoV3 transToStageV3(PeriodAmountMapping period) {
        StageBoV3 stageBoV3 = new StageBoV3();
        stageBoV3.setStage(period.getPeriod());
        stageBoV3.setMin(period.getMinAmt().intValue() * LFConstants.MULTIPLE_BAI);
        stageBoV3.setMax(period.getMaxAmt().intValue() * LFConstants.MULTIPLE_BAI);
        return stageBoV3;
    }


    /**
     * 组装路由方式
     *
     * @param lendRouteWay 路由方式枚举，如果为null或表示外部路由，则根据请求中的阶段、贷款金额和还款类型来决定具体的路由方式
     * @param bo           贷款路由的业务对象，用于设置最终的贷款路线方式
     * @param req          贷款路由的请求对象，包含阶段、贷款金额和还款类型等信息，用于决定贷款路线方式
     */
    private static void assembleLeLendRouteWay(LendRouteWayEnum lendRouteWay, LendRouteV3Bo bo, LendRouteV3Req req) {
        if (lendRouteWay == null || lendRouteWay.equals(LendRouteWayEnum.OUT)) {
            if (req.getStage() != null && req.getLendAmount() != null && StringUtils.isNotEmpty(req.getRepayType())) {
                bo.setLendRouteWay(LendRouteWayEnum.OUT_ST);
            } else {
                bo.setLendRouteWay(LendRouteWayEnum.OUT_AD);
            }
        } else if (lendRouteWay.equals(LendRouteWayEnum.POLL)) {
            bo.setLendRouteWay(LendRouteWayEnum.POLL);
        } else if (lendRouteWay.equals(LendRouteWayEnum.OUT_PL)) {
            bo.setLendRouteWay(LendRouteWayEnum.OUT_PL);
        } else {
            bo.setLendRouteWay(LendRouteWayEnum.OUT);
        }
    }

}
