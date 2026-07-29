package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendMode;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrailActuator;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrialStatus;
import cn.caijiajia.channelcoreapi.constants.pricing.FeeType;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.caijiajia.channelcoreapi.domain.equity.EquityLendTrialBO;
import cn.caijiajia.channelcoreapi.domain.equity.LendTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.FeeCalculatorService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.equity.EquityService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.NumberUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.*;

/**
 * 借款试算相关
 *
 * @author liuchenglong
 * @date 2025-02-18 17:34
 */
@Slf4j
@Service("apiLendTrialService")
public class LendTrialService {

    @Autowired
    private UserLabelService userLabelService;
    @Autowired
    private LendEngineService lendEngineService;
    @Autowired
    LendCheckService lendCheckService;
    @Autowired
    private LendRouteService lendRouteService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private LendTrialRecordService lendTrialRecordService;
    @Autowired
    private FeeCalculatorService feeCalculatorService;
    @Autowired
    private UserService userService;
    @Autowired
    private EquityService equityService;
    @Autowired
    private PricingService pricingService;


    /**
     * 借款试算
     * 1.借款前置检查
     * 2.借款路由
     * 3.借款券检查
     * 4.借款试算
     *
     * @param lendTrialApplyBO 借款试算请求
     * @return 试算结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_TRIAL, respFunction = "fillTrackingByLendTrialResultBO")
    public LendTrialResultBO lendTrial(@TrackingParam(method = "fillTrackingByLendTrialApplyBO") LendTrialApplyBO lendTrialApplyBO) {
        LendTrialResultBO lendTrialResultBO = checkRouteAndTrial(lendTrialApplyBO);
        // 保存试算结果
        lendTrialRecordService.saveLendTrialRecord(lendTrialApplyBO, lendTrialResultBO);
        return lendTrialResultBO;
    }

    /**
     * 无uid借款试算
     *
     * @param preLendTrialApplyBO 借款试算请求
     * @return 试算结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_TRIAL, respFunction = "fillTrackingByLendTrialResultBO")
    public LendTrialResultBO lendTrialWithoutUid(@TrackingParam(method = "fillTrackingByLendTrialApplyBO") PreLendTrialApplyBO preLendTrialApplyBO) {
        String channel = preLendTrialApplyBO.getChannel();
        // 读取借款配置
        LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        // 无uid借款试算校验
        verifyLendTrialWithoutUid(preLendTrialApplyBO, lendConfig);
        // 借款试算
        LendTrialResultBO lendTrialResultBO = feeCalculatorService.loanTrial(preLendTrialApplyBO, lendConfig);
        // 获取内部用户
        final UserMapping userMapping = userService.getUserMapping(preLendTrialApplyBO.getChannel(), preLendTrialApplyBO.getCuid(), preLendTrialApplyBO.getChannelCreditSerial());
        if (userMapping != null) {
            preLendTrialApplyBO.setUid(userMapping.getUid());
            preLendTrialApplyBO.setCuid(userMapping.getCuid());
        }
        // 保存借款试算日志
        lendTrialRecordService.saveLendTrialRecord(preLendTrialApplyBO, lendTrialResultBO);
        return lendTrialResultBO;
    }

    /**
     * 无uid借款试算前置检查
     *
     * @param preLendTrialApplyBO 预借款试算请求
     * @param lendConfig          借款配置
     */
    private void verifyLendTrialWithoutUid(PreLendTrialApplyBO preLendTrialApplyBO, LendConfig lendConfig) {
        Integer amount = preLendTrialApplyBO.getAmount();
        // 金额校验
        ValidateUtil.checkArgument(amount >= lendConfig.getMinLoanAmount() && amount <= lendConfig.getMaxLoanAmount(),
                ResponseEnum.LEND_AMT_CHECK_ERROR);
        // 校验借款步长
        ValidateUtil.checkArgument(amount % lendConfig.getLoanAmountStep() == 0,
                ResponseEnum.LEND_AMT_CHECK_ERROR);
        // 期数校验
        final List<Integer> supportStageList = Optional.ofNullable(lendConfig.getLendStageList()).orElse(Lists.newArrayList());
        ValidateUtil.checkArgument(supportStageList.contains(preLendTrialApplyBO.getStage()),
                ResponseEnum.LEND_STAGE_CHECK_ERROR);
    }

