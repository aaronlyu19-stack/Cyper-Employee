package cn.caijiajia.hbloandeal.service.lendv3.coupon;

import cn.caijiajia.couponfront.common.req.CouponAvailableReq;
import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.LendLocationStrategyResp;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.service.DecisionInvokeService;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.sparkling.SparklingService;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.feignclient.LECouponFeignClient;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.LEND_COUPON_MARKET_RESULT_COST;
import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.LEND_COUPON_MARKET_SCENE_COST;
import static cn.caijiajia.hbloandeal.service.lendv3.coupon.LendCouponMarketManage.*;

@Slf4j
@Service
public class LendCouponMarketService {

    /**
     * 借款营销优惠券2.0设计地址：http://wiki.caijj.net/pages/viewpage.action?pageId=157060093
     */

    @Autowired
    private SparklingService sparklingService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendV2CacheService lendV2CacheService;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private LECouponFeignClient leCouponFeignClient;

    @Resource
    private ModelMapper modelMapper;

    @Autowired
    private DecisionInvokeService decisionInvokeService;

    private static String MIN_LOAN = "minLoan";

    private static String MAX_LOAN = "maxLoan";

    private static String APPLY_TO_BIZ_TYPES = "applyToBizTypes";


    /**
     * 构建二次策略请求
     */
    public LendCouponSparklingRequest buildSparklingRequest(String scene, boolean needActualReductionByCoupon, List<RepayDetailBo.RepayPlanInfo> repayPlanInfoList, List<CouponInfoVo> reductionCouponList) {
        LendCouponSparklingRequest sparklingRequest = new LendCouponSparklingRequest();
        sparklingRequest.setSceneType(scene);
        // 获取当前试算已优惠总金额；
        if (needActualReductionByCoupon) {
            Integer actualReductionByCoupon = repayPlanInfoList.stream().mapToInt(RepayDetailBo.RepayPlanInfo::getPreferentialInt).sum();
            if (actualReductionByCoupon > 0) {
                sparklingRequest.setCouponAlreadyReductionAmount(actualReductionByCoupon);
            }
        }
        List<LendCouponSparklingRequest.CouponSparklingParam> couponSparklingParams = Lists.newArrayList();
        reductionCouponList.forEach(x -> {
            LendCouponSparklingRequest.CouponSparklingParam param = new LendCouponSparklingRequest.CouponSparklingParam();
            param.setReductionAmount(Integer.valueOf(x.getDiscountAmount()));
            param.setMaxLoan(MoneyUtil.yuan2Fen(getAmountCoupon(Lists.newArrayList(x), MAX_LOAN)));
            param.setMinLoan(MoneyUtil.yuan2Fen(getAmountCoupon(Lists.newArrayList(x), MIN_LOAN)));
            param.setEffectiveTo(x.getEffectiveTo());
            couponSparklingParams.add(param);
        });
        sparklingRequest.setCouponSparklingParams(couponSparklingParams);
        return sparklingRequest;
    }

