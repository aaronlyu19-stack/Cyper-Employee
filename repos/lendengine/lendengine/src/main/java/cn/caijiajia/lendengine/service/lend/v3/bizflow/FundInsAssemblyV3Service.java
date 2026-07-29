package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.bo.RepayTypeBoV3;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.trial.resolver.HeavyTrialV2Resolver;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.BizFlowExceptionUtil;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Utils;
import cn.caijiajia.lendengine.util.EnumUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class FundInsAssemblyV3Service extends BizFlowLendService {

    @Autowired
    PostFundAdV3Service postFundAdV3Service;

    @Autowired
    private FundConfigService fundConfigService;

    @Autowired
    private EquityService equityService;

    @Autowired
    private LoanCorePricingProxyService loanCorePricingProxyService;

    @Autowired
    private HeavyTrialV2Resolver heavyTrialV2Resolver;

    @Override
    public String getBizNodeName() {
        return "资金验单";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        String assetId = context.getLendRouteV3Resp().getAssetProductId();
        String assetBank = context.getFundInfoV3().getAssetIdWithBankDict().get(assetId);
        if (StringUtils.isEmpty(assetBank)) {
            LELog.warn(log, null, () -> ErrorRspCode.STRATEGY_RESULT_ERROR.getMsg() + " : " + assetId);
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.STRATEGY_RESULT_ERROR);
        }
        buildResp(context, assetId, assetBank);
        return createSuccessProcessResult();
    }

    /**
     * 构建响应
     *
     * @param context       借款路由上下文
     * @param assetId       资金包id
     * @param assetBank     资金方bank
     */
    private void buildResp(LendRouteContextV3 context, String assetId, String assetBank) {
        context.getLendRouteV3Resp().setAssetBank(assetBank);
        context.getFundInfoV3().setProcessAfterAdmission(Collections.singletonList(context.getFundInfoV3().getAssetIdWithBankAssetIdDict().get(assetId)));
        postFundAdV3Service.buildStage(context);
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(assetBank, assetId);
        // 构建productCd和还款方式对应关系
        buildRepayTypeProductCdMap(context, lendConfig);
        // 构建还款方式
        LendRouteV3Utils.buildFundRepayTypesByProductCd(context, fundConfigService);
        context.getLendRouteV3Resp().setMaxLend(context.getFundInfoV3().getAssetMaxLendLimit());
        context.getLendRouteV3Resp().setMinLend(context.getFundInfoV3().getAssetMinLendLimit());
        buildStage(context);
        buildRepay(context);
        context.getLendRouteV3Resp().setRepayTypList(context.getFundInfoV3().getAssetRepayTypes());
        context.getLendRouteV3Resp().setStageList(context.getFundInfoV3().getAssetStages());
        // 构建权益信息
        buildEquityInfo(context, lendConfig);
    }

    /**
     * 构建权益信息
     *
     * @param context       借款路由上下文
     * @param lendConfig    借款配置
     */
    private void buildEquityInfo(LendRouteContextV3 context, FundConfigLendConfig lendConfig) {
        LendRouteV3Bo lendRouteBoV3 = context.getLendRouteBoV3();
        // 1. 判断当前借款是否支持权益
        boolean isHitEquityFlag = equityService.isHitEquityFlag(lendRouteBoV3.getUid(), lendRouteBoV3.getBizSerial(),
                lendRouteBoV3.getLendSource(), lendRouteBoV3.isSupportEquity());
        LendRouteV3Resp lendRouteV3Resp = context.getLendRouteV3Resp();
        // 2. 判断资方是否支持权益
        boolean assetSupportBenefit = Optional.ofNullable(lendConfig)
                .map(FundConfigLendConfig::getLendSparklingModule)
                .map(module -> BooleanUtils.isTrue(module.getSupportBenefits()))
                .orElse(false);
        // 3. 构建权益信息，是否支持权益和权益对客利率
        boolean canUseEquity = isHitEquityFlag && assetSupportBenefit;
        lendRouteV3Resp.setCanUseEquity(canUseEquity);
        if (canUseEquity) {
            String equityFeeRate = loanCorePricingProxyService.safetyFetchEquityFeeRate(context.getLendRouteBoV3().getUid(),
                    context.getLendRouteBoV3().getLendSource(), lendRouteV3Resp.getAssetBank(), lendRouteV3Resp.getAssetProductId());
            lendRouteV3Resp.setEquityCustomerRate(heavyTrialV2Resolver.calIRRPreposition(new BigDecimal(equityFeeRate)));
        }
    }

    /**
     * 构建还款方式和productCd的对应关系（遍历）
     *
     * @param context       路由上下文
     * @param lendConfig    借款配置
     */
    private void buildRepayTypeProductCdMap(LendRouteContextV3 context, FundConfigLendConfig lendConfig) {
        if (ObjectUtils.isEmpty(lendConfig)) {
            BizFlowExceptionUtil.throwException(context, ErrorRspCode.FUNDS_CONFIG_INFO);
        }
        BizTypeCode bizTypeCode = EnumUtils.safetyConvert(BizTypeCode.class, context.getLendRouteBoV3().getBizType());
        Map<String, String> repayTypeProductCdMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        List<String> supportProducts = JSON.parseArray(lendConfig.getFundBasicConfigModule().getFinancialProducts()).toJavaList(String.class);
        for (RepaymentEnum repayType : RepaymentEnum.values()) {
            String bizTypeTag = repayType.name();
            if (repayType == RepaymentEnum.ANY_REPAY) {
                bizTypeTag = BizTypeTagCode.ANY_REPAY.getTag();
            } else if (repayType == RepaymentEnum.FREE_REPAY) {
                bizTypeTag = BizTypeTagCode.FREE_REPAY.getTag();
            }
            String productCd = null;
            try {
                productCd = BizTypeToProductCdConverter.calcProductCd(null, bizTypeCode, null, bizTypeTag, context.getLendRouteBoV3().getLendSource());
            } catch (Exception e) {
                LELog.warn(log, e, () -> String.format("%s产品不支持%s", bizTypeCode.name(), repayType.name()));
                continue;
            }
            if (supportProducts.contains(productCd)) {
                repayTypeProductCdMap.put(repayType.name(), productCd);
            }
        }
        // 如果包含灵活还款，去除随借随还
        if (repayTypeProductCdMap.containsKey(RepaymentEnum.FREE_REPAY.name())) {
            repayTypeProductCdMap.remove(RepaymentEnum.ANY_REPAY.name());
        }
    }

    private void buildRepay(LendRouteContextV3 context) {
        boolean defaultFlag = false;
        Map<String, String> repayTypeProductCdMap = context.getLendRouteBoV3().fetchRepayTypeProductCdMap();
        if (!CollectionUtils.isEmpty(context.getFundInfoV3().getAssetRepayTypes())) {
            Iterator<RepayTypeBoV3> iterator = context.getFundInfoV3().getAssetRepayTypes().iterator();
            while (iterator.hasNext()) {
                RepayTypeBoV3 repayTypeBoV3 = iterator.next();
                String repayType = repayTypeBoV3.getRepayTypCode();
                String productCd = repayTypeProductCdMap.get(repayType);
                if (StringUtils.isBlank(productCd)) {
                    iterator.remove();
                    continue;
                }
                repayTypeBoV3.setProductCd(productCd);
                repayTypeBoV3.setEnable(true);
                boolean fix = Optional.ofNullable(context.getLendRouteBoV3().getRepayType()).map(type -> type.equals(repayType))
                        .orElse(false);
                if (fix) {
                    defaultFlag = true;
                }
                repayTypeBoV3.setDefaultRepay(fix);
                repayTypeBoV3.setStageBoV3List(context.getFundInfoV3().getAssetStages());
            }
            if (!defaultFlag) {
                context.getFundInfoV3().getAssetRepayTypes().get(0).setDefaultRepay(true);
            }
        }
    }

    private void buildStage(LendRouteContextV3 context) {
        boolean defaultFlag = false;
        if (!CollectionUtils.isEmpty(context.getFundInfoV3().getAssetStages())) {
            for (StageBoV3 s : context.getFundInfoV3().getAssetStages()) {
                s.setEnable(true);
                boolean fix = Optional.ofNullable(context.getLendRouteBoV3().getStage()).map(stage -> stage.equals(s.getStage())).orElse(false);
                if (fix) {
                    defaultFlag = true;
                }
                s.setDefaultStage(fix);
            }
            if (!defaultFlag) {
                context.getFundInfoV3().getAssetStages().get(0).setDefaultStage(true);
            }
        }
    }
}
