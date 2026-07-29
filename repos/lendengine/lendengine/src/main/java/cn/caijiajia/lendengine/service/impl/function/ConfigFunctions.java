package cn.caijiajia.lendengine.service.impl.function;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.campaignconf.common.vo.PeriodVo;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.campaignloan.common.resp.LoanPlanResp;
import cn.caijiajia.campaignloan.common.resp.RepaymentMethodResp;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.*;
import cn.caijiajia.lendengine.constant.FunSwitchCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.constants.BizDecisionGeneralEnum;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.dto.BankSelectedResult;
import cn.caijiajia.lendengine.lendcommonservice.service.function.LcConfigFunctions;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.constants.CustomerStrategyConstants;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchWithUidGrayConfig;
import cn.caijiajia.tradecommon.tradebase.inf.IFunSwitch;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.FUND_CONFIG_ASSET_BANK_AND_ID_NOT_MATCH;

/**
 * @author limingliang
 */
@Slf4j
@Component
public class ConfigFunctions {

    @Autowired
    private Configs configs;

    @Autowired
    private LcConfigFunctions lcConfigFunctions;

    @Autowired
    private FundConfigService fundConfigService;

    /**
     * 是否打开指定开关，包含uid灰度
     */
    public boolean isSwitchOnV2(IFunSwitch funSwitch, String key) {
        return LEGraySwitchUtil.isSwitchOn(funSwitch, key, configs.getFunGraySwitchNew());
    }

    /**
     * 是否打开指定开关
     */
    public boolean isSwitchOnV2(IFunSwitch funSwitch) {
        return isSwitchOnV2(funSwitch, null);
    }

    /**
     * 是否打开指定开关，包含uid灰度
     *
     * @deprecated 使用 {@link #isSwitchOn}
     */
    @Deprecated
    public boolean isSwitchOn(FunSwitchCode funSwitch, String uid) {
        return FunSwitchWithUidGrayConfig.isSwitchOn(funSwitch.getSwitch(), configs.getFunGraySwitch(), uid);
    }

    /**
     * 是否打开指定开关
     *
     * @deprecated 使用 {@link #isSwitchOn}
     */
    @Deprecated
    public boolean isSwitchOn(FunSwitchCode funSwitch) {
        return isSwitchOn(funSwitch, null);
    }

    /**
     * 判断交易码是否在降额范围内
     */
    public boolean realRiskTECodeListContains(String teFlag) {
        if (configs.getRealRiskTECodeList() != null) {
            return configs.getRealRiskTECodeList().contains(teFlag);
        }
        return false;
    }

    /**
     * 资方放款超时时间
     */
    public int bgwNotFoundMinutes() {
        Integer defaultInterval = 30;
        return Optional.ofNullable(configs.getLeTimeConfig())
                .map(LETimeConfig::getBgwNotFoundMinutes)
                .orElse(defaultInterval);
    }

    /**
     * 资方放款结果查询次数
     */
    public int bgwNotFoundTimes() {
        Integer defaultCount = 30;
        return Optional.ofNullable(configs.getLeTimeConfig())
                .map(LETimeConfig::getNotFoundTimes)
                .orElse(defaultCount);
    }

    public String convertLendSource(String lendSource, String uid) {
        return LEGraySwitchUtil.convertLendSource(lendSource, uid, configs.getFunGraySwitchNew());
    }

    public boolean isSpecialLightAsset(String bank) {
        return LendUtils.isSpecialLightAsset(bank, configs);
    }

    public boolean isDlLendAssetId(String assetId) {
        return LendUtils.isDlLendAssetId(assetId, configs);
    }

    public Integer httpClientConnectTimeout() {
        return configs.getLoanAuditSyncCallTimeConfig().getConnectTimeout();
    }

    public Integer httpClientReadTimeout() {
        return configs.getLoanAuditSyncCallTimeConfig().getReadTimeout();
    }

    /**
     * 根据资方路由结果，获取相应的资产信息
     *
     * @param routeResultKey 路由结果Key
     */
    public BankSelectedResult resolveBankSelectedResultForBankRoute(String routeResultKey, String uid) {
        BankSelectedResult result = new BankSelectedResult();
        configs.getFundsPartnerConfig().forEach((k, v) -> {
            if (StringUtils.contains(k, routeResultKey) && StringUtils.equals(v.getAssetId(), routeResultKey)) {
                result.setBank(v.getBankCode());
                result.setAssetId(v.getAssetId());
            }
        });
        if (StringUtils.isAnyBlank(result.getBank(), result.getAssetId())) {
            result.setAssetId(routeResultKey);
            result.setBank(routeResultKey);
            LELog.warn(log, null, () -> LogPayLoad.of(FUND_CONFIG_ASSET_BANK_AND_ID_NOT_MATCH.getMsg(), routeResultKey));
        }
        return result;
    }

    /**
     * 资金成本
     */
    public BigDecimal safetyCapitalIrr(String bank, String assetId) {
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(bank, assetId);
        return lendConfig.getFundBasicConfigModule().getRate();
    }

    public Integer lendPollInterval() {
        return configs.getLendPollInterval();
    }

    public PollingHoldConfig pollingHoldConfig() {
        return configs.getPollingHoldConfig();
    }

    public NetworkProxyConfig networkProxyConfig() {
        return NetworkProxyConfig.fetchAndOptimise(configs.getNetworkProxyConfig());
    }

    public LendRouteV4Config lendRouteV4Config() {
        LendRouteV4Config lendRouteV4Config = configs.getLendRouteV4Config();
        if (lendRouteV4Config == null) {
            lendRouteV4Config = new LendRouteV4Config();
        }
        lendRouteV4Config.defaultIfEmpty();
        return lendRouteV4Config;
    }