    /**
     * 调用二次策略
     */
    public CouponMarket querySparklingResult(LendCouponMarketStrategy req, Integer lendAmount, boolean needActualReductionByCoupon, List<RepayDetailBo.RepayPlanInfo> repayPlanInfoList, List<CouponInfoVo> reductionCouponList) {
        Integer stage = req.getStage();
        String scene = req.getScene();
        String uid = req.getUid();
        String loanLifeToken = req.getLoanLifeToken();
        LendCouponSparklingRequest sparklingRequest = buildSparklingRequest(scene, needActualReductionByCoupon, repayPlanInfoList, reductionCouponList);
        Map<String, Object> factMap = Maps.newHashMap();
        factMap.put(SPARK_LING_SCENE_TYPE, sparklingRequest.getSceneType());
        factMap.put(SPARK_LING_COUPON_ALREADY_REDUCTION_AMOUNT, sparklingRequest.getCouponAlreadyReductionAmount() == null ? 0 : sparklingRequest.getCouponAlreadyReductionAmount());
        factMap.put(SPARK_LING_REQUEST, sparklingRequest.getCouponSparklingParams());
        //调用策略
        Map<String, String> bizFlowMap = configs.getLendCouponMarketV2BizFlow();
        //记录调用耗时
        long start = System.currentTimeMillis();
        LendCouponExhibitionSparklingResponse response;
        if(switchConfigService.timeBetterSwitch(SwitchConfigService.TB_COUPON_MARKET_RESULT_STRATEGY)){
            response = decisionInvokeService.handleDecisionInvoke(factMap, LendCouponExhibitionSparklingResponse.class, HbLoandealConstants.COUPON_MARKET_RESULT_STRATEGY);
        }else{
            response = sparklingService.runSparkingBizFlow(bizFlowMap.get(LEND_COUPON_MARKET_RESULT),
                    factMap, LendCouponExhibitionSparklingResponse.class, LEND_COUPON_MARKET_RESULT, uid, loanLifeToken);
        }
        if(Objects.isNull(response)){
            return null;
        }

        long end = System.currentTimeMillis();
        Map<String, Object> result = Maps.newHashMap();
        result.put("lendCouponMarketResultInterval", end - start);
        MetricsLogger.logJson(LEND_COUPON_MARKET_RESULT_COST, result);

        //后续赋值
        String discountAmountStr = StringUtil.isNotEmptyToString(MoneyUtil.fenInteger2YuanBigDecimal(response.getDiscountAmount()));
        String minLoanStr = StringUtil.isNotEmptyToString(MoneyUtil.fenInteger2YuanBigDecimal(response.getMinLoan()));
        String maxLoanStr = StringUtil.isNotEmptyToString(MoneyUtil.fenInteger2YuanBigDecimal(response.getMaxLoan()));
        String maxLendAmountStr = StringUtil.isNotEmptyToString(MoneyUtil.fenInteger2YuanBigDecimal(response.getMaxLendAmount()));
        String message = response.getMessage().replace("#discountAmount", discountAmountStr)
                .replace("#minLoan", minLoanStr)
                .replace("#maxLoan", maxLoanStr)
                .replace("#maxLendAmount", maxLendAmountStr);
        return CouponMarket.builder().message(message).lendAmount(lendAmount).stage(stage).buttonText(response.getButtonName()).build();
    }


    /**
     * 筛选有门槛的优惠券
     */
    public List<CouponInfoVo> filterNullThresholdCoupon(List<CouponInfoVo> couponInfoVos) {
        List<CouponInfoVo> resultList = Lists.newArrayList();
        for (CouponInfoVo couponInfoVo : couponInfoVos) {
            JSONObject useConditionInfo = getUseConditionInfo(couponInfoVo.getUseConditions());
            if (null == useConditionInfo) {
                continue;
            }
            if (null == useConditionInfo.get(MIN_LOAN) || null == useConditionInfo.get(MAX_LOAN)) {
                continue;
            }
            resultList.add(couponInfoVo);
        }
        return resultList;
    }


    /**
     * 筛选对应业务类型的优惠券
     */
    public List<CouponInfoVo> screenBizTypeCoupon(List<CouponInfoVo> couponInfoVos, String bizType) {
        List<CouponInfoVo> resultList = Lists.newArrayList();
        for (CouponInfoVo couponInfoVo : couponInfoVos) {
            JSONObject useConditionInfo = getUseConditionInfo(couponInfoVo.getUseConditions());
            if (null == useConditionInfo) {
                continue;
            }
            if (null == useConditionInfo.get(APPLY_TO_BIZ_TYPES)) {
                resultList.add(couponInfoVo);
                continue;
            }
            List<String> bizTypes = JSON.parseArray(JSON.toJSONString(useConditionInfo.get(APPLY_TO_BIZ_TYPES)), String.class);
            if (bizTypes.contains(bizType)) {
                resultList.add(couponInfoVo);
            }
        }
        return resultList;
    }

