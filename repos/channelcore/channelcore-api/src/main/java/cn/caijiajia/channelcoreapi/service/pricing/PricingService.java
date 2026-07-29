package cn.caijiajia.channelcoreapi.service.pricing;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.pricing.FeeType;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.pricing.IPricingDelegator;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import cn.caijiajia.channelcoreapi.util.NumberUtil;
import cn.hutool.core.collection.CollUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

import static cn.caijiajia.channelcoreapi.constants.ResponseEnum.CREDIT_ACCOUNT_PRICING_NULL;

/**
 * <pre>
 * 定价相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/1
 */
@Service("apiPricingService")
public class PricingService {

    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private UserLabelService userLabelService;
    @Autowired
    private ChannelConfigService channelConfigService;

    /**
     * 获取用户定价信息
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 用户定价信息
     */
    public UserPricingBO getUserPricingInfo(String uid, String channel) {
        LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        // 判断用户轻重资产
        final ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(uid, channel);
        if (ApiBusinessTypeEnum.API_ASSET.equals(businessType)) {
            final IPricingDelegator pricingDelegator = delegatorFactory.getDelegator(IPricingDelegator.class);
            List<UserPricingBO> userLevelPricing = pricingDelegator.getUserLevelPricing(uid, channel, lendConfig.getProductCode());
            return CollUtil.isNotEmpty(userLevelPricing) ? userLevelPricing.get(0) : null;
        }
        // TODO: 2025/3/1 轻资产
        return null;
    }

    /**
     * 获取用户真实定价利率
     *
     * @param channel 渠道
     * @param uid     用户ID
     * @param stage   期数
     * @return 真实定价利率
     */
    public BigDecimal getUserPricingInfo(String channel, String uid, Integer stage) {
        // 查询用户真实定价
        final UserPricingBO userPricingInfo = this.getUserPricingInfo(uid, channel);
        if (userPricingInfo == null || org.apache.commons.collections4.CollectionUtils.isEmpty(userPricingInfo.getStagePricingBOList())) {
            throw new ApiBizException(CREDIT_ACCOUNT_PRICING_NULL.getCode(), CREDIT_ACCOUNT_PRICING_NULL.getMsg());
        }
        return userPricingInfo.getStagePricingBOList().stream()
                .filter(stagePricingBO -> stagePricingBO.getStageNo().equals(stage))
                .filter(stagePricingBO -> FeeType.ANNUAL_FEE_RATE.getCode().equals(stagePricingBO.getFeeType()))
                .map(StagePricingBO::getFeeValue)
                .max(BigDecimal::compareTo)
                .map(it -> NumberUtil.multiply(it, new BigDecimal(100), 6))
                .orElse(null);
    }

    /**
     * 计算借款年化利率
     *
     * @param channel             渠道
     * @param uid                 用户id
     * @param stage               借款期数
     * @param channelPricingUpper 渠道定价上限
     * @return 年化利率
     */
    public BigDecimal calcLendFeeRate(String channel, String uid, Integer stage, String channelPricingUpper) {
        // 查询用户真实定价
        final BigDecimal annualFeeRate = this.getUserPricingInfo(channel, uid, stage);
        // 计算用户借款实际最大年化利率
        final BigDecimal lendFeeRate;
        if (StringUtils.isNotBlank(channelPricingUpper)) {
            final BigDecimal channelMaxLendRate = NumberUtil.val(channelPricingUpper);
            lendFeeRate = NumberUtil.min(annualFeeRate, channelMaxLendRate);
        } else {
            lendFeeRate = annualFeeRate;
        }
        return lendFeeRate;
    }

    /**
     * 计算借款年化利率
     *
     * @param annualFeeRate       用户年化利率
     * @param channelPricingUpper 渠道定价上限
     * @return 年化利率
     */
    public BigDecimal calcLendFeeRate(BigDecimal annualFeeRate, String channelPricingUpper) {
        // 计算用户借款实际最大年化利率
        final BigDecimal lendFeeRate;
        if (StringUtils.isNotBlank(channelPricingUpper)) {
            final BigDecimal channelMaxLendRate = NumberUtil.val(channelPricingUpper);
            lendFeeRate = NumberUtil.min(annualFeeRate, channelMaxLendRate);
        } else {
            lendFeeRate = annualFeeRate;
        }
        return lendFeeRate;
    }

