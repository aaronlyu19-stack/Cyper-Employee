package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.lend.LendMode;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCheckResultBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountCheckService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.riskbizcore.RiskBizCoreService;
import cn.caijiajia.channelcoreapi.service.user.UserCheckService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.*;

/**
 * 借款校验相关
 *
 * @author liuchenglong
 * @date 2025-02-18 17:02
 */
@Slf4j
@Service("apiLendCheckService")
public class LendCheckService {

    @Autowired
    private UserService userService;

    @Autowired
    private UserCheckService userCheckService;

    @Autowired
    private RiskAccountService riskAccountService;

    @Autowired
    private RiskAccountCheckService riskAccountCheckService;

    @Autowired
    private ChannelConfigService channelConfigService;

    @Autowired
    private RiskBizCoreService riskBizCoreService;

    @Autowired
    private LendEngineService lendEngineService;

    @Autowired
    private PricingService pricingService;

    /**
     * 借款前置检查-借款提交场景
     *
     * @param lendCheckBO 借款前置检查参数
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_CHECK, respFunction = "fillTrackingByLendCheckResultBO")
    public LendCheckResultBO lendSubmitFrontCheck(@TrackingParam(method = "fillTrackingByLendCheckBO") LendCheckBO lendCheckBO) {
        return this.lendCheck(lendCheckBO);
    }

    /**
     * 借款前置检查
     *
     * @param lendCheckBO 借款前置检查参数
     * @return 检查结果
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_FRONT_CHECK, respFunction = "fillTrackingByLendCheckResultBO")
    public LendCheckResultBO lendFrontCheck(@TrackingParam(method = "fillTrackingByLendCheckBO") LendCheckBO lendCheckBO) {
        return this.lendCheck(lendCheckBO);
    }

    /**
     * 借款前置检查
     *
     * @param lendCheckBO 借款前置检查参数
     * @return 检查结果
     */
    public LendCheckResultBO lendCheck(LendCheckBO lendCheckBO) {
        String uid = lendCheckBO.getUid();
        String channel = lendCheckBO.getChannel();
        LendConfig lendConfig = channelConfigService.getLendConfig(channel);

        // =============== 获取并校验数禾uid ===============
        if (StringUtils.isBlank(uid)) {
            return LendCheckResultBO.notPass(USER_NOT_EXIST);
        }

        // =============== 检查用户状态 ===============
        Indicator userStatusIsClosed = userCheckService.userStatusIsClosed(uid, channel);
        if (userStatusIsClosed.isTrue()) {
            return LendCheckResultBO.notPass(USER_STATUS_CHECK_ERROR);
        }

        // =============== 检查账户状态 ===============
        RiskAccountLimitBO riskAccountLimit = riskAccountService.queryRiskAccountLimit(channel, uid);
        RiskAccountCheckResultBO riskAccountCheckResultBO = riskAccountCheckService.checkRiskAccount(riskAccountLimit);
        if (riskAccountCheckResultBO.isNotPass()) {
            return LendMapping.INSTANCE.convertToLendCheckResultBO(riskAccountCheckResultBO);
        }

        // =============== 检查借款金额 ===============
        Integer riskAvailableAcl = riskAccountLimit.getRiskAvailableAcl();
        LendCheckResultBO checkLendAmountResult = this.checkLendAmount(lendCheckBO.getAmount(), riskAvailableAcl, lendConfig);
        if (checkLendAmountResult.isNotPass()) {
            return checkLendAmountResult;
        }

        // =============== 检查借款期数 ===============
        Integer stage = lendCheckBO.getStage();
        if (stage != null && !this.supportStageList(channel, uid, lendConfig).contains(stage)) {
            // 不支持的借款期数
            return LendCheckResultBO.notPass(LEND_STAGE_CHECK_ERROR);
        }

        // =============== 检查放款中订单 ===============
        if (CollectionUtils.isNotEmpty(lendEngineService.queryLendingOrder(uid, channel))) {
            // 存在放款中订单
            return LendCheckResultBO.notPass(EXIST_LENDING_LOAN);
        }
        Integer availableLimit = riskAccountLimit.getRiskAvailableAcl();
        Integer creditLimit = riskAccountLimit.getRiskCreditAcl();
        log.info("借款检查通过, uid:{}, channel:{}, availableLimit:{}, creditLimit:{}",
                uid, channel, availableLimit, creditLimit);

        return LendCheckResultBO.pass()
                .setAvailableLimit(availableLimit)
                .setCreditLimit(creditLimit);
    }

    /**
     * 借款金额校验
     *
     * @param amount     借款金额
     * @param lendConfig 渠道借款配置
     * @return true-通过，false-不通过
     */
    public boolean checkLoanAmount(int amount, LendConfig lendConfig) {
        return Objects.nonNull(lendConfig)
                && amount >= lendConfig.getMinLoanAmount()
                && amount <= lendConfig.getMaxLoanAmount();
    }