    /**
     * 借款检查，借款路由，借款试算等
     *
     * @param lendTrialApplyBO 借款试算请求
     * @return 执行结果
     */
    public LendTrialResultBO checkRouteAndTrial(LendTrialApplyBO lendTrialApplyBO) {
        String channel = lendTrialApplyBO.getChannel();
        // 读取借款配置
        LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        // 内部用户判断
        String uid = lendTrialApplyBO.getUid();
        if (uid == null) {
            return LendTrialResultBO.trialFailed(LEND_TRIAL_CHECK_ERROR, USER_NOT_EXIST.getMsg());
        }
        // 业务类型判断
        ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(uid, channel);
        // 借款前置检查
        LendTrialService proxy = (LendTrialService) AopContext.currentProxy();
        LendCheckResultBO lendCheckResultBO = proxy.lendTrailFrontCheck(lendTrialApplyBO);
        if (lendCheckResultBO.isNotPass()) {
            log.warn("借款试算前置校验失败:{}", JSON.toJSONString(lendCheckResultBO));
            return LendTrialResultBO.trialFailed(LEND_TRIAL_CHECK_ERROR, lendCheckResultBO.getMsg());
        }
        // 权益校验放到上下文中
        Indicator userEquityLend = equityService.canUseEquityLend(lendTrialApplyBO.getChannel(), lendTrialApplyBO.getUid(), lendTrialApplyBO.getChannelSupportEquityLend(), lendConfig);
        lendTrialApplyBO.setUseEquityLend(userEquityLend);
        // 借款路由
        LendRouteInfoBO lendRouteInfo;
        try {
            lendRouteInfo = proxy.lendRoute(lendTrialApplyBO, lendConfig, businessType);
        } catch (Exception e) {
            log.warn("lendRoute error", e);
            return LendTrialResultBO.trialFailed(LEND_TRIAL_ROUTE_ERROR, e.getMessage());
        }
        String assetBank = lendRouteInfo.getAssetBank();
        String assetProductId = lendRouteInfo.getAssetProductId();
        // 借款试算
        LeLendSchemeTrailResultBO leLendSchemeTrailResultBO =  null;
        try {
            leLendSchemeTrailResultBO = proxy.lendTrial(lendTrialApplyBO, lendConfig, lendRouteInfo, businessType);
        } catch (Exception e) {
            log.warn("lendTrial error", e);
            LendTrialResultBO failResultBO = LendTrialResultBO.trialFailed(LEND_TRIAL_ERROR, e.getMessage());
            failResultBO.setAssetBank(assetBank)
                    .setAssetProductId(assetProductId)
                    .setLendRouteInfo(lendRouteInfo);
            return failResultBO;
        }
        // 借款试算结果
        LendTrialResultBO lendTrialResultBO = LendMapping.INSTANCE.convertToLendTrialResultBO(leLendSchemeTrailResultBO);
        String bank = Optional.ofNullable(lendConfig.getAssetBankMap())
                .map(v -> v.getOrDefault(assetBank, assetBank))
                .orElse(assetBank);
        lendTrialResultBO.setTotalStage(lendTrialApplyBO.getStage())
                .setBank(bank)
                .setLendTrialStatus(LendTrialStatus.SUCCESS)
                .setLendRouteInfo(lendRouteInfo)
                .setAssetBank(assetBank)
                .setAssetProductId(assetProductId)
                .setCode(ResponseEnum.SUCCESS)
                .setMsg(ResponseEnum.SUCCESS.getMsg());
        // 权益借款试算结果
        if (userEquityLend == Indicator.Y) {
            EquityLendTrialBO equityLendTrialBO = getEquityLendTrialInfo(lendTrialApplyBO, lendConfig, lendRouteInfo.getAssetBank(), lendRouteInfo.getAssetProductId(), businessType);
            lendTrialResultBO.setEquityLendTrialInfo(equityLendTrialBO);
            if (equityLendTrialBO == null) {
                log.error("权益借款试算结果为空");
            }
        }
        // todo bankAreas暂未设置，预期取自资金车间
        return lendTrialResultBO;
    }

