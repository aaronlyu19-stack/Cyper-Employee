package cn.caijiajia.lendengine.rpcservice.pricing;

import cn.caijiajia.assemble.element.domainobj.channelcore.api.ChannelOperationManage;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.channelcoreconfig.common.api.ChannelCoreApiConfigRetriever;
import cn.caijiajia.channelcoreconfig.common.api.enums.ConfigKeyEnum;
import cn.caijiajia.channelcoreconfig.common.api.req.ChannelApiConfigObtainReq;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.lendapply.service.loancore.dto.FeeRateProxyInfo;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.annotations.VisibleForTesting;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * UserLevel 决定不同的定价，UserLevel本身是独立配置的
 * uid + productCd 关联 UserLevel
 *
 * @author limingliang
 */
@Slf4j
@Service
public class LoanCorePricingProxyService {

    @Autowired
    private PricingFeignClient pricingFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private ChannelCoreApiConfigRetriever apiConfigRetriever;

    @Autowired
    private FundConfigService fundConfigService;

    @VisibleForTesting
    static String precisionFeeValueOf(String feeValue) {
        return new BigDecimal(feeValue).multiply(new BigDecimal(100))
                .setScale(8, RoundingMode.HALF_UP)
                .stripTrailingZeros()
                .toPlainString();
    }

    /**
     * 获取年化费率
     *
     * @param uid        用户uid
     * @param productCd  产品
     * @param stageNo    分期
     * @param lendSource 借款来源
     * @param usedEquity 是否使用权益
     * @param equityType
     * @param bank
     * @param assetId
     * @return 年化费率
     */
    public String safetyFetchAnnualFeeRate(String uid,
                                           String productCd,
                                           Integer stageNo,
                                           String lendSource,
                                           Boolean usedEquity,
                                           String equityType,
                                           String bank,
                                           String assetId) {

        // 获取权益利率
        if (EquitySystemRpcService.isFeePackageProduct(equityType) && BooleanUtils.isTrue(usedEquity)) {
            String feeRate = safetyFetchEquityFeeRate(uid, lendSource, bank, assetId);
            if (StringUtils.isNotBlank(feeRate)) {
                return feeRate;
            }
        }
        // 如果是 CLAUDECODE 渠道的借款，利率返回配置的利率
        String channelPricing = null;
        if (LendSourceService.isClaudeCode(lendSource) && configs.getChannelPricingMapping().containsKey(lendSource)) {
            channelPricing = configs.getChannelPricingMapping().get(lendSource);
        }

        // 获取风险定价
        String riskPricing = safetyFetchRiskPricing(uid, productCd, stageNo, lendSource);
        // 返回渠道定价和风险定价的较小值
        return StringUtils.isNotBlank(channelPricing) && channelPricing.compareTo(riskPricing) <= 0
                ? channelPricing : riskPricing;

    }