    /**
     * 获取支持期数
     * 1. 借款配置支持期数列表
     * 2. 风险支持期数列表
     * 3. 并集
     *
     * @param channel    渠道
     * @param uid        用户id
     * @param lendConfig 借款配置
     * @return 支持期数列表
     */
    public List<Integer> supportStageList(String channel, String uid, LendConfig lendConfig) {
        // 查询风险支持期数
        final List<Integer> riskAvailablePeriodList = riskBizCoreService.riskAvailablePeriod(uid, channel);
        return lendConfig.getLendStageList().stream()
                .filter(stage -> CollectionUtils.isEmpty(riskAvailablePeriodList) || riskAvailablePeriodList.contains(stage))
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 借款金额校验
     *
     * @param amount           借款金额
     * @param riskAvailableAcl 账户可用额度
     * @param lendConfig       借款配置
     * @return 校验结果
     */
    public LendCheckResultBO checkLendAmount(Integer amount, Integer riskAvailableAcl, LendConfig lendConfig) {
        if (amount == null) {
            return LendCheckResultBO.notPass(PARAM_ERROR, "借款金额不能为空");
        }
        if (riskAvailableAcl == null || amount > riskAvailableAcl) {
            // 账户可用额度不足
            return LendCheckResultBO.notPass(CREDIT_LIMIT_NOT_ENOUGH).setAvailableLimit(riskAvailableAcl);
        }
        if (!checkLoanAmount(amount, lendConfig)) {
            // 不支持的借款金额
            return LendCheckResultBO.notPass(LEND_AMT_CHECK_ERROR);
        }
        return LendCheckResultBO.pass();
    }

    /**
     * 借款券校验
     *
     * @param couponId 优惠券ID
     * @param channel  渠道
     * @param uid      用户uid
     */
    public LendCheckResultBO checkCouponId(String couponId, String channel, String uid) {
        // todo 优惠券校验
        return new LendCheckResultBO().setPassCheck(true);
    }

    public void checkAndQueryRightInfo(LendSubmitBO lendSubmitBO) {
        // 如果token为空，就查询缓存
//        token不存在就报错
        // 根据token查询权益信息
    }

    /**
     * 检测借款模式是否支持
     *
     * @param channel          渠道
     * @param uid              用户id
     * @param stage            借款期数
     * @param lendConfig       借款配置
     * @param chooseEquityLend 是否选择权益借款
     * @return true-支持，false-不支持
     */
    public LendCheckResultBO checkLendMode(String channel, String uid, Integer stage, LendConfig lendConfig, Boolean chooseEquityLend) {
        if (lendConfig == null || CollectionUtils.isEmpty(lendConfig.getSupportLendModelList())) {
            return LendCheckResultBO.pass();
        }
        // 计算借款模式, 无支持的借款模式拦截
        final LendMode lendMode = this.calcLendMode(channel, uid, stage, chooseEquityLend, lendConfig.getChannelPricingUpper(), lendConfig.getSupportLendModelList());
        if (lendMode == null) {
            return LendCheckResultBO.notPass(LEND_MODE_NOT_SUPPORT);
        }

        return LendCheckResultBO.pass();
    }

    /**
     * 计算借款模式
     *
     * @param channel                  渠道
     * @param uid                      用户ID
     * @param stage                    借款期数
     * @param channelSupportEquityLend 渠道支持等额本息
     * @param channelPricingUpper      渠道定价上限
     * @param supportLendModelList     支持的借款模式列表
     * @return 借款模式
     */
    public LendMode calcLendMode(String channel, String uid, Integer stage, Boolean channelSupportEquityLend, String channelPricingUpper, List<LendMode> supportLendModelList) {
        if (CollectionUtils.isEmpty(supportLendModelList)) {
            return null;
        }
        // 计算借款定价
        final BigDecimal lendFeeRate = pricingService.calcLendFeeRate(channel, uid, stage, channelPricingUpper);
        // 根据借款定价和是否选择权益 确定借款模式
        return LendMode.getByMaxAnnualFeeRate(lendFeeRate, channelSupportEquityLend, supportLendModelList);
    }

    /**
     * 计算借款模式
     *
     * @param annualFeeRate            借款年化利率
     * @param channelSupportEquityLend 渠道支持等额本息
     * @param supportLendModelList     支持的借款模式列表
     * @param channelPricingUpper      渠道定价上限
     * @return 借款模式
     */
    public LendMode calcLendMode(BigDecimal annualFeeRate, Boolean channelSupportEquityLend, String channelPricingUpper, List<LendMode> supportLendModelList) {
        if (CollectionUtils.isEmpty(supportLendModelList)) {
            return null;
        }
        // 计算借款定价
        final BigDecimal lendFeeRate = pricingService.calcLendFeeRate(annualFeeRate, channelPricingUpper);
        // 根据借款定价和是否选择权益 确定借款模式
        return LendMode.getByMaxAnnualFeeRate(lendFeeRate, channelSupportEquityLend, supportLendModelList);
    }

}