    /**
     * 筛选优惠券门槛金额
     */
    public Integer getAmountCoupon(List<CouponInfoVo> couponInfoVos, String type) {
        List<Integer> result = Lists.newArrayList();
        for (CouponInfoVo couponInfoVo : couponInfoVos) {
            JSONObject useConditionInfo = getUseConditionInfo(couponInfoVo.getUseConditions());
            if (null == useConditionInfo) {
                continue;
            }
            result.add((Integer) useConditionInfo.get(type));
        }
        if (MIN_LOAN.equals(type)) {
            result = result.stream().sorted(Comparator.comparingInt(Integer::intValue)).collect(Collectors.toList());
        } else {
            result = result.stream().sorted(Comparator.comparingInt(Integer::intValue).reversed()).collect(Collectors.toList());
        }
        return result.get(0);
    }

    public JSONObject getUseConditionInfo(String useConditions) {
        if (StringUtil.isNotEmpty(useConditions)) {
            JSONArray jsonArray = JSONObject.parseArray(useConditions);
            //获取用户券使用条件信息
            return (JSONObject) jsonArray.get(0);
        }
        return null;
    }

    /**
     * 优惠券列表里门槛优惠券信息
     */
    public CouponThresholdInfo getCouponThresholdInfo(List<CouponInfoVo> couponInfoVos) {
        List<CouponThresholdInfo.CouponInfo> result = Lists.newArrayList();
        for (CouponInfoVo couponInfoVo : couponInfoVos) {
            JSONObject useConditionInfo = getUseConditionInfo(couponInfoVo.getUseConditions());
            if (null == useConditionInfo) {
                continue;
            }
            CouponThresholdInfo.CouponInfo couponInfo = CouponThresholdInfo.CouponInfo.builder().
                    maxLoan((Integer) useConditionInfo.get(MAX_LOAN)).
                    minLoan((Integer) useConditionInfo.get(MIN_LOAN)).
                    couponInfoVo(couponInfoVo).build();
            result.add(couponInfo);
        }
        CouponThresholdInfo couponThresholdInfo = new CouponThresholdInfo();
        //获取优惠券列表里，最小门槛对应的优惠券
        CouponThresholdInfo.CouponInfo minCouponInfo = result.stream().sorted(Comparator.comparingInt(CouponThresholdInfo.CouponInfo::getMinLoan)).collect(Collectors.toList()).get(0);
        //根据最小门槛对应的金额，再次寻找（最小门槛相同的可能有多张）
        List<CouponThresholdInfo.CouponInfo> minThresholdCouponInfoList = result.stream().filter(x -> x.getMinLoan().equals(minCouponInfo.getMinLoan())).collect(Collectors.toList());
        List<CouponThresholdInfo.MinThresholdInfo> minThresholdInfoList = Lists.newArrayList();
        minThresholdCouponInfoList.forEach(x -> {
            minThresholdInfoList.add(CouponThresholdInfo.MinThresholdInfo.builder().minLoan(x.getMinLoan()).couponInfoVo(x.getCouponInfoVo()).build());
        });
        couponThresholdInfo.setMinThresholdInfoList(minThresholdInfoList);
        //获取优惠券列表里，最大门槛对应的优惠券
        CouponThresholdInfo.CouponInfo maxCouponInfo = result.stream().sorted(Comparator.comparingInt(CouponThresholdInfo.CouponInfo::getMaxLoan).reversed()).collect(Collectors.toList()).get(0);
        //根据最大门槛对应的金额，再次寻找（最大门槛相同的可能有多张）
        List<CouponThresholdInfo.CouponInfo> maxThresholdCouponInfoList = result.stream().filter(x -> x.getMaxLoan().equals(maxCouponInfo.getMaxLoan())).collect(Collectors.toList());
        List<CouponThresholdInfo.MaxThresholdInfo> maxThresholdInfoList = Lists.newArrayList();
        maxThresholdCouponInfoList.forEach(x -> {
            maxThresholdInfoList.add(CouponThresholdInfo.MaxThresholdInfo.builder().maxLoan(x.getMaxLoan()).couponInfoVo(x.getCouponInfoVo()).build());
        });
        couponThresholdInfo.setMaxThresholdInfoList(maxThresholdInfoList);
        return couponThresholdInfo;
    }

