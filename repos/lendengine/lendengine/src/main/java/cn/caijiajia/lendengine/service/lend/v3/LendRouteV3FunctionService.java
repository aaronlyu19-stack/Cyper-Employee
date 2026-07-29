package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.bankgateway.common.bo.PreLendReq;
import cn.caijiajia.bankgateway.common.bo.PreLendResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.client.api.BizFlowStatelessClient;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.campaignconf.common.vo.PeriodVo;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.campaignloan.feignclient.CampaignLoanFeignClient;
import cn.caijiajia.decisionflow.common.req.DecisionRouteReq;
import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendV3AdGrayTransSwitch;
import cn.caijiajia.lendengine.common.config.LendEngineConfig;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendengineConstants;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.NewCacheService;
import cn.caijiajia.lendengine.service.decisionflow.DecisionClientService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static cn.caijiajia.lendengine.common.constant.MagicQueryConstants.*;

@Service
public class LendRouteV3FunctionService {

    public static final String[] VERIFIED_SCENES = {"LOAN", "ALL"};
    //	商城交易 productCd
    private static final String STORE_PAY_PRODUCT_CD = "STORE_PAY";
    @Autowired
    protected Configs configs;
    Logger logger = LoggerFactory.getLogger(LendRouteV3FunctionService.class);
    @Autowired
    @Qualifier("wnRouterThreadPoolTaskExecutor")
    ThreadPoolTaskExecutor executor;
    @Autowired
    BizFlowStatelessClient bizFlowStatelessClient;
    @Autowired
    DecisionClientService decisionClientService;
    @Autowired
    private CampaignLoanFeignClient planMatchFeignClient;
    @Autowired
    private NewCacheService newCacheService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private AssetAccountClient assetAccountClient;
    @Autowired
    private MagicQueryFunctionService magicQueryFunctionService;
    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Deprecated
    public void syncEmptyAiRouter(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        try {
            String way = Optional.ofNullable(processContext.getFacts())
                    .map(m -> String.valueOf(m.get(LendRouteInputKeyV3Service.InputKey.AI_ROUTE_WAY))).orElse(LendRouteV3Constants.ROUTER_WAY_RO);
            if (StringUtils.equals(way, LendRouteV3Constants.ROUTER_WAY_ER)) {
                Map<String, Object> facts = Maps.newHashMap();
                facts.putAll(processContext.getFacts());
                executor.execute(() -> {
                    try {
                        BizFlowReq<LendRouteContextV3> executeReq = new BizFlowReq<>();
                        executeReq.setBizKey(configs.getLendEngineConfig().getV3WeNaRouterBizKey());
                        executeReq.setBizSerial(context.getLendRouteBoV3().getBizSerial());
                        executeReq.setRequestParam(context);
                        executeReq.setFacts(facts);
                        bizFlowStatelessClient.runBizFlow(executeReq);

                    } catch (Exception e) {
                        logger.warn("syncEmptyAiRouter执行路由异常", e);
                    }
                });
            }
        } catch (Exception e) {
            logger.warn("syncEmptyAiRouter空跑逻辑异常", e);
        }
    }

    public void syncInvokeSparkingAdProcess(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        try {
            final String uid = context.getLendRouteBoV3().getUid();
            Optional.ofNullable(configs.getLendEngineConfig()).map(LendEngineConfig::getLendV3AdGrayTransSwitch)
                    .filter(v -> !ObjectUtils.isEmpty(v)).map(LendV3AdGrayTransSwitch::getSwitchConfig)
                    .filter(MapUtils::isNotEmpty).map(m -> MapUtils.getObject(m, LendRouteV3Constants.ROUTER_GRAY_ER))
                    .ifPresent(r -> {
                        if (r.isFlag()) {
                            boolean flag = StringUtils.isEmpty(r.getUidStartWith()) || Optional.ofNullable(r.getUidStartWith())
                                    .filter(s -> s.contains(uid.substring(0, 1))).isPresent();
                            if (flag) {
                                // invoke sync bizFlow
                                executor.execute(() -> {
                                    try {
                                        BizFlowReq<LendRouteContextV3> executeReq = new BizFlowReq<>();
                                        executeReq.setBizKey(configs.getLendEngineConfig().getV3SparkingProcessKey());
                                        executeReq.setBizSerial(context.getLendRouteBoV3().getBizSerial());
                                        executeReq.setRequestParam(context);
                                        Map<String, Object> facts = Maps.newHashMap();
                                        facts.putAll(processContext.getFacts());
                                        executeReq.setFacts(facts);
                                        bizFlowStatelessClient.runBizFlow(executeReq);

                                    } catch (Exception e) {
                                        logger.warn("syncInvokeSparkingAdProcess", e);
                                    }
                                });
                            }
                        }
                    });
        } catch (Exception e) {
            logger.warn("syncInvokeSparkingAdProcess空跑逻辑异常", e);
        }

    }