    /**
     * 权益借款试算
     *
     * @param lendTrialApplyBO 借款试算请求
     * @param lendConfig       借款配置
     * @param assetBank        资金银行
     * @param assetProductId   资金产品
     * @param businessType     业务类型
     * @return 试算结果
     */
    public EquityLendTrialBO getEquityLendTrialInfo(LendTrialApplyBO lendTrialApplyBO, LendConfig lendConfig, String assetBank, String assetProductId, ApiBusinessTypeEnum businessType) {
        // 权益借款试算
        LeLendSchemeTrailResultBO leLendSchemeTrailResultBO = lendEquityTrial(lendTrialApplyBO, lendConfig, assetBank, assetProductId, businessType);
        if (leLendSchemeTrailResultBO == null){
            return null;
        }
        EquityLendTrialBO equityLendTrialBO = new EquityLendTrialBO();
        LendTrialBO lendTrialBO = LendMapping.INSTANCE.convertToLendTrialBO(leLendSchemeTrailResultBO);
        equityLendTrialBO.setLendTrialInfo(lendTrialBO);
        // 获取权益信息
        EquityInfoBO equityInfoBO = equityService.getEquityInfoBO(lendTrialApplyBO.getChannel(), lendTrialApplyBO.getUid(), lendTrialApplyBO.getAmount());
        equityLendTrialBO.setEquityInfo(equityInfoBO);
        equityLendTrialBO.setLendToken(lendTrialApplyBO.getChannelLendTrialSerial());
        return equityLendTrialBO;
    }


    /**
     * 借款前置检查-借款试算场景
     *
     * @param lendTrialApplyBO 借款试算业务对象
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_TRIAL_CHECK, respFunction = "fillTrackingByLendCheckResultBO")
    public LendCheckResultBO lendTrailFrontCheck(@TrackingParam(method = "fillTrackingByLendTrialApplyBO") LendTrialApplyBO lendTrialApplyBO) {
        LendCheckBO lendCheckBO = LendMapping.INSTANCE.convertToLendCheckBO(lendTrialApplyBO);
        return lendCheckService.lendCheck(lendCheckBO);
    }

    /**
     * 借款路由-借款试算场景
     * 调用LendEngine执行借款试算
     *
     * @param lendTrialApplyBO 借款试算业务对象
     * @param lendConfig       借款配置
     * @param businessType     业务类型
     * @return 借款路由结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_TRIAL_ROUTE)
    public LendRouteInfoBO lendRoute(@TrackingParam(method = "fillTrackingByLendTrialApplyBO") LendTrialApplyBO lendTrialApplyBO, LendConfig lendConfig, ApiBusinessTypeEnum businessType) {
        LendRouteBO lendRouteBO = LendMapping.INSTANCE.convertToLendRouteBO(lendTrialApplyBO);
        lendRouteBO.setBusinessType(businessType).setProductCode(lendConfig.getProductCode());
        return lendRouteService.lendRoute(lendRouteBO);
    }

    /**
     * 借款试算
     * 调用LendEngine执行借款试算
     *
     * @param lendTrialApplyBO 借款试算业务对象
     * @param lendConfig       借款配置
     * @param lendRouteInfo    借款路由
     * @param businessType     业务类型
     * @return 借款试算结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_TRIAL_SUBMIT)
    public LeLendSchemeTrailResultBO lendTrial(@TrackingParam(method = "fillTrackingByLendTrialApplyBO") LendTrialApplyBO lendTrialApplyBO, LendConfig lendConfig, LendRouteInfoBO lendRouteInfo, ApiBusinessTypeEnum businessType) {
        // 构建借款试算请求对象
        LendEngineLendTrialBO leLendTrialBO = LendMapping.INSTANCE.convertToLendTrialBO(lendTrialApplyBO);
        leLendTrialBO.setAssetBank(lendRouteInfo.getAssetBank())
                .setAssetProductId(lendRouteInfo.getAssetProductId())
                .setBizType(businessType.name())
                .setProductCd(lendConfig.getProductCode());
        // 借款券检查
        LendCheckResultBO couponIdCheckResult = lendCheckService.checkCouponId(lendTrialApplyBO.getCouponId(), lendTrialApplyBO.getChannel(), lendTrialApplyBO.getUid());
        if (couponIdCheckResult.isNotPass()) {
            log.warn("借款券检查失败:{}", JSON.toJSONString(couponIdCheckResult));
            leLendTrialBO.setCouponId(null);
        }
        // 借款试算
        LendEngineLendTrialBO lendEngineLendTrialBO = JSON.parseObject(JSON.toJSONString(leLendTrialBO), LendEngineLendTrialBO.class);
        LeLendSchemeTrailResultBO leLendSchemeTrailResultBO = lendEngineService.trailLendScheme(lendEngineLendTrialBO);
        if (null == leLendSchemeTrailResultBO || !leLendSchemeTrailResultBO.isSuccess()) {
            log.warn("LE借款试算失败");
            throw new ApiBizException(LEND_TRIAL_ERROR.getCode(),
                    leLendSchemeTrailResultBO != null ? leLendSchemeTrailResultBO.getRespMsg() : LEND_TRIAL_ERROR.getMsg());
        }
        return leLendSchemeTrailResultBO;
    }

    /**
     * 借款试算
     * 调用LendEngine执行借款试算
     *
     * @param lendTrialApplyBO 借款试算业务对象
     * @param lendConfig       借款配置
     * @param assetBank        资产银行
     * @param assetProductId   资产产品ID
     * @param businessType     业务类型
     * @return 借款试算结果
     */
    public LeLendSchemeTrailResultBO lendEquityTrial(LendTrialApplyBO lendTrialApplyBO, LendConfig lendConfig, String assetBank, String assetProductId, ApiBusinessTypeEnum businessType) {
        // 构建借款试算请求对象
        LendEngineLendTrialBO leLendTrialBO = LendMapping.INSTANCE.convertToLendTrialBO(lendTrialApplyBO);
        leLendTrialBO.setAssetBank(assetBank)
                .setAssetProductId(assetProductId)
                .setBizType(businessType.name())
                .setProductCd(lendConfig.getProductCode());
        LendEngineLendTrialBO lendEngineLendTrialBO = JSON.parseObject(JSON.toJSONString(leLendTrialBO), LendEngineLendTrialBO.class);
        lendEngineLendTrialBO.setSupportEquity(Boolean.TRUE);
        lendEngineLendTrialBO.setHasUsedEquity(Boolean.TRUE);
        // 借款试算
        LeLendSchemeTrailResultBO leLendSchemeTrailResultBO = lendEngineService.trailLendScheme(lendEngineLendTrialBO);
        if (null == leLendSchemeTrailResultBO || !leLendSchemeTrailResultBO.isSuccess()) {
            log.warn("LE借款试算失败");
            return null;
        }
        return leLendSchemeTrailResultBO;
    }