    public String safetyFetchGeneralSpStrategyKey(BizDecisionGeneralEnum bizDecisionGeneralEnum) {
        return GeneralStrategyConfig.fetchSpStrategyKey(configs.getGeneralStrategyConfig(), bizDecisionGeneralEnum)
                .orElseThrow(() -> {
                    LELog.warn(log, null, () -> ErrorRspCode.GENERAL_STRATEGY_SP_KEY_NOT_FOUND.getMsg() + " : " + bizDecisionGeneralEnum);
                    return ExceptionUtils.newClientException(ErrorRspCode.GENERAL_STRATEGY_SP_KEY_NOT_FOUND);
                });
    }


    /**
     * 从本地配置获取降级的借款营销方案
     */
    @SuppressWarnings("java:S3776")
    public CommonResp fetchCustomerStrategyV2Local(CustomerStrategyV4Req customerStrategyV4Req) {
        long minLend = Integer.MAX_VALUE;
        long globalMinLend = Integer.MAX_VALUE;
        Integer availableLimitInteger = customerStrategyV4Req.getAvailableLimitSupplier();
        Long availableLimit = TradeUtils.nvl(availableLimitInteger, 0).longValue();
        if (LendTypeCode.isPreLoan(customerStrategyV4Req.getLendType())) {
            // 预借款最大借款额为空，按照借款配置处理
            availableLimit = (long) Integer.MAX_VALUE;
        }
        List<RepaymentMethodResp> repaymentMethodResps =
                Optional.ofNullable(configs.getCampaignLoanStrategy())
                        .filter(MapUtils::isNotEmpty)
                        .map(map -> map.containsKey(customerStrategyV4Req.getBizType().name()) ?
                                MapUtils.getString(map, customerStrategyV4Req.getBizType().name()) : MapUtils.getString(map, "default"))
                        .filter(StringUtils::isNotBlank)
                        .map(json -> JSON.parseArray(json, RepaymentMethodResp.class))
                        .orElse(new ArrayList<>());

        boolean noLimit = false;
        List<RepaymentMethodResp> result = new ArrayList<>();
        for (RepaymentMethodResp repaymentMethodResp : repaymentMethodResps) {
            if (repaymentMethodResp.getRecommendedPeriodList() == null) {
                continue;
            }
            List<PeriodVo> recommendPeriodVoList = Lists.newArrayList();
            for (PeriodVo periodVo : repaymentMethodResp.getRecommendedPeriodList()) {
                if (periodVo.getLoanAmountLimitMin() == null) {
                    continue;
                }
                globalMinLend = Math.min(globalMinLend, periodVo.getLoanAmountLimitMin());
                if (availableLimit.compareTo(periodVo.getLoanAmountLimitMin()) >= 0) {
                    minLend = Math.min(minLend, periodVo.getLoanAmountLimitMin());
                    periodVo.setLoanAmountLimitMax(Math.min(periodVo.getLoanAmountLimitMax(), availableLimit));
                    recommendPeriodVoList.add(periodVo);
                }
            }
            repaymentMethodResp.setRecommendedPeriodList(recommendPeriodVoList);
            if (CollectionUtils.isNotEmpty(recommendPeriodVoList)) {
                result.add(repaymentMethodResp);
            } else {
                noLimit = true;
            }
        }

        LoanPlanResp loanPlanResp = new LoanPlanResp();
        loanPlanResp.setLoanPlan(result);
        loanPlanResp.setMinLoanAmount(calcMinLend(minLend, globalMinLend));
        if (!LendTypeCode.isPreLoan(customerStrategyV4Req.getLendType())) {
            // 预借款不返回可借金额
            loanPlanResp.setAvailableLimit(availableLimit);
        }
        Object o = JSON.toJSON(loanPlanResp);
        CommonResp commonResp = CommonResp.builder()
                .data(o)
                .build();
        if (CollectionUtils.isNotEmpty(result)) {
            commonResp.setCode(CustomerStrategyConstants.SUCCESS);
            return commonResp;
        }
        if (noLimit) {
            commonResp.setCode(CustomerStrategyConstants.FAIL_NO_LIMIT);
            return commonResp;
        }
        commonResp.setCode(CustomerStrategyConstants.FAIL_NO_CONFIG);
        return commonResp;
    }

    private long calcMinLend(long minLend, long globalMinLend) {
        if (minLend != Integer.MAX_VALUE) {
            return minLend;
        }
        if (globalMinLend != Integer.MAX_VALUE) {
            return globalMinLend;
        }
        return 0;
    }

    /**
     * 重-实时排期
     *
     * @return
     */
    public Map<String, String> getWeNaScheduleFundsLimitWithLogMonitor() {
        return lcConfigFunctions.getWeNaScheduleFundsLimitWithLogMonitor();
    }

    /**
     * 重-实时排期
     *
     * @return
     */
    public Map<String, String> getWeNaScheduleFundsLimit() {
        return lcConfigFunctions.getWeNaScheduleFundsLimit();
    }

    /**
     * 重-实时排期
     * 维纳排期兜底逻辑
     *
     * @param tcWeNaAssetMap 维纳排期
     * @return Map<String, String> 兜底后的维纳排期
     */
    public Map<String, Integer> getWeNaScheduleFundsLimitBottom(Map<String, Integer> tcWeNaAssetMap) {
        return lcConfigFunctions.weNaScheduleFundsLimitBottom(tcWeNaAssetMap);
    }
}