    public List<CouponInfoVo> filterCoupon(List<CouponInfoVo> couponInfoVos, Integer lendAmount, String bizType) {

        if (CollectionUtils.isEmpty(couponInfoVos)) {
            return null;
        }
        //筛选有门槛的优惠券
        couponInfoVos = filterNullThresholdCoupon(couponInfoVos);

        //筛选对应业务类型的优惠券
        couponInfoVos = screenBizTypeCoupon(couponInfoVos, bizType);

        //筛选可用的优惠券(当借款金额小于所有优惠券里的最小门槛，则不过滤)
        if (lendAmount < MoneyUtil.yuan2Fen(getAmountCoupon(couponInfoVos, MIN_LOAN))) {
            return couponInfoVos;
        }
        return couponInfoVos.stream().filter(x -> BooleanUtils.isTrue(x.getEffective())).collect(Collectors.toList());
    }

    //调用策略，获取优惠券后续场景
    public LendCouponSceneSparklingResponse queryCouponScene(List<CouponInfoVo> couponInfoVos, String uid, Integer maxAmount, Integer lendAmount, String loanLifeToken) {
        Integer minAmount = getAmountCoupon(couponInfoVos, MIN_LOAN);
        minAmount = MoneyUtil.yuan2Fen(minAmount);
        Integer maxCouponAmount = getAmountCoupon(couponInfoVos, MAX_LOAN);
        maxCouponAmount = MoneyUtil.yuan2Fen(maxCouponAmount);
        Map<String, Object> facts = Maps.newHashMap();
        List<Map<String, Object>> couponInfoList = Lists.newArrayList();
        couponInfoVos.forEach(x -> {
            Map<String, Object> couponInfo = Maps.newHashMap();
            couponInfo.put(MIN_LOAN, MoneyUtil.yuan2Fen(getAmountCoupon(Lists.newArrayList(x), MIN_LOAN)));
            couponInfo.put(MAX_LOAN, MoneyUtil.yuan2Fen(getAmountCoupon(Lists.newArrayList(x), MAX_LOAN)));
            couponInfo.put("couponId", x.getCouponId());
            couponInfo.put("effectiveTo", x.getEffectiveTo());
            couponInfoList.add(couponInfo);
        });
        facts.put("uid", uid);
        facts.put("availableAmount", maxAmount);
        facts.put("minLoan", minAmount);
        facts.put("maxLoan", maxCouponAmount);
        facts.put("lendAmount", lendAmount);
        facts.put("availableCouponCount", couponInfoVos.size());
        facts.put("couponInfoList", couponInfoList);
        LendCouponSceneSparklingResponse couponSceneResponse = null;
        try {
            Map<String, String> bizFlowMap = configs.getLendCouponMarketV2BizFlow();
            //记录调用耗时
            long start = System.currentTimeMillis();
            if (switchConfigService.timeBetterSwitch(SwitchConfigService.TB_COUPON_MARKET_SCENE_STRATEGY)) {
                couponSceneResponse = decisionInvokeService.handleDecisionInvoke(facts,LendCouponSceneSparklingResponse.class,HbLoandealConstants.COUPON_MARKET_SCENE_STRATEGY);
            } else {
                // 启bizflow获取营销优惠券场景策略结果
                couponSceneResponse = sparklingService.runSparkingBizFlow(bizFlowMap.get("lend_coupon_market_scene"), facts, LendCouponSceneSparklingResponse.class, "lend_coupon_market_scene", uid, loanLifeToken);
            }
            long end = System.currentTimeMillis();
            Map<String, Object> result = Maps.newHashMap();
            result.put("lendCouponMarketSceneInterval", end - start);
            MetricsLogger.logJson(LEND_COUPON_MARKET_SCENE_COST, result);
        } catch (Exception e) {
            log.warn("调用sparkling策略异常:{}", JSON.toJSONString(e));
        }
        return couponSceneResponse;
    }


