package cn.caijiajia.hbloandeal.service.lendv3.coupon;

import cn.caijiajia.couponfront.common.vo.CouponInfoVo;
import cn.caijiajia.hbloandeal.common.bo.RepayDetailBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v3.CouponMarket;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponMarketStrategy;
import cn.caijiajia.hbloandeal.lend.v3.LendCouponSceneSparklingResponse;
import cn.caijiajia.hbloandeal.service.lendv4.LoanProductCdService;
import cn.caijiajia.hbloandeal.util.StringUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author: gyk
 * @describle: 借款营销优惠券管理类
 **/
@Slf4j
@Service
public class LendCouponMarketManage implements ApplicationContextAware {

    @Autowired
    private Configs configs;

    @Autowired
    private LendCouponMarketService lendCouponMarketService;

    @Autowired
    private LoanProductCdService loanProductCdService;

    private static String DEFAULT_SCENE = "defaultScene";

    public static String DEFAULT_SCENE_MESSAGE = "今日借款有机会获得提额降息";

    private static String LEND_COUPON_MARKET_ERROR_MESSAGE = "借款营销优惠券2.0异常:{}";

    public static String SPARK_LING_SCENE_TYPE = "sceneType";

    public static String SPARK_LING_COUPON_ALREADY_REDUCTION_AMOUNT = "couponAlreadyReductionAmount";

    public static String SPARK_LING_REQUEST = "couponSparklingParams";

    public static String LEND_COUPON_MARKET_RESULT = "lend_coupon_market_result";

    private ApplicationContext applicationContext;


    //借款第一步
    public CouponMarket resolveTryLendProcess(StageInfo stageInfo, Integer maxAmount, String uid, String loanLifeToken) {
        if (0 == configs.getLendCouponMarketV2TryLendGray()) {
            return null;
        }
        try {
            //获取不同客群对应话术
            CouponMarket couponMarket = lendCouponMarketService.queryFeatureHubResultByBizFlow(uid, loanLifeToken);
            if (null == couponMarket) {
                return null;
            }
            //填充最大分期
            Integer maxStage = 12;
            StageInfo.StageDetail stageDetail = Optional.ofNullable(stageInfo).map(StageInfo::getStageList).orElse(new ArrayList<>()).stream()
                    .filter(x -> BooleanUtils.isTrue(x.isEnable()))
                    .sorted(Comparator.comparing(StageInfo.StageDetail::getKey).reversed())
                    .collect(Collectors.toList()).get(0);
            if (stageDetail != null) {
                maxStage = stageDetail.getKey();
            }
            couponMarket.setStage(maxStage);
            //填充最大可借金额
            couponMarket.setLendAmount(maxAmount);
            return couponMarket;
        } catch (Exception e) {
            log.warn("借款第一步-借款营销优惠券处理异常:uid-{}", uid, e);
        }
        return null;
    }

    //试算环节-组装借款营销优惠券参数
    public LendCouponMarketStrategy buildCouponMarketParam(TryLendV2Info tryLendV2Info, List<CouponInfoVo> couponInfoVos, List<RepayDetailBo.RepayPlanInfo> plans, String uid, Integer stage, Integer lendAmount, String assetBank, String assetProductId, String bizType, String repaymentWayType, String loanLifeToken) {
        String productCd = tryLendV2Info.getProductCd();
        if (StringUtils.isBlank(productCd)) {
            productCd = loanProductCdService.buildProductCd(loanLifeToken);
        }
        return LendCouponMarketStrategy.builder()
                .couponInfoVos(couponInfoVos)
                .stage(stage)
                .uid(uid)
                .assetBank(assetBank)
                .assetProductId(assetProductId)
                .productCd(productCd)
                .repayPlanInfoList(plans)
                .stageInfo(tryLendV2Info.getStageInfo())
                .lendAmount(lendAmount)
                .maxAmount(tryLendV2Info.getAvailableMaxLend())
                .businessType(bizType)
                .repayType(repaymentWayType)
                .build();
    }

    //试算环节-借款营销优惠券开始执行
    public CouponMarket resolveTrialSchemeProcess(LendCouponMarketStrategy req) {
        //灰度外走借款营销优惠券1.0
        if (0 == configs.getLendCouponMarketV2TrialSchemeGray()) {
            return null;
        }
        //灰度内执行2.0
        CouponMarket couponMarket = null;
        try {
            couponMarket = proceed(req);
        } catch (Exception e) {
            log.warn(LEND_COUPON_MARKET_ERROR_MESSAGE, JSON.toJSONString(e));
        }
        return couponMarket;
    }

    private CouponMarket proceed(LendCouponMarketStrategy req) {
        //过滤筛选优惠券
        List<CouponInfoVo> couponInfoVos = lendCouponMarketService.filterCoupon(req.getCouponInfoVos(), req.getLendAmount(), req.getBusinessType());
        log.info("过滤筛选优惠券:{}", JSON.toJSONString(couponInfoVos));
        if (CollectionUtils.isEmpty(couponInfoVos)) {
            if (BooleanUtils.isTrue(req.getLendV5Flag())) {
                return null;
            }
            return CouponMarket.builder().message(DEFAULT_SCENE_MESSAGE).build();
        }
        //调用策略，获取优惠券后续场景
        LendCouponSceneSparklingResponse couponSceneResponse = lendCouponMarketService.queryCouponScene(couponInfoVos, req.getUid(), req.getMaxAmount(), req.getLendAmount(), req.getLoanLifeToken());
        log.info("调用策略获取场景返回:{}", JSON.toJSONString(couponSceneResponse));
        if (null == couponSceneResponse || StringUtil.isNullOrEmpty(couponSceneResponse.getSceneType())) {
            return null;
        }
        //如果是默认场景，直接返回
        if (DEFAULT_SCENE.equals(couponSceneResponse.getSceneType())) {
            if (BooleanUtils.isTrue(req.getLendV5Flag())) {
                return null;
            }
            return CouponMarket.builder().message(DEFAULT_SCENE_MESSAGE).build();
        }
        //根据场景具体去执行后续
        ILendCouponMarketManage lendCouponMarketManage = applicationContext.getBean(couponSceneResponse.getSceneType(), ILendCouponMarketManage.class);
        req.setScene(couponSceneResponse.getSceneType());
        req.setCouponSceneResponse(couponSceneResponse);
        req.setCouponInfoVos(couponInfoVos);
        return lendCouponMarketManage.executionStrategy(req);
    }


    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }
}