    /**
     * 补充借款执行方配置
     *
     * @param lendTrialApplyBO 借款试算业务对象
     * @return 借款试算业务对象
     */
    public LendTrialApplyBO fillLendTrialActuator(LendTrialApplyBO lendTrialApplyBO) {
        final LendConfig lendConfig = lendTrialApplyBO.getLendConfig();
        if (lendConfig == null) {
            return lendTrialApplyBO.setLendTrailActuator(LendTrailActuator.BY_LE);
        }
        final String channel = lendTrialApplyBO.getChannel();
        final String uid = lendTrialApplyBO.getUid();
        final Integer stage = lendTrialApplyBO.getStage();
        // 计算用户真实定价
        final BigDecimal annualFeeRate = pricingService.getUserPricingInfo(channel, uid, stage);
        // 计算借款模式
        final LendMode lendMode = lendCheckService.calcLendMode(annualFeeRate, Indicator.isTrue(lendTrialApplyBO.getChannelSupportEquityLend()), lendConfig.getChannelPricingUpper(), lendConfig.getSupportLendModelList());
        if (lendMode == null) {
            return lendTrialApplyBO.setLendTrailActuator(LendTrailActuator.BY_LE);
        }

        // 路由未成功, 调用feecalculator进行试算, 年化利率 = MIN(渠道定价上限, 用户真实定价)
        if (!Indicator.isTrue(lendTrialApplyBO.getLendRouteSuccess())) {
            log.info("渠道:{}:用户{},未路由成功, 调用feecalculator进行试算", channel, uid);
            return lendTrialApplyBO.setLendTrailActuator(LendTrailActuator.BY_SELF).setAnnualFeeRate(NumberUtil.divide(lendMode.getMaxAnnualFeeRate(), new BigDecimal(100), 6));
        }

        // 用户真实定价大于借款模式定价上限, 调用feecalculator进行试算, 年化利率 = 借款模式定价上限
        if (annualFeeRate.compareTo(lendMode.getMaxAnnualFeeRate()) > 0) {
            log.info("渠道:{}:用户{}真实定价:{}大于借款模式定价上限:{}, 调用feecalculator进行试算", channel, uid, annualFeeRate, lendMode.getMaxAnnualFeeRate());
            return lendTrialApplyBO.setLendTrailActuator(LendTrailActuator.BY_SELF).setAnnualFeeRate(NumberUtil.divide(lendMode.getMaxAnnualFeeRate(), new BigDecimal(100), 6));
        }

        return lendTrialApplyBO.setLendTrailActuator(LendTrailActuator.BY_LE);
    }

}