    /**
     * 获取优惠券实际减免金额
     */
    public List<CouponInfoVo> queryReductionCouponList(String businessType, Integer transAmount, List<CouponInfoVo> ableCouponDomList, LendCouponMarketStrategy lendCouponMarketStrategy) {
        CouponAvailableReq req = new CouponAvailableReq();
        req.setUid(lendCouponMarketStrategy.getUid());
        req.setBusinessType(businessType);
        req.setTransAmount(transAmount);
        req.setTransStage(lendCouponMarketStrategy.getStage());
        req.setAssetBank(lendCouponMarketStrategy.getAssetBank());
        req.setAssetProductId(lendCouponMarketStrategy.getAssetProductId());
        req.setProductCd(lendCouponMarketStrategy.getProductCd());
        req.setAbleCouponDomList(ableCouponDomList);
        req.setRepaymentWayType(lendCouponMarketStrategy.getRepayType());
        req.setLoanLifeToken(lendCouponMarketStrategy.getLoanLifeToken());
        //获取优惠券减免金额
        List<CouponInfoVo> reductionCouponList = null;
        try {
            cn.caijiajia.lendengine.common.req.CouponAvailableReq couponAvailableReq
                    = modelMapper.map(req, cn.caijiajia.lendengine.common.req.CouponAvailableReq.class);
            couponAvailableReq.setHasUsedEquity(lendCouponMarketStrategy.getHasSelectedEquity());
            List<CouponInfoBo> couponInfoBoList = leCouponFeignClient.getMarketCouponInfo(couponAvailableReq);
            reductionCouponList = JSON.parseArray(JSON.toJSONString(couponInfoBoList), CouponInfoVo.class);
        } catch (Exception e) {
            log.warn("借款营销优惠券，调用couponFront异常:{}", JSON.toJSONString(e));
        }
        return reductionCouponList;
    }

    public List<CouponInfoVo> queryFeeCalculationNeedsCoupons(List<LendCouponSceneSparklingResponse.CouponSparklingRespInfo> couponSparklingRespInfoList, List<CouponInfoVo> couponInfoVos) {
        List<CouponInfoVo> resultCouponList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(couponSparklingRespInfoList)) {
            couponSparklingRespInfoList.forEach(x -> {
                couponInfoVos.forEach(y -> {
                    if (x.getCouponId().equals(y.getCouponId())) {
                        resultCouponList.add(y);
                    }
                });
            });
        }
        return resultCouponList;
    }


    public CouponMarket queryFeatureHubResultByBizFlow(String uid, String loanLifeToken) {
        Map<String, Object> facts = Maps.newHashMap();
        facts.put("uid", uid);
        LendCouponFeatureHubSparklingResponse featureHubSparklingResponse = null;
        try {
            Map<String, String> bizFlowMap = configs.getLendCouponMarketV2BizFlow();
            //记录调用耗时
            long start = System.currentTimeMillis();
            featureHubSparklingResponse = sparklingService.runSparkingBizFlow(bizFlowMap.get("lend_coupon_market_feature_hub"), facts, LendCouponFeatureHubSparklingResponse.class,
                    "lend_coupon_market_feature_hub", uid, loanLifeToken);
            long end = System.currentTimeMillis();
            lendV2CacheService.cacheLendFeatureHubTimeConsuming(ParameterThreadLocal.getRequestId(), end - start);
        } catch (Exception e) {
            log.warn("调用sparkling策略异常:{}", JSON.toJSONString(e));
        }
        if (null == featureHubSparklingResponse) {
            return null;
        }

        return CouponMarket.builder().message(featureHubSparklingResponse.getMessage()).buttonText(featureHubSparklingResponse.getButtonName()).build();
    }

}