    /**
     * 合并渠道定价
     * 年化利率 = MIN (用户真实年化利率 , 渠道定价上限)
     * 月利率 = MIN (用户真实月利率 , 渠道定价上限/12)
     *
     * @param channel            渠道
     * @param stagePricingBOList 渠道定价列表
     */
    public void mergeChannelPricing(String channel, List<StagePricingBO> stagePricingBOList) {
        final BigDecimal channelPricingUpperRate = getChannelPricingUpperRate(CollectionUtils.isEmpty(stagePricingBOList), channel);
        if (channelPricingUpperRate == null) {
            return;
        }
        for (StagePricingBO stagePricingBO : stagePricingBOList) {
            if (FeeType.ANNUAL_FEE_RATE.getCode().equals(stagePricingBO.getFeeType())) {
                stagePricingBO.setFeeValue(NumberUtil.min(stagePricingBO.getFeeValue(), channelPricingUpperRate));
            }
            if (FeeType.FEE_RATE.getCode().equals(stagePricingBO.getFeeType())) {
                stagePricingBO.setFeeValue(NumberUtil.min(stagePricingBO.getFeeValue(), NumberUtil.divide(channelPricingUpperRate, new BigDecimal(12), 6)));
            }
        }
    }

    /**
     * 合并查询信用额度渠道定价
     * 年化利率 = MIN (用户真实年化利率 , 渠道定价上限)
     * 月利率 = MIN (用户真实月利率 , 渠道定价上限/12)
     * 日利率 = MIN (用户真实日利率 , 渠道定价上限/360)
     *
     * @param channel     渠道
     * @param feeRateList 查询信用额度渠道定价列表
     */
    public void mergeQueryCreditChannelPricing(String channel, List<QueryCreditResponse.FeeRateInfo> feeRateList) {
        final BigDecimal channelPricingUpperRate = getChannelPricingUpperRate(CollectionUtils.isEmpty(feeRateList), channel);
        if (channelPricingUpperRate == null) {
            return;
        }
        for (QueryCreditResponse.FeeRateInfo feeRateInfo : feeRateList) {
            feeRateInfo.setAnnualFeeRate(NumberUtil.min(BigDecimal.valueOf(feeRateInfo.getAnnualFeeRate()), channelPricingUpperRate).floatValue());
            feeRateInfo.setFeeRate(NumberUtil.min(BigDecimal.valueOf(feeRateInfo.getFeeRate()), NumberUtil.divide(channelPricingUpperRate, new BigDecimal(12), 6)).floatValue());
            feeRateInfo.setDayFeeRate(NumberUtil.min(BigDecimal.valueOf(feeRateInfo.getDayFeeRate()), NumberUtil.divide(channelPricingUpperRate, new BigDecimal(360), 6)).floatValue());
        }
    }

    /**
     * 合并查询信用额度渠道定价
     * 年化利率 = MIN (用户真实年化利率 , 渠道定价上限)
     * 月利率 = MIN (用户真实月利率 , 渠道定价上限/12)
     *
     * @param channel         渠道
     * @param feeRateRespList 查询信用额度渠道定价列表
     */
    public void mergeCreditLimitChannelPricing(String channel, List<CreditLimitResponse.FeeRateResp> feeRateRespList) {
        final BigDecimal channelPricingUpperRate = getChannelPricingUpperRate(CollectionUtils.isEmpty(feeRateRespList), channel);
        if (channelPricingUpperRate == null) {
            return;
        }
        // 兼容渠道定价上限,重新赋值定价,取MIN(用户真实定价, 渠道定价上限)
        for (CreditLimitResponse.FeeRateResp feeRateInfo : feeRateRespList) {
            feeRateInfo.setAnnualFeeRate(NumberUtil.min(BigDecimal.valueOf(feeRateInfo.getAnnualFeeRate()), channelPricingUpperRate).floatValue());
            feeRateInfo.setFeeRate(NumberUtil.min(BigDecimal.valueOf(feeRateInfo.getFeeRate()), NumberUtil.divide(channelPricingUpperRate, new BigDecimal(12), 6)).floatValue());
        }
    }

    /**
     * 获取渠道定价上限
     *
     * @param feeRateRespList 渠道定价列表
     * @param channel         渠道
     * @return 渠道定价上限
     */
    private BigDecimal getChannelPricingUpperRate(boolean feeRateRespList, String channel) {
        if (feeRateRespList) {
            return null;
        }
        LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        final String channelPricingUpper = lendConfig.getChannelPricingUpper();
        if (StringUtils.isBlank(channelPricingUpper)) {
            return null;
        }
        return NumberUtil.divide(NumberUtil.val(channelPricingUpper), new BigDecimal(100), 6);
    }
}
