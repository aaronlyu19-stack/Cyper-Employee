package cn.caijiajia.hbloandeal.service.lendv4.trialScheme;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.bo.HeavyToLightConfigBo;
import cn.caijiajia.hbloandeal.bo.LendRouteParam;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.hbloandeal.common.bo.LendReduceLimitFeatureHubGrayBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.component.bo.CommonReqParams;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.ConvenientBizSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.lend.v3.MatchErrorCodeMsgInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.TrialSchemeV2Service;
import cn.caijiajia.hbloandeal.service.lendv2.trylend.LendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.StructureTryLendResolver;
import cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage.LendMatchManage;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.hbloandeal.util.util.LendAmountUtils;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.constant.AssetTypeEnum;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.req.LendRouteV3Req;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.feignclient.LendEngineRouteFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.hutool.core.lang.UUID;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants.LEND_AMOUNT_ROUTE_ERROR_LESS_AVAILABLE_CODE;

/**
 * 借款4.0 路由管理类
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class LendRouteManage {

    @Autowired
    private Configs configs;

    @Autowired
    private LendEngineRouteFeignClient lendEngineRouteFeignClient;

    @Autowired
    private LendMatchManage lendMatchManage;

    @Autowired
    private TrialSchemeV2Service trialSchemeV2Service;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private StructureTryLendResolver structureTryLendResolver;

    @Autowired
    private LendRouteResolver lendRouteResolver;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LoanProductCdService loanProductCdService;

    @Autowired
    private LendRateManage lendRateManage;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;

    @Autowired
    private LendRouteManage proxy;

    /**
     * 路由管理
     *
     * @param routeParam 借款路由参数
     * @return TryLendV2Info
     */
    public TryLendV2Info lendRoute(LendRouteParam routeParam) {
        String accountType = routeParam.getAccountType();
        String lendType = routeParam.getLendType();
        String uid = routeParam.getUid();
        List<String> specialBanks = routeParam.getSpecialBanks();
        TrialSchemeV2Req req = routeParam.getReq();
        String className = routeParam.getClassName();
        String cachedBizType = routeParam.getCachedBizType();
        Integer lendAmount = routeParam.getLendAmount();
        String repaymentMethod = routeParam.getRepaymentMethod();
        Integer stage = routeParam.getStage();
        String cachedAssetBank = routeParam.getCachedAssetBank();
        String cachedAssetProductId = routeParam.getCachedAssetProductId();
        String loanLifeToken = routeParam.getLoanLifeToken();
        List<CouponInfoVo> couponInfoVos = routeParam.getCouponInfoVos();
        String productCd = routeParam.getProductCd();
        Boolean firstLendScheme = routeParam.getFirstLendScheme();
        Boolean amountOverSecondReRouteFlag = routeParam.getAmountOverSecondReRouteFlag();
        Boolean limitLessGrayConfig = routeParam.getLimitLessGrayConfig();
        Boolean supportEquity = routeParam.getSupportEquity();

        //调路由前，筛选最优的一张优惠券
        CouponInfoVo couponInfoVo = CollectionUtils.isNotEmpty(couponInfoVos) ? couponInfoVos.stream().filter(CouponInfoVo::getEffective).findFirst().orElse(null) : null;
        TryLendV2Info tryLendV2Info = lendV4Route(className, lendType, specialBanks, req, uid, cachedBizType, productCd, lendAmount, repaymentMethod, stage, cachedAssetBank, cachedAssetProductId, loanLifeToken, accountType, couponInfoVo, firstLendScheme, amountOverSecondReRouteFlag, limitLessGrayConfig, supportEquity);

        //灵活还款需求后-优先判断le路由返回的
        productCd = loanProductCdService.buildProductCd(loanLifeToken);
        tryLendV2Info.setProductCd(productCd);
        return tryLendV2Info;
    }

    /**
     * 借款4.0 - 路由
     *
     * @return TryLendV2Info
     */
    private TryLendV2Info lendV4Route(String className, String lendType, List<String> specialBanks, TrialSchemeV2Req req, String uid, String bizType, String productCd, Integer lendAmount, String repaymentWay, Integer stage, String assetBank, String assetProductId, String loanLifeToken, String accountType, CouponInfoVo couponInfoVo, Boolean firstLendScheme, Boolean amountOverSecondReRouteFlag, Boolean limitLessGrayConfig, Boolean supportEquity) {
        // 降额判断
        boolean reduceLimit = lendReduceLimit(loanLifeToken, req.getScene());
        Map<String, String> requestMap = buildLendV4RouteParam(lendType, specialBanks, req, uid, bizType, productCd, lendAmount, repaymentWay, stage, assetBank, assetProductId, loanLifeToken, accountType, couponInfoVo, firstLendScheme, reduceLimit, amountOverSecondReRouteFlag, limitLessGrayConfig, supportEquity);

        // 借款路由调用
        long start = System.currentTimeMillis();
        LendRouteV3Resp lendRouteResp = proxy.launchLendV4Route(requestMap);
        long end = System.currentTimeMillis();
        cacheService.cacheLendSchemeRouteTimeConsuming(ParameterThreadLocal.getRequestId(),end - start);

        // p24权益展示资格最终判断
        tryLendV4Manage.judgeEquityQualification(lendRouteResp,loanLifeToken);

        // 根据路由结果缓存数据
        cacheData(loanLifeToken, start, lendRouteResp);

        // 灵活还款兜底处理
        tryLendV4Manage.eliminateFreeRepayForLendV4Route(lendRouteResp);

        // 极速借款处理
        tryLendV4Manage.dealRecoveryStageListForRoute(lendRouteResp, req.getScene(), uid, req.getConvenientBizSceneEnum());

        // 重转轻流程转化判断
        TryLendV2Info judgeProcess = heavyToLightJudge(lendRouteResp, req.getLoanLifeToken());
        if (null != judgeProcess) {
            return judgeProcess;
        }

        // 借款路由匹配失败-额度调降
        TryLendV2Info limitChangeProcess = limitChangeProcess(lendRouteResp, req);
        if (null != limitChangeProcess) {
            return limitChangeProcess;
        }

        // 路由结果对象转换
        LendRouteV2Resp lendRouteV2Resp = convertRouteResp(lendRouteResp);

        // 灵活还款-根据路由结果缓存productCd
        dealProductCd(loanLifeToken, lendRouteResp);

        // 异常路由结果处理
        dealRouteResultErr(className, lendType, bizType, loanLifeToken, accountType, lendRouteV2Resp);

        //更新最新的assetBank和assetProductId缓存
        trialSchemeV2Service.updateAssetBank(loanLifeToken, lendRouteV2Resp.getAssetProductId(), lendRouteV2Resp.getAssetBank(), lendAmount, stage, repaymentWay);

        // 构建借款基本信息
        return lendMatchManage.buildTryLendV2InfoForTrialScheme(req.getLendV5Flag(), loanLifeToken, uid, bizType, lendRouteV2Resp.getAssetBank(), lendType, accountType, lendRouteV2Resp, reduceLimit,lendRouteResp.getEquityCustomerRate());
    }

    @NotNull
    private LendRouteV2Resp convertRouteResp(LendRouteV3Resp lendRouteResp) {
        LendRouteV2Resp lendRouteV2Resp;
        lendRouteV2Resp = modelMapper.map(lendRouteResp, LendRouteV2Resp.class);
        List<cn.caijiajia.lendengine.common.bo.RepayTypeBo> repayTypeBoList = structureTryLendResolver.copyLendV4RepayTypeBo(lendRouteResp.getRepayTypList());
        lendRouteV2Resp.setRepayTypList(repayTypeBoList);
        return lendRouteV2Resp;
    }

    /**
     * 灵活还款-根据路由结果缓存productCd
     *
     * @param loanLifeToken 借款流水号
     * @param lendRouteResp 借款路由返回
     */
    private void dealProductCd(String loanLifeToken, LendRouteV3Resp lendRouteResp) {

        //灵活还款需求-处理路由返回的productCd
        dealRouteProductCd(loanLifeToken, lendRouteResp);

        //灵活还款二期
        dealRouteProductCdList(loanLifeToken, lendRouteResp);
    }


    /**
     * 异常路由结果处理
     *
     * @param className
     * @param lendType        借款类型
     * @param bizType         业务类型
     * @param loanLifeToken   借款流水号
     * @param accountType     账户类型
     * @param lendRouteV2Resp 借款路由返回结果
     */
    private void dealRouteResultErr(String className, String lendType, String bizType, String loanLifeToken, String accountType, LendRouteV2Resp lendRouteV2Resp) {
        // 未路由出资方处理
        dealAssetBlank(loanLifeToken, lendRouteV2Resp);

        // 路由异常处理
        lendRouteResolver.responseErrorCode(lendRouteV2Resp, lendType, bizType, className, accountType, loanLifeToken);
    }

    /**
     * 处理路由资方信息为空
     *
     * @param loanLifeToken   借款流水号
     * @param lendRouteV2Resp 借款路由返回
     */
    private void dealAssetBlank(String loanLifeToken, LendRouteV2Resp lendRouteV2Resp) {
        String lastAssetBank = lendRouteV2Resp.getAssetBank();
        String lastAssetProductId = lendRouteV2Resp.getAssetProductId();
        if (StringUtils.isAnyBlank(lastAssetBank, lastAssetProductId)) {
            lendPrepositionRecordService.lendRouteNullRecordForTrialScheme(lendRouteV2Resp.getRespCode(), lendRouteV2Resp.getRespMsg(), loanLifeToken);
            throw new CjjClientException(ErrorResponseConstants.CANT_FIND_LEND_PRODUCT_CODE,
                    configs.getLendRouteFailConf().get("noAssetBank").getMessage());
        }
    }

    private void cacheData(String loanLifeToken, long start, LendRouteV3Resp lendRouteResp) {
        // 缓存断直连模式
        cacheService.cacheBusinessModel(loanLifeToken, lendRouteResp, null);

        // 可用分期处理
        cacheService.cacheEnableStages(loanLifeToken, lendRouteResp);

        // 缓存路由资方大列表（REQ-34839 息费明细改造）
        List<RoutableFundBo> routableFundList = lendRouteResp.getRoutableFundList();
        if (CollectionUtils.isNotEmpty(routableFundList)) {
            cacheService.cacheCostDetailRouteAssetList(loanLifeToken, routableFundList);
        }
    }

    /**
     * 借款4.0 - 构建借款路由接口入参
     *
     * @return Map<String, String> 路由参数
     */
    public Map<String, String> buildLendV4RouteParam(String lendType, List<String> specialBanks, TrialSchemeV2Req req, String uid, String bizType, String productCd, Integer lendAmount, String repaymentWay, Integer stage, String assetBank, String assetProductId, String loanLifeToken, String accountType, CouponInfoVo couponInfoVo, Boolean firstLendScheme, boolean reduceLimit, Boolean amountOverSecondReRouteFlag, Boolean limitLessGrayConfig, Boolean supportEquity) {
        LendRouteV3Req routeV3Req = new LendRouteV3Req();
        routeV3Req.setUid(uid);
        routeV3Req.setBizType(bizType);
        routeV3Req.setLendSource(tryLendV4Manage.buildLendSource());
        routeV3Req.setProductCd(productCd);
        routeV3Req.setLendAmount(lendAmount);
        routeV3Req.setStage(stage);
        routeV3Req.setRepayType(repaymentWay);
        routeV3Req.setBizSerial(loanLifeToken);
        routeV3Req.setSupportEquity(BooleanUtils.isTrue(supportEquity));
        routeV3Req.setHasUsedEquity(BooleanUtils.isTrue(req.getHasSelectedEquity()));
        //处理轻重标识类型
        String assetType = lendMatchManage.dealAssetType(accountType);
        routeV3Req.setAssetType(assetType);
        // 轻资产才有必要传这两个参数，重资产一定不能传；
        if (AssetTypeEnum.LIGHT.name().equals(assetType)) {
            routeV3Req.setBank(assetBank);
            routeV3Req.setAssetId(assetProductId);
        }
        routeV3Req.setCouponId(couponInfoVo != null ? couponInfoVo.getCouponId() : req.getCouponId());
        if (couponInfoVo != null && StringUtils.isNotEmpty(couponInfoVo.getActualAnnualFeeRate())) {
            BigDecimal bigDecimalType = new BigDecimal("100");
            BigDecimal bigDecimal = new BigDecimal(couponInfoVo.getActualAnnualFeeRate());
            BigDecimal multiply = bigDecimal.multiply(bigDecimalType);
            routeV3Req.setActualAnnualFeeRate(multiply.toString());
        }

        // bizTypeTag
        routeV3Req.setBizTypeTag(buildBizTypeTagForRoute(loanLifeToken, req, reduceLimit));

        if (req.isDisableInsure()) {
            //增加排除资方列表
            routeV3Req.setExcludeBanks(specialBanks);
        }
        routeV3Req.setLendType(lendType);
        if (null != firstLendScheme) {
            routeV3Req.setFirstTimeRoute(firstLendScheme);
        }
        //对客额度
        routeV3Req.setCustomerLimitSupport(0 != configs.getCustomerLimitGray());
        // 借款路由失败专项 排除极速借款
        if (!(null != req.getScene() && LendSchemeSceneEnum.isConvenientLend(req.getScene().name()))) {
            routeV3Req.setAmountOverSecondReRouteFlag(amountOverSecondReRouteFlag);
            routeV3Req.setLimitLessGrayFlag(limitLessGrayConfig);
        }
        // 借款耗时埋点流水
        routeV3Req.setCostTrackBizId(UUID.randomUUID().toString());
        return JSON.parseObject(JSON.toJSONString(routeV3Req), Map.class);
    }

    /**
     * 构建路由bizTypeTag
     *
     * @param loanLifeToken 借款生命周期
     * @param req           试算参数
     * @return 构建好的bizTypeTag
     */
    private String buildBizTypeTagForRoute(String loanLifeToken, TrialSchemeV2Req req, boolean reduceLimit) {
        String bizTypeTag = null;
        // 电销在线借款标识
        if (BooleanUtils.isTrue(cacheService.queryOnLineLendFlag(loanLifeToken))) {
            bizTypeTag = BizTypeTagCode.CALLBOX.name();
        }
        //极速借款
        String convenientTag = buildBizTypeTag(req.getScene(), req.getConvenientBizSceneEnum());
        if (StringUtil.isNotEmpty(convenientTag)) {
            if (StringUtil.isNotEmpty(bizTypeTag)) {
                bizTypeTag = bizTypeTag + "," + convenientTag;
            } else {
                bizTypeTag = convenientTag;
            }
        }
        // 借款降额入口
        if (BooleanUtils.isTrue(reduceLimit)) {
            if (StringUtil.isNotEmpty(bizTypeTag)) {
                bizTypeTag = bizTypeTag + "," + BizTypeTagCode.REDUCE_ABLE.name();
            } else {
                bizTypeTag = BizTypeTagCode.REDUCE_ABLE.name();
            }
        }
        return bizTypeTag;
    }

    /**
     * 发起款借款路由
     *
     * @param requestMap 路由请求参数；
     * @return LendRouteV3Resp 路由结果
     */
    @CostTimeAopSlice
    public LendRouteV3Resp launchLendV4Route(Map<String, String> requestMap) {
        // 支持mock测试；
        CommonReqParams commonReqParams = CommonReqParams.newInstanceCurrentThread();
        Callable<LendRouteV3Resp> lendRouteTask = () -> {
            commonReqParams.applyToCurrentThread();
            return lendEngineRouteFeignClient.lendRoute(requestMap);
        };
        LendRouteV3Resp response = null;
        try {
            response = lendRouteTask.call();
        } catch (TimeoutException e) {
            log.warn("lendengine/lendV3/lendRoute接口调用超时");
        } catch (Exception e) {
            log.warn("lendengine/lendV3/lendRoute接口调用接口异常");
            throw new CjjClientException();
        }
        return response;
    }

    /**
     * 构建路由参数
     *
     * @return TryLendV2Info
     */
    public LendRouteParam buildLendRouteParam(TrialSchemeV2Req req, String accountType, List<String> specialBanks, String className, String cachedBizType,
                                              String cachedAssetBank, String cachedAssetProductId, List<CouponInfoVo> couponInfoVos, String productCd, Boolean lendV3Switch, Boolean supportEquity) {
        LendRouteParam param = new LendRouteParam();
        param.setAccountType(accountType);
        param.setLendType(req.getLendType());
        param.setUid(req.getUid());
        param.setSpecialBanks(specialBanks);
        param.setReq(req);
        param.setClassName(className);
        param.setCachedBizType(cachedBizType);
        param.setLendAmount(req.getLendAmount());
        param.setRepaymentMethod(req.getRepaymentWayType());
        param.setStage(req.getStage());
        param.setCachedAssetBank(cachedAssetBank);
        param.setCachedAssetProductId(cachedAssetProductId);
        param.setLoanLifeToken(req.getLoanLifeToken());
        param.setCouponInfoVos(couponInfoVos);
        param.setProductCd(productCd);
        param.setLendV3Switch(lendV3Switch);
        param.setScene(req.getScene());
        param.setSupportEquity(BooleanUtils.isTrue(supportEquity));
        param.setHasUsedEquity(BooleanUtils.isTrue(req.getHasSelectedEquity()));
        if (1 == configs.getLendHeavyToLightGray() && AccountType.ACCOUNT_TYPE_HEAVY.equals(accountType)) {
            param.setFirstLendScheme(req.getFirstLendScheme());
        }
        param.setAmountOverSecondReRouteFlag(req.getAmountOverSecondReRouteFlag());
        param.setLimitLessGrayConfig(1 == configs.getLimitLessGrayConfig());
        return param;
    }

    /**
     * 对LE返回处理：重转轻流程判断
     *
     * @param lendRouteResp 路由返回；
     * @return TryLendV2Info 结果
     */
    private TryLendV2Info heavyToLightJudge(LendRouteV3Resp lendRouteResp, String loanLifeToken) {
        try {
            if (null == lendRouteResp) {
                return null;
            }
            if (BooleanUtils.isTrue(lendRouteResp.isHeavyToLight())) {
                HeavyToLightConfigBo configBo = configs.getLendHeavyToLightConfig();
                String lendConvertToastMessage;
                if (null == configBo) {
                    lendConvertToastMessage = "";
                } else {
                    lendConvertToastMessage = configBo.getLendConvertToastMessage();
                }
                //根据loanLifeToken 缓存 唯一token
                String lendConvertToken = UUID.randomUUID().toString();
                cacheService.cacheHeavyToLightToken(loanLifeToken, lendConvertToken);
                TryLendV2Info tryLendV2Info = TryLendV2Info.builder()
                        .lendConvertProcess("HEAVY_TO_LIGHT")
                        .lendConvertToken(lendConvertToken)
                        .lendConvertToastMessage(lendConvertToastMessage)
                        .build();
                tryLendV2Info.setBank(lendRouteResp.getAssetBank());
                tryLendV2Info.setAssetId(lendRouteResp.getAssetProductId());
                return tryLendV2Info;
            }
        } catch (Exception e) {
            log.info("重转轻流程判断处理异常", e);
        }
        return null;
    }

    /**
     * 对路由返回处理：重转轻流程判断
     *
     * @param tryLendV2Info 路由返回；
     * @return TryLendV2Info 结果
     */
    public TryLendV2Info heavyToLightRoute(TryLendV2Info tryLendV2Info) {
        if (null != tryLendV2Info && StringUtils.isNotEmpty(tryLendV2Info.getLendConvertToken())) {
            return tryLendV2Info;
        }
        return null;
    }

    /**
     * 灵活还款需求-处理路由返回的productCd
     *
     * @param loanLifeToken
     * @param lendRouteResp
     */
    private void dealRouteProductCd(String loanLifeToken, LendRouteV3Resp lendRouteResp) {
        try {
            List<RepayTypeBoV3> repayTypList = lendRouteResp.getRepayTypList();
            if (CollectionUtils.isNotEmpty(repayTypList)) {
                repayTypList = repayTypList.stream().filter(x -> BooleanUtils.isTrue(x.isDefaultRepay())).collect(Collectors.toList());
                cacheService.cacheFreeRepayProductCd(loanLifeToken, repayTypList.get(0).getProductCd());
            }
        } catch (Exception e) {
            log.info("处理路由返回的productCd异常");
        }
    }

    /**
     * 灵活还款二期需求-缓存借款4.0路由ProductCd
     *
     * @param loanLifeToken
     * @param lendRouteResp
     */
    private void dealRouteProductCdList(String loanLifeToken, LendRouteV3Resp lendRouteResp) {
        try {
            if (null == lendRouteResp) {
                return;
            }
            List<RepayTypeBoV3> repayTypList = lendRouteResp.getRepayTypList();
            Map<String, String> productCdMap = Maps.newHashMap();
            if (CollectionUtils.isNotEmpty(repayTypList)) {
                repayTypList.forEach(x ->
                        productCdMap.put(x.getRepayTypCode(), x.getProductCd())
                );
                cacheService.cacheFreeRepayRouteProductCdMap(loanLifeToken, JSON.toJSONString(productCdMap));
            }
        } catch (Exception e) {
            log.info("处理缓存借款4.0路由productCd异常");
        }
    }

    /**
     * 灵活还款二期需求-获取ProductCd列表
     *
     * @param loanLifeToken
     */
    public Map<String, String> queryRouteProductCdList(String loanLifeToken) {
        return cacheService.queryFreeRepayRouteProductCdMap(loanLifeToken);
    }

    /**
     * 构建极速借款标识
     *
     * @param scene
     * @param convenientBizSceneEnum
     * @return 极速借款标识
     */
    public String buildBizTypeTag(LendSchemeSceneEnum scene, ConvenientBizSceneEnum convenientBizSceneEnum) {
        if (null == scene) {
            return null;
        }
        if (LendSchemeSceneEnum.isConvenientLend(scene.name())) {
            // 极速三期上线后，convenientBizSceneEnum也为null
            if (LendSchemeSceneEnum.isConvenientLendV3(scene)) {
                return BizTypeTagCode.QUICK_LEND_V4.name();
            } else if (null == convenientBizSceneEnum) {
                return BizTypeTagCode.QUICK_LEND.name();
            } else if (ConvenientBizSceneEnum.isPreciseRecovery(convenientBizSceneEnum.name())) {
                return BizTypeTagCode.QUICK_LEND_V2.name();
            } else if (ConvenientBizSceneEnum.isLendCapital(convenientBizSceneEnum.name())) {
                return BizTypeTagCode.QUICK_LEND_V3.name();
            }
        }
        return null;
    }

    /**
     * 借款降额入口
     */
    public boolean lendReduceLimit(String loanLifeToken, LendSchemeSceneEnum scene) {
        // 极速借款剔除
        if (null != scene && BooleanUtils.isTrue(LendSchemeSceneEnum.isConvenientLend(scene.name()))) {
            return false;
        }
        Integer grayConfig = lendUpgradeConfigs.getLendReduceLimitGrayConfig();
        if (0 == grayConfig) {
            return false;
        }
        LendReduceLimitFeatureHubGrayBo featureHubGrayBo = lendUpgradeConfigs.getLendReduceLimitFeatureHubGrayBo();
        boolean result = lendRateManage.hitGrayByFeatureHub(featureHubGrayBo.getReduceLimitFeatureHubList(), featureHubGrayBo.getTimeOutTime());
        cacheService.cacheLendReduceLimitMessage(String.valueOf(result), loanLifeToken);
        return result;
    }


    /**
     * 处理额度调降
     *
     * @param lendRouteResp 接口返回的借路响应信息，包含限流相关的数据。
     * @return 返回TryLendV2Info对象，包含了是否超过第二阈值以及可用的最大借路金额。如果不需要额度变更，则返回null。
     */
    private TryLendV2Info limitChangeProcess(LendRouteV3Resp lendRouteResp, TrialSchemeV2Req req) {
        // 灰度控制
        if (0 == configs.getLimitLessGrayConfig()) {
            return null;
        }
        // 排除极速借款
        if (null != req.getScene() && BooleanUtils.isTrue(LendSchemeSceneEnum.isConvenientLend(req.getScene().name()))) {
            return null;
        }
        if (null == lendRouteResp) {
            return null;
        }
        // 首次路由，le返回900009，代表用户已经发生了降额
        if (lendRouteResp.getRespCode() == 900009) {
            lendPrepositionRecordService.lendRouteNullRecordForTrialScheme(lendRouteResp.getRespCode(), lendRouteResp.getRespMsg(), req.getLoanLifeToken());
            return TryLendV2Info.builder()
                    .lendRouteErrorFlag(true)
                    .amountOverSecondReRouteFlag(true)
                    .availableMaxLend(LendAmountUtils.floorBai(lendRouteResp.getAvailableMaxLend()))
                    .build();
        }
        // 二次路由，le仍返回失败，需要更改对客话术
        if (BooleanUtils.isTrue(req.getAmountOverSecondReRouteFlag()) && 200 != lendRouteResp.getRespCode()) {
            lendPrepositionRecordService.lendRouteNullRecordForTrialScheme(lendRouteResp.getRespCode(), lendRouteResp.getRespMsg(), req.getLoanLifeToken());
            Map<String, MatchErrorCodeMsgInfo> lendV3ErrorCodeMessage = configs.getLendV3ErrorCodeMessage();
            MatchErrorCodeMsgInfo routeSecondErrorCodeMsgInfo = lendV3ErrorCodeMessage.get(LEND_AMOUNT_ROUTE_ERROR_LESS_AVAILABLE_CODE);
            return TryLendV2Info.builder()
                    .lendRouteErrorFlag(true)
                    .alertInfo(routeSecondErrorCodeMsgInfo.getAlertInfo())
                    .build();
        }
        return null;
    }
}