    /**
     * 获取权益利率
     *
     * @param uid        用户id
     * @param lendSource 借款来源
     * @param bank       资方
     * @param assetId    资金包
     * @return 权益利率
     */
    public String safetyFetchEquityFeeRate(String uid, String lendSource, String bank, String assetId) {
        //如果api使用权益 则从channelconfig取api权益定价
        if (LendSourceService.isApi(lendSource)) {
            return safetyFetchApiPricing(lendSource);
        }
        if (StringUtils.isBlank(bank) || StringUtils.isBlank(assetId)) {
            LELog.warn(log, null ,() -> LogPayLoad.of("资金包为空", uid, lendSource));
            String preUid = ParameterThreadLocal.getUid();
            ParameterThreadLocal.setUid(uid);
            EquityConf equityConf = configs.getEquityHoldConf();
            ParameterThreadLocal.setUid(preUid);
            return equityConf.getEquityRate();
        }
        // 从资金配置中心获取对客利率
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assetId);
        if (lendConfig == null || lendConfig.getFundBasicConfigModule() == null
                || lendConfig.getFundBasicConfigModule().getCustomerRateCap() == null) {
            LELog.warn(log, null ,() -> LogPayLoad.of("资金配置中心资金包对客利率配置缺失，使用权益利率配置兜底", bank, assetId));
            String preUid = ParameterThreadLocal.getUid();
            ParameterThreadLocal.setUid(uid);
            EquityConf equityConf = configs.getEquityHoldConf();
            ParameterThreadLocal.setUid(preUid);
            return equityConf.getEquityRate();
        }
        // 返回资金配置中心的对客利率（BigDecimal转String）
        return lendConfig.getFundBasicConfigModule().getCustomerRateCap().toPlainString();
    }

    //获取api渠道的定价
    private String safetyFetchApiPricing(String lendSource) {
        ChannelApiConfigObtainReq req = new ChannelApiConfigObtainReq()
                .setChannelCode(LendSourceService.getChannel(lendSource))
                .setConfigKey(ConfigKeyEnum.OPERATION_MANAGE);
        ChannelOperationManage channelOperationManage =
                JSON.parseObject(JSON.toJSONString(apiConfigRetriever.retrieveConfig(req)), ChannelOperationManage.class);
        //判断配置不为空
        if (channelOperationManage != null &&
                channelOperationManage.getEquityManageModule() != null &&
                channelOperationManage.getEquityManageModule().getAnnualFeeRate() != null) {
            return channelOperationManage.getEquityManageModule().getAnnualFeeRate().toString();
        } else {
            //如果api配置为空 则返回默认定价
            LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.TARGET_FEE_RATE_NOT_FOUND.getMsg(), lendSource));
            EquityConf equityConf = new EquityConf();
            return equityConf.getEquityRate();
        }
    }

    /**
     * 获取风控费率
     *
     * @param uid        用户uid
     * @param productCd  产品
     * @param stageNo    分期
     * @param lendSource 借款来源
     * @return 风控费率
     */
    public String safetyFetchRiskPricing(String uid, String productCd, Integer stageNo, String lendSource) {
        FeeRateProxyInfo feeRateProxyInfo = queryPricing(uid, productCd, lendSource);
        return feeRateProxyInfo.findByFeeType(String.valueOf(stageNo), FeeRateType.ANNUAL_FEE_FATE)
                .map(FeeRateProxyInfo.StagePricingBo::getFeeValue)
                .orElseThrow(() -> {
                    LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.TARGET_FEE_RATE_NOT_FOUND.getMsg(), uid + ", " + productCd + ", " + stageNo));
                    return ExceptionUtils.newClientException(ErrorRspCode.TARGET_FEE_RATE_NOT_FOUND);
                });
    }

    /**
     * 获取风控费率
     *
     * @param uid        用户uid
     * @param productCd  产品
     * @param lendSource 借款来源
     * @return 风控费率
     */
    public String safetyFetchRiskPricingFirstStage(String uid, String productCd, String lendSource) {
        FeeRateProxyInfo feeRateProxyInfo = queryPricing(uid, productCd, lendSource);
        return feeRateProxyInfo.getStagePricingBoList().stream()
                .filter(item -> StringUtils.equals(FeeRateType.ANNUAL_FEE_FATE, item.getFeeType()))
                .findFirst()
                .map(FeeRateProxyInfo.StagePricingBo::getFeeValue)
                .orElseThrow(() -> {
                    LELog.warn(log, null, () -> LogPayLoad.of(ErrorRspCode.TARGET_FEE_RATE_NOT_FOUND.getMsg(), uid + ", " + productCd));
                    return ExceptionUtils.newClientException(ErrorRspCode.TARGET_FEE_RATE_NOT_FOUND);
                });
    }

    public FeeRateProxyInfo queryPricing(String uid, String productCd, String lendSource) {
        Args.notBlank(uid, "uid");
        Args.notBlank(productCd, "productCd");
        Args.notNull(lendSource, "lendSource");

        UserPricingGetReq pricingGetReq = UserPricingGetReq.builder()
                .uid(uid)
                .productCd(productCd)
                .channel(LendSourceService.getChannel(lendSource))
                .build();
        List<UserLevelPricingBo> userLevelPricingBoList = pricingFeignClient.queryUserLevelPricing(pricingGetReq);
        if (CollectionUtils.isEmpty(userLevelPricingBoList)) {
            return FeeRateProxyInfo.instanceEmpty();
        }
        return buildByUserLevelPricingBo(userLevelPricingBoList.get(0));
    }

    private FeeRateProxyInfo buildByUserLevelPricingBo(UserLevelPricingBo bo) {
        List<StagePricingBo> stagePricingBoList = bo.getStagePricingBoList();
        if (CollectionUtils.isEmpty(stagePricingBoList)) {
            return FeeRateProxyInfo.instanceEmpty();
        }
        FeeRateProxyInfo feeRateProxyInfo = new FeeRateProxyInfo();
        List<FeeRateProxyInfo.StagePricingBo> stagePricingBoRespList = stagePricingBoList.stream().map(item -> {
            if (StringUtils.isBlank(item.getFeeType()) || item.getFeeValue() == null) {
                return null;
            }
            FeeRateProxyInfo.StagePricingBo stagePricingBo = new FeeRateProxyInfo.StagePricingBo();
            stagePricingBo.setStageNo(item.getStageNo());
            stagePricingBo.setFeeType(item.getFeeType());
            stagePricingBo.setFeeValue(precisionFeeValueOf(item.getFeeValue() + ""));
            return stagePricingBo;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        feeRateProxyInfo.setStagePricingBoList(stagePricingBoRespList);
        return feeRateProxyInfo;
    }
}