    /**
     * 借款营销方案使用 uid + bizType + bizSerial 做缓存，用于提高性能
     */
    public CommonResp getCustomerStrategy(String uid, String bizType, String bizSerial) {
        //获取营销策略
        boolean flag = Optional.ofNullable(configs.getLendEngineConfig()).map(LendEngineConfig::getLendV3AdGrayTransSwitch)
                .filter(v -> !ObjectUtils.isEmpty(v))
                .map(LendV3AdGrayTransSwitch::getSwitchConfig)
                .filter(MapUtils::isNotEmpty)
                .map(m -> MapUtils.getObject(m, LendRouteV3Constants.CAMPAIGN_LOAN_DOWN_CONFIG))
                .filter(way -> !ObjectUtils.isEmpty(way))
                .map(LendV3AdGrayTransSwitch.RouteWay::isFlag).orElse(false);

        if (!flag) {
            return planMatchFeignClient.getUserLoanPlanV2(uid, Integer.valueOf(AssetTypeEnum.HEAVY.getAssetType()), null, bizType, bizSerial);
        } else {
            return buildCampaignLoanCommonResp(uid, bizType);
        }
    }

    public CommonResp buildCampaignLoanCommonResp(String uid, String bizType) {
        // 查询额度
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimitsV1(GetLimitReq.builder()
                .uid(uid)
                .businessTypes(Lists.newArrayList(bizType))
                .requireMarketLimit(false)
                .build());

        Long availableLimit = Optional.ofNullable(limitRespList).map(list -> list.get(0)).map(GetLimitResp::getRiskAvailableAcl).orElse(0).longValue();

        List<RepaymentMethodResp> repaymentMethodResps =
                Optional.ofNullable(configs.getCampaignLoanStrategy())
                        .filter(MapUtils::isNotEmpty)
                        .map(m -> m.containsKey(bizType) ? MapUtils.getString(m, bizType) : MapUtils.getString(m, "default"))
                        .filter(s -> !Strings.isNullOrEmpty(s))
                        .map(s -> JSONArray.parseArray(s, RepaymentMethodResp.class))
                        .orElse(null);

        List<RepaymentMethodResp> result = new ArrayList<>();
        if (!CollectionUtils.isEmpty(repaymentMethodResps)) {
            repaymentMethodResps.stream().forEach(repaymentMethodResp -> {
                List<PeriodVo> recommendList = repaymentMethodResp.getRecommendedPeriodList().stream()
                        .filter(p -> availableLimit.compareTo(p.getLoanAmountLimitMin()) > 0)
                        .collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(recommendList)) {
                    result.add(repaymentMethodResp);
                }
            });
        }

        CommonResp resp;
        if (!CollectionUtils.isEmpty(result)) {
            LoanPlanResp loanPlanResp = new LoanPlanResp();
            loanPlanResp.setLoanPlan(result);
            loanPlanResp.setAvailableLimit(availableLimit);
            Object o = JSONObject.toJSON(loanPlanResp);
            resp = CommonResp.builder()
                    .data(o).code(200)
                    .build();
        } else {
            resp = CommonResp.builder()
                    .code(2003)
                    .build();
        }
        return resp;
    }

    public void cacheAdmissionBanks(List<String> bankLists, LendRouteContextV3 context) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.LEND_V3_BANK_LIST_CACHE_SWITCH, context.getLendRouteBoV3().getUid(), configs.getFunGraySwitchNew())) {
            cacheAdmissionBanks(context.getLendRouteBoV3().getBizType(), context.getLendRouteBoV3().getBizSerial(), bankLists);
        }

    }

    private void cacheAdmissionBanks(String bizType, String bizSerial, List<String> bankLists) {
        String cacheKey = LendRouteV3Utils.buildCacheKey(bizType, bizSerial);
        cache(JSON.toJSONString(bankLists), cacheKey, LendRouteV3Utils.TIMEOUT_5M);
    }

    private <T> void cache(T t, String cacheKey, long timeOut) {
        try {
            if (t instanceof String) {
                newCacheService.set(cacheKey, String.valueOf(t), timeOut, TimeUnit.SECONDS);
            } else {
                newCacheService.set(cacheKey, JSON.toJSONString(t), timeOut, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            logger.error("redis 缓存服务不可用", e);
        }
    }

    public String getAdmissionBankCache(LendRouteContextV3 context) {
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.LEND_V3_BANK_LIST_CACHE_SWITCH, context.getLendRouteBoV3().getUid(),
                configs.getFunGraySwitchNew())) {
            return getAdmissionBankCache(context.getLendRouteBoV3().getBizType(), context.getLendRouteBoV3().getBizSerial());
        }
        return null;
    }

    private String getAdmissionBankCache(String bizType, String bizSerial) {
        return getStringCache(LendRouteV3Utils.buildCacheKey(bizType, bizSerial));
    }

    private String getStringCache(String cacheKey) {
        try {
            return newCacheService.get(cacheKey);
        } catch (Exception e) {
            logger.error("redis 缓存服务不可用", e);
            return null;
        }
    }

    public PreLendResp sendToBankGateWay(LendRouteContextV3 context, String bank) {
        PreLendReq preLendReq = PreLendReq.builder().uid(context.getLendRouteBoV3().getUid())
                .amount(context.getLendRouteBoV3().getLendAmount())
                .bankEnum(BankEnum.valueOf(bank)).build();
        return bankGatewayProxyService.preLend(preLendReq);
    }

    /**
     * 白名单策略-魔方输入项
     *
     * @param contextV3 贷款路由上下文
     * @return 包含处理结果的映射
     */
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_BLACK_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public Map<String, String> testCaseMagic(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 contextV3) {
        try {
            String uid = contextV3.getLendRouteBoV3().getUid();
            Map<String, Object> valueMap = featureQueryServiceDelegator.getFeatureValue(uid, MAGIC_QUERY_WHITE_LIST_KEY);
            Map<String, String> result = Maps.newHashMap();
            if (valueMap != null && !valueMap.isEmpty()) {
                String verifyScene = String.valueOf(valueMap.get(WHITE_LIST_VERIFY_SCENE_KEY));
                // 交易场景，全场景
                if (StringUtils.equalsAny(verifyScene, VERIFIED_SCENES)) {
                    String assetId = LEUtils.valueOf(valueMap.get(WHITE_LIST_ASSET_ID_KEY));
                    Optional.ofNullable(assetId)
                            .filter(bank -> !StringUtils.equals(assetId, LendRouteV3Constants.INS_NOR))
                            .ifPresent(bank -> {
                                result.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_TEST);
                                result.put(LendRouteV3Constants.TEST_ASSET_BANK, assetId);

                            });
                }
            }
            return result;
        } catch (Exception e) {
            logger.warn("调用白名单策略-魔方输入项异常", e);
            return Maps.newHashMap();
        }
    }

    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_HEAVY_BLACK_STRATEGY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public Map<String, String> testCaseRouter(@FlowNodeBizData(type = ContextBizDataType.PROXY) LendRouteContextV3 contextV3) {
        DecisionRouteResp decisionRouteResp;
        String defaultKey = "FUND_TEST_KEY";
        Map<String, String> map = Maps.newHashMap();
        try {
            Map<String, Object> facts = new HashMap<>(64);
            facts.put("bizSerial", contextV3.getLendRouteBoV3().getBizSerial());
            facts.put(LendengineConstants.DECISIONFLOW_BIZSERIAL, contextV3.getLendRouteBoV3().getBizSerial());
            facts.put("uid", contextV3.getLendRouteBoV3().getUid());
            decisionRouteResp = decisionClientService.doRouteWithPathInfo(DecisionRouteReq.builder()
                    .routeKey(Optional.ofNullable(configs.getLendEngineConfig()).map(LendEngineConfig::getV3RouterTestKeyValue).orElse(defaultKey))
                    .facts(facts)
                    .notMatchList(new ArrayList<>())
                    .build());

            String assetBank = decisionRouteResp.getRouteResult();
            if (StringUtils.isNotEmpty(assetBank) && !StringUtils.equals(assetBank, LendRouteV3Constants.INS_NOR)) {
                map.put(LendRouteV3Constants.PROCESS_KEY, LendRouteV3Constants.PROCESS_TEST);
                map.put(LendRouteV3Constants.TEST_ASSET_BANK, assetBank);
            }

            return map;
        } catch (Exception e) {
            logger.warn("调用grayRouter异常", e);
            return Maps.newHashMap();
        }

    }

    /**
     * 根据bizType获取对应的productCd 参见wiki：http://wiki.caijj.net/pages/viewpage.action?pageId=130061816
     *
     * @param bizType LE bizType
     * @return 业务对应的productCd列表
     */
    public List<String> queryProductCdByBizType(BizTypeCode bizType) {
        // 闪付交易/电商支付/线下大额贷
        if (BizTypeCode.isFLASH_PAY(bizType) || BizTypeCode.isEcomPay(bizType) || BizTypeCode.isHugeLoanOffLine(bizType) || BizTypeCode.isFLASH_PAY_EMPLOYEE(bizType)) {
            return List.of(bizType.name());
        }
        // 商城交易
        if (BizTypeCode.isEnjoyPay(bizType)) {
            return List.of(STORE_PAY_PRODUCT_CD);
        }
        // 其他通过产品工厂接口获取
        return assetAccountClient.queryProductCd(bizType.name()).stream().map(PFProductItem::getProductCd).collect(Collectors.toList());
    }


}
