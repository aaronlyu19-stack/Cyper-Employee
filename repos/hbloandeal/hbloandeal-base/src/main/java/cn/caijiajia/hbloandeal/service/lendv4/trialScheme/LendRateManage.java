package cn.caijiajia.hbloandeal.service.lendv4.trialScheme;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.CouponBuildInfo;
import cn.caijiajia.hbloandeal.bo.configs.MoreThanRateConfig;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.constant.LendRateShowTypeEnum;
import cn.caijiajia.hbloandeal.common.enums.LendRatePositionEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.CouponDto;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.RaiseWithReductionBo;
import cn.caijiajia.hbloandeal.service.LogMonitorService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.trialscheme.TrialSchemeV2Service;
import cn.caijiajia.hbloandeal.service.lendv3.FeatureHubLendService;
import cn.caijiajia.hbloandeal.util.MoneyUtils;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.hbloandeal.bo.preloan.constant.PreLoanConstant.ANNUAL_DF;
import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.LEND_RATE_MORE_THAN_USER_ORDER;
import static cn.caijiajia.hbloandeal.common.LogMonitorUtil.LEND_RATE_MORE_THAN_USER_REAL;
import static cn.caijiajia.hbloandeal.common.constants.HbLoandealConstants.*;

/**
 * 借款4.0 利率管理类
 *
 * @author: gyk
 **/
@Slf4j
@Service
public class LendRateManage {

    @Autowired
    private Configs configs;

    @Resource
    private TrialSchemeV2Service trialSchemeV2Service;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private FeatureHubLendService featureHubLendService;

    @Autowired
    private LogMonitorService logMonitorService;

    @Autowired
    private LendSchemeConfigs schemeConfigs;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private LendV2CacheService cacheService;


    /**
     * 利率展示管理
     *
     * @param lendV5Flag           借款5.0标识
     * @param tryLendV2Info        借款第一步返回信息
     * @param raiseWithReductionBo 提额降息信息
     * @param assetBank            资方信息
     * @param assetId              资金包id
     * @param stageNo              期限
     * @param lendSchemeTrailResp  le返回的试算信息
     * @param couponBuildInfo      优惠券信息
     * @param req                  试算请求参数
     * @return 对客利率展示返回
     */
    public LendRateManageResp lendRateManage(Boolean lendV5Flag, TryLendV2Info tryLendV2Info, RaiseWithReductionBo raiseWithReductionBo, String assetBank, String assetId, Integer stageNo, LendSchemeTrailResp lendSchemeTrailResp, CouponBuildInfo couponBuildInfo, TrialSchemeV2Req req) {
        //轻资产走原逻辑
        MoreThanRateConfig moreThanRateConfig = configs.getMoreThanRateConfig();
        if (StringUtils.isNotEmpty(assetBank) && assetBankConfigService.isLightAssetBank(assetBank)) {
            return LendRateManageResp.builder()
                    .rateInfo(trialSchemeV2Service.buildLightRateInfo(moreThanRateConfig, assetBank, stageNo, raiseWithReductionBo, lendSchemeTrailResp, req.getLoanLifeToken()))
                    .build();
        }
        //重资产原逻辑
        if (0 == configs.getLendRateGrayConfig()) {
            return LendRateManageResp.builder()
                    .rateInfo(trialSchemeV2Service.buildHeavyRateInfo(tryLendV2Info, moreThanRateConfig, assetBank, stageNo, lendSchemeTrailResp))
                    .build();
        }
        try {
            return lendRateHeavy(lendV5Flag, assetBank, assetId, stageNo, lendSchemeTrailResp, couponBuildInfo, req, tryLendV2Info);
        } catch (Exception e) {
            log.error("重资产利率新流程处理异常", e);
            return LendRateManageResp.builder()
                    .rateInfo(trialSchemeV2Service.buildHeavyRateInfo(tryLendV2Info, moreThanRateConfig, assetBank, stageNo, lendSchemeTrailResp))
                    .build();
        }
    }


    /**
     * 重资产-利率展示处理
     *
     * @param lendV5Flag          借款5.0标识
     * @param assetBank           资方信息
     * @param stageNo             期限
     * @param lendSchemeTrailResp le返回的试算信息
     * @param couponBuildInfo     优惠券信息
     * @param req                 试算请求
     * @return 对客利率展示返回
     */
    private LendRateManageResp lendRateHeavy(Boolean lendV5Flag, String assetBank, String assetId, Integer stageNo, LendSchemeTrailResp lendSchemeTrailResp, CouponBuildInfo couponBuildInfo, TrialSchemeV2Req req,TryLendV2Info tryLendV2Info) {
        BigDecimal lendRateIRRPreposition = lendSchemeTrailResp.getLendRateIRRPreposition() == null ? BigDecimal.ZERO : lendSchemeTrailResp.getLendRateIRRPreposition();
        BigDecimal realAnnualFeeRate = lendSchemeTrailResp.getRealAnnualFeeRate() == null ? BigDecimal.ZERO : lendSchemeTrailResp.getRealAnnualFeeRate();
        BigDecimal riskIrr = lendSchemeTrailResp.getRiskPricing() == null ? BigDecimal.ZERO : lendSchemeTrailResp.getRiskPricing();
        //获取新利率配置
        Map<String, LendRateConfigBo> lendRateConfig;
        if (BooleanUtils.isTrue(lendV5Flag)) {
            lendRateConfig = upgradeConfigs.getLendV5RateConfig();
        } else {
            lendRateConfig = configs.getLendRateConfig();
        }

        LendRateConfigBo config = lendRateConfig.get(assetId);
        if (null == config) {
            config = lendRateConfig.get(assetBank);
        }
        if (null == config) {
            config = lendRateConfig.get(DEFAULT);
        }
        LendRateConstraintConfigBo constraintConfig = configs.getLendRateConstraintConfig();
        //是否有差异
        boolean difference = true;
        LendRateTypeBo commonRateBo = acquireCommonFeeRate(constraintConfig, couponBuildInfo, req.getCouponId(), lendRateIRRPreposition, realAnnualFeeRate);
        LendRateTypeBo deleteRateBo = queryDeleteRate(constraintConfig, lendRateIRRPreposition, realAnnualFeeRate, req, riskIrr, lendSchemeTrailResp);
        if (commonRateBo.getRate().compareTo(deleteRateBo.getRate()) == 0) {
            difference = false;
        }
        //利率对客模版
        LendRateTemplateInfo templateInfo = LendRateTemplateInfo.builder()
                .rateMessage(config.getRate())
                .amountRateMessage(config.getAmountRate())
                .repayWayRateMessage(config.getRepayWayRate())
                .build();
        //模版校验
        amountPositionRateCheck(config, templateInfo, difference, commonRateBo, deleteRateBo, constraintConfig);
        repayWayPositionRateCheck(config, templateInfo, difference, commonRateBo, deleteRateBo, constraintConfig);
        // 竞品对齐改造
        Integer lendAlignmentCompetingProductsGray = schemeConfigs.getLendAlignmentCompetingProductsGray();
        if (1 == lendAlignmentCompetingProductsGray) {
            LendRateExtendBuild extendBuild = yearRatePositionRateCheckNew(config.getLendRateExtendConfigBo(), difference, commonRateBo, deleteRateBo, constraintConfig);
            calculationDifferenceCheck(templateInfo, config, commonRateBo.getRate(), deleteRateBo.getRate(), stageNo, extendBuild, config.getLendRateExtendConfigBo());
            return buildRateResp(lendV5Flag, extendBuild, commonRateBo.getRate(), deleteRateBo.getRate(), config, templateInfo, stageNo, lendSchemeTrailResp,tryLendV2Info);

        }
        yearRatePositionRateCheck(config, templateInfo, difference, commonRateBo, deleteRateBo, constraintConfig);
        calculationDifferenceCheck(templateInfo, config, commonRateBo.getRate(), deleteRateBo.getRate(), stageNo, null, null);
        return buildRateResp(lendV5Flag, null, commonRateBo.getRate(), deleteRateBo.getRate(), config, templateInfo, stageNo, lendSchemeTrailResp,tryLendV2Info);
    }

    /**
     * 获取正常展示利率
     *
     * @param constraintConfig       利率约束配置
     * @param couponBuildInfo        优惠券信息
     * @param selectedCouponId       用户选择的优惠券ID
     * @param lendRateIRRPreposition 用户定价
     * @param realAnnualFeeRate      le返回的试算信息
     * @return 待处理的利率
     */
    private LendRateTypeBo acquireCommonFeeRate(LendRateConstraintConfigBo constraintConfig, CouponBuildInfo couponBuildInfo, String selectedCouponId, BigDecimal lendRateIRRPreposition, BigDecimal realAnnualFeeRate) {
        //获取处理的利率类型
        String rateType;
        if (haveCoupon(couponBuildInfo, selectedCouponId)) {
            rateType = constraintConfig.getHaveCouponRateType();
        } else {
            rateType = constraintConfig.getNoCouponRateType();
        }
        if (realAnnualFeeRate.compareTo(lendRateIRRPreposition) > 0) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_LEND_RATE_IRR).
                    rate(lendRateIRRPreposition).
                    build();
        }
        if (RATE_TYPE_REAL_RATE_IRR.equals(rateType)) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_REAL_RATE_IRR).
                    rate(realAnnualFeeRate).
                    build();
        } else if (RATE_TYPE_LEND_RATE_IRR.equals(rateType)) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_LEND_RATE_IRR).
                    rate(lendRateIRRPreposition).
                    build();
        }
        return LendRateTypeBo.builder().
                rateType(RATE_TYPE_LEND_RATE_IRR).
                rate(lendRateIRRPreposition).
                build();
    }

    /**
     * 获取删除利率类型
     *
     * @param constraintConfig       利率约束配置
     * @param lendRateIRRPreposition 用户定价
     * @param realAnnualFeeRate      实际年化
     * @return 删除利率
     */
    private LendRateTypeBo queryDeleteRate(LendRateConstraintConfigBo constraintConfig, BigDecimal lendRateIRRPreposition, BigDecimal realAnnualFeeRate, TrialSchemeV2Req req, BigDecimal riskIrr, LendSchemeTrailResp lendSchemeTrailResp) {
        // 如果在24灰度内，则删除利率取le返回的灰度内定价
        BigDecimal twentyFourFeeRate = lendSchemeTrailResp.getTwentyFourTrialRate() == null ? BigDecimal.ZERO : lendSchemeTrailResp.getTwentyFourTrialRate();
        if (BooleanUtils.isTrue(lendSchemeTrailResp.getTwentyFourTrialGray())) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_REAL_RATE_IRR).
                    rate(twentyFourFeeRate).
                    build();
        }
        // 如果当前勾选权益&&当前次试算流程可用权益，则划线利率直接取风险定价
        boolean userRiskIrr = BooleanUtils.isTrue(req.getHasSelectedEquity()) && cacheService.queryCanUseEquity(req.getLoanLifeToken());
        if (userRiskIrr) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_REAL_RATE_IRR).
                    rate(riskIrr).
                    build();
        }
        String deletedRateType = constraintConfig.getDeletedRateType();
        if (RATE_TYPE_REAL_RATE_IRR.equals(deletedRateType)) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_REAL_RATE_IRR).
                    rate(realAnnualFeeRate).
                    build();
        } else if (RATE_TYPE_LEND_RATE_IRR.equals(deletedRateType)) {
            return LendRateTypeBo.builder().
                    rateType(RATE_TYPE_LEND_RATE_IRR).
                    rate(lendRateIRRPreposition).
                    build();
        }
        return LendRateTypeBo.builder().
                rateType(RATE_TYPE_REAL_RATE_IRR).
                rate(realAnnualFeeRate).
                build();
    }


    private List<LendRateExtendInfo> buildRateExtendResp(LendRateExtendBuild extendBuild) {
        Map<String, OtherLendAreaConfig> otherLendAreaInfo = schemeConfigs.getOtherLendAreaInfo();
        OtherLendAreaConfig otherLendAreaConfig = otherLendAreaInfo.get(AccountType.ACCOUNT_TYPE_HEAVY);
        OtherLendAreaConfig.LendRateDefaultShow lendRateDefaultShow = otherLendAreaConfig.getLendRateDefaultShow();
        List<LendRateExtendInfo> lendRateExtendInfoList = Lists.newArrayList();
        if (StringUtil.isNotEmpty(extendBuild.getBankRateTitle()) && StringUtil.isNotEmpty(extendBuild.getBankRateMessage())) {
            lendRateExtendInfoList.add(LendRateExtendInfo.builder()
                    .name(extendBuild.getBankRateTitle())
                    .message(extendBuild.getBankRateMessage())
                    .type(RATE_MODULE_BANK)
                    .defaultShow(lendRateDefaultShow.isBankRate())
                    .build());
        }
        if (StringUtil.isNotEmpty(extendBuild.getYearRateTitle()) && StringUtil.isNotEmpty(extendBuild.getYearRateMessage())) {
            lendRateExtendInfoList.add(LendRateExtendInfo.builder()
                    .name(extendBuild.getYearRateTitle())
                    .message(extendBuild.getYearRateMessage())
                    .type(RATE_MODULE_YEAR)
                    .defaultShow(lendRateDefaultShow.isYearRate())
                    .build());
        }
        if (StringUtil.isNotEmpty(extendBuild.getDayRateTitle()) && StringUtil.isNotEmpty(extendBuild.getDayRateMessage())) {
            lendRateExtendInfoList.add(LendRateExtendInfo.builder()
                    .name(extendBuild.getDayRateTitle())
                    .message(extendBuild.getDayRateMessage())
                    .type(RATE_MODULE_DAY)
                    .defaultShow(lendRateDefaultShow.isDayRate())
                    .build());
        }
        log.info("用户实际产出的利率列表:{}", JSON.toJSONString(lendRateExtendInfoList));
        if (CollectionUtils.isEmpty(lendRateExtendInfoList)) {
            return null;
        }
        // 兜底处理 - 产品配置的默认展示类型与用户实际产出不符
        LendRateExtendInfo lendRateExtendInfo = lendRateExtendInfoList.stream().filter(LendRateExtendInfo::isDefaultShow).findFirst().orElse(null);
        if (null == lendRateExtendInfo) {
            lendRateExtendInfoList.get(0).setDefaultShow(true);
        }
        return lendRateExtendInfoList;
    }


    /**
     * 处理利率返回
     *
     * @param lendV5Flag   借款5.0标识
     * @param commonRate   正常展示的利率
     * @param config       利率配置
     * @param templateInfo 加工完的利率对客话术模版
     * @param stageNo      分期
     * @return 待处理的利率
     */
    private LendRateManageResp buildRateResp(Boolean lendV5Flag, LendRateExtendBuild extendBuild, BigDecimal commonRate, BigDecimal deleteRate, LendRateConfigBo config, LendRateTemplateInfo templateInfo, Integer stageNo, LendSchemeTrailResp lendSchemeTrailResp,TryLendV2Info tryLendV2Info) {
        //映射表单
        LendRateMapping lendRateMapping = new LendRateMapping();
        LendRateDeleteMapping deleteMapping = new LendRateDeleteMapping();
        dealLendRateMapping(commonRate, deleteRate, stageNo, lendRateMapping, deleteMapping, lendSchemeTrailResp);
        //构建返回
        LendRateResp lendRateResp = LendRateResp.builder()
                .lendRateMappingInfo(LendRateMappingResp.builder()
                        .lendRateMapping(lendRateMapping)
                        .lendRateDeleteMapping(deleteMapping)
                        .build())
                .dialog(config.getDialog())
                .customerIRRPreposition(tryLendV2Info.getEquityCustomerRate())
                .build();
        //判断标签灰度
        LendRateFeatureHubGrayBo lendRateFeatureHubListGray = configs.getLendRateFeatureHubListGray();
        Integer timeOut = lendRateFeatureHubListGray.getTimeOutTime();
        if (hitGrayByFeatureHub(lendRateFeatureHubListGray.getRateFeatureHubList(), timeOut)) {
            if (null != extendBuild) {
                lendRateResp.setRateExtendInfoList(buildRateExtendResp(extendBuild));
            } else {
                lendRateResp.setRateTemplate(templateInfo.getRateMessage());
            }
        }
        if (hitGrayByFeatureHub(lendRateFeatureHubListGray.getAmountFeatureHubList(), timeOut)) {
            lendRateResp.setAmountRateTemplate(templateInfo.getAmountRateMessage());
        }
        if (hitGrayByFeatureHub(lendRateFeatureHubListGray.getRepayWayFeatureHubList(), timeOut)) {
            lendRateResp.setRepayWayRateTemplate(templateInfo.getRepayWayRateMessage());
        }
        if (BooleanUtils.isTrue(lendV5Flag)) {
            return LendRateManageResp.builder()
                    .lendRateResp(lendRateResp)
                    .rateInfo(null)
                    .build();
        }
        return LendRateManageResp.builder().lendRateResp(lendRateResp).rateInfo(RateInfo.builder().build()).build();
    }


    /**
     * 判断经过加工处理后是否有差异
     *
     * @param templateInfo 加工完的利率对客话术模版
     * @param config       利率配置
     * @param rate         正常展示的利率
     * @param deleteRate   删除展示的利率
     * @param stageNo      分期
     */
    private void calculationDifferenceCheck(LendRateTemplateInfo templateInfo, LendRateConfigBo config, BigDecimal rate, BigDecimal deleteRate, Integer stageNo, LendRateExtendBuild extendBuild, LendRateExtendConfigBo lendRateExtendConfigBo) {
        String rateMessage = templateInfo.getRateMessage();
        String amountRateMessage = templateInfo.getAmountRateMessage();
        String repayWayRateMessage = templateInfo.getRepayWayRateMessage();
        List<LendPositionTypeBo> positionTypeBoList = Lists.newArrayList();
        positionTypeBoList.add(LendPositionTypeBo.builder().templateMessage(rateMessage).ratePositionEnum(LendRatePositionEnum.RATE_POSITION_RATE).build());
        positionTypeBoList.add(LendPositionTypeBo.builder().templateMessage(amountRateMessage).ratePositionEnum(LendRatePositionEnum.RATE_POSITION_AMOUNT).build());
        positionTypeBoList.add(LendPositionTypeBo.builder().templateMessage(repayWayRateMessage).ratePositionEnum(LendRatePositionEnum.RATE_POSITION_REPAY).build());
        // 竞品对齐
        if (null != extendBuild) {
            positionTypeBoList.add(LendPositionTypeBo.builder().templateMessage(extendBuild.getYearRateMessage()).ratePositionEnum(LendRatePositionEnum.RATE_RATE_POSITION_RATE_YEAR).build());
            positionTypeBoList.add(LendPositionTypeBo.builder().templateMessage(extendBuild.getDayRateMessage()).ratePositionEnum(LendRatePositionEnum.RATE_RATE_POSITION_RATE_DAY).build());
        }
        for (LendPositionTypeBo lendPositionTypeBo : positionTypeBoList) {
            String templateMessage = lendPositionTypeBo.getTemplateMessage();
            if (StringUtil.isNullOrEmpty(templateMessage)) {
                continue;
            }
            //日息费类型不校验
            if (templateMessage.contains("dayInterestMessage")) {
                return;
            }
            //是否包含删除线
            if (BooleanUtils.isNotTrue(templateMessage.toLowerCase().contains("delete"))) {
                continue;
            }
            //日利率百分号
            if (templateMessage.contains(RATE_DAY_PERCENT)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.PERCENT.name(), 360);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.PERCENT.name(), 360);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //期利率百分号
            if (templateMessage.contains(RATE_STAGE_PERCENT)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.PERCENT.name(), stageNo);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.PERCENT.name(), stageNo);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //年利率百分号
            if (templateMessage.contains(RATE_YEAR_PERCENT)) {
                String common = ANNUAL_DF.format(rate);
                String delete = ANNUAL_DF.format(deleteRate);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //日利率千分号
            if (templateMessage.contains(RATE_DAY_THOUSAND)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND.name(), 360);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND.name(), 360);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //期利率千分号
            if (templateMessage.contains(RATE_STAGE_THOUSAND)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND.name(), stageNo);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND.name(), stageNo);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //年利率千分号
            if (templateMessage.contains(RATE_YEAR_THOUSAND)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND.name(), 1);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND.name(), 1);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //日利率小数点
            if (templateMessage.contains(RATE_DAY_NUMBER)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.NUMBER.name(), 360);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.NUMBER.name(), 360);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //期利率小数点
            if (templateMessage.contains(RATE_STAGE_NUMBER)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.NUMBER.name(), stageNo);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.NUMBER.name(), stageNo);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //年利率小数点
            if (templateMessage.contains(RATE_YEAR_NUMBER)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.NUMBER.name(), 1);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.NUMBER.name(), 1);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //日利率千元文案
            if (templateMessage.contains(RATE_DAY_THOUSAND_MESSAGE)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND_MESSAGE.name(), 360);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND_MESSAGE.name(), 360);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
                continue;
            }
            //日利率万元文案
            if (templateMessage.contains(RATE_DAY_TEN_THOUSAND_MESSAGE)) {
                String common = rateDecimalToStr(rate, LendRateShowTypeEnum.TEN_THOUSAND_MESSAGE.name(), 360);
                String delete = rateDecimalToStr(deleteRate, LendRateShowTypeEnum.TEN_THOUSAND_MESSAGE.name(), 360);
                dealDifference(common, delete, lendPositionTypeBo.getRatePositionEnum(), templateInfo, config, extendBuild, lendRateExtendConfigBo);
            }
        }
    }


    /**
     * 利率穷举表单
     *
     * @param rate            正常展示的利率
     * @param deleteRate      删除线利率
     * @param stageNo         分期
     * @param lendRateMapping 正常利率表单
     * @param deleteMapping   删除利率表单
     */
    private void dealLendRateMapping(BigDecimal rate, BigDecimal deleteRate, Integer stageNo, LendRateMapping lendRateMapping, LendRateDeleteMapping deleteMapping, LendSchemeTrailResp lendSchemeTrailResp) {
        // 日利率百分号
        lendRateMapping.setDayPercent(rateDecimalToStr(rate, LendRateShowTypeEnum.PERCENT.name(), 360));
        deleteMapping.setDayPercentDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.PERCENT.name(), 360));

        //期利率百分号
        lendRateMapping.setStagePercent(rateDecimalToStr(rate, LendRateShowTypeEnum.PERCENT.name(), stageNo));
        deleteMapping.setStagePercentDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.PERCENT.name(), stageNo));

        //年利率百分号
        lendRateMapping.setYearPercent(ANNUAL_DF.format(rate));
        deleteMapping.setYearPercentDelete(ANNUAL_DF.format(deleteRate));

        //日利率千分号
        lendRateMapping.setDayThousand(rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND.name(), 360));
        deleteMapping.setDayThousandDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND.name(), 360));

        //期利率千分号
        lendRateMapping.setStageThousand(rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND.name(), stageNo));
        deleteMapping.setStageThousandDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND.name(), stageNo));

        //年利率千分号
        lendRateMapping.setYearThousand(rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND.name(), 1));
        deleteMapping.setYearThousandDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND.name(), 1));

        //日利率小数点
        lendRateMapping.setDayNumber(rateDecimalToStr(rate, LendRateShowTypeEnum.NUMBER.name(), 360));
        deleteMapping.setDayNumberDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.NUMBER.name(), 360));

        //期利率小数点
        lendRateMapping.setStageNumber(rateDecimalToStr(rate, LendRateShowTypeEnum.NUMBER.name(), stageNo));
        deleteMapping.setStageNumberDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.NUMBER.name(), stageNo));

        //年利率小数点
        lendRateMapping.setYearNumber(rateDecimalToStr(rate, LendRateShowTypeEnum.NUMBER.name(), 1));
        deleteMapping.setYearNumberDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.NUMBER.name(), 1));

        //日利率千元文案
        lendRateMapping.setDayThousandMessage(rateDecimalToStr(rate, LendRateShowTypeEnum.THOUSAND_MESSAGE.name(), 360));
        deleteMapping.setDayThousandMessageDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.THOUSAND_MESSAGE.name(), 360));

        //日利率万元文案
        lendRateMapping.setDayTenThousandMessage(rateDecimalToStr(rate, LendRateShowTypeEnum.TEN_THOUSAND_MESSAGE.name(), 360));
        deleteMapping.setDayTenThousandMessageDelete(rateDecimalToStr(deleteRate, LendRateShowTypeEnum.TEN_THOUSAND_MESSAGE.name(), 360));

        //日息费文案(无删除线模式)
        lendRateMapping.setDayInterestMessage(buildDayInterestMessage(lendSchemeTrailResp));
    }

    /**
     * 构建日息费文案
     *
     * @param lendSchemeTrailResp le试算返回
     * @return 日息费
     */
    private String buildDayInterestMessage(LendSchemeTrailResp lendSchemeTrailResp) {
        List<RepayPlanBo> repayPlans = lendSchemeTrailResp.getRepayPlans();
        if (CollectionUtils.isEmpty(repayPlans)) {
            return null;
        }
        int feeSum = repayPlans.stream().mapToInt(x -> Optional.ofNullable(x.getFee()).orElse(0)).sum();
        int warrantyFeeSum = repayPlans.stream().mapToInt(x -> Optional.ofNullable(x.getWarrantyFee()).orElse(0)).sum();
        Integer diffDay = lendSchemeTrailResp.getLendDays();
        if (null == diffDay) {
            return null;
        }
        BigDecimal totalFee = MoneyUtils.fenInteger2YuanBigDecimal(feeSum + warrantyFeeSum);
        //保留2位小数，四舍五入
        return totalFee.divide(new BigDecimal(diffDay), 2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString();
    }


    /**
     * 是否选择可用优惠券
     *
     * @param couponBuildInfo 优惠券信息
     * @return 是否有可用优惠券
     */
    private boolean haveCoupon(CouponBuildInfo couponBuildInfo, String selectedCouponId) {
        if (StringUtil.isNullOrEmpty(selectedCouponId)) {
            return false;
        }
        if (null == couponBuildInfo || null == couponBuildInfo.getCouponDto()) {
            return false;
        }
        CouponDto couponDto = couponBuildInfo.getCouponDto();
        if (CollectionUtils.isEmpty(couponDto.getCouponBoList())) {
            return false;
        }
        return couponDto.getCouponBoList().stream().anyMatch(x -> x.getCouponId().equals(selectedCouponId) && x.isEffective());
    }

    /**
     * 利率的展示
     * day = 360 对应日利率
     * day = stage 对应期利率
     *
     * @param bigDecimal  待处理的利率
     * @param supportType 展示类型
     * @param day         天
     * @return 利率的展示加工
     */
    public static String rateDecimalToStr(BigDecimal bigDecimal, String supportType, Integer day) {
        try {
            if (null == bigDecimal) {
                return null;
            }
            BigDecimal divide = bigDecimal.divide(new BigDecimal(day), 4, BigDecimal.ROUND_HALF_UP);
            //默认利率%处理,保留2位小数，四舍五入
            String percentMessage = divide.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString();
            String thousandMessage = divide.multiply(new BigDecimal(1000)).setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString();
            //小数展示，支持小数点后4位，支持四舍五入
            if (LendRateShowTypeEnum.numberSupport(supportType)) {
                return divide.stripTrailingZeros().toPlainString();
            }
            //千分支持小数点后1位，支持四舍五入
            if (LendRateShowTypeEnum.thousandSupport(supportType)) {
                return thousandMessage + "‰";
            }
            //千元文案展示
            if (LendRateShowTypeEnum.thousandMessageSupport(supportType)) {
                return thousandMessage;
            }
            //万元文案展示
            if (LendRateShowTypeEnum.tenThousandMessageSupport(supportType)) {
                return divide.multiply(new BigDecimal(10000)).setScale(2, BigDecimal.ROUND_HALF_UP).stripTrailingZeros().toPlainString();
            }
            //利率%处理
            return percentMessage + "%";
        } catch (Exception e) {
            log.info("利率加工异常:bigDecimal-{},supportType-{},day-{}", bigDecimal, supportType, day);
            throw e;
        }
    }

    /**
     * 金额位置校验
     *
     * @param config           利率配置
     * @param templateInfo     利率文案模版
     * @param difference       利率差异
     * @param commonRateBo     待处理正常利率信息
     * @param deleteRateBo     待处理删除利率信息
     * @param constraintConfig 约束配置
     */
    private void amountPositionRateCheck(LendRateConfigBo config, LendRateTemplateInfo templateInfo, boolean difference, LendRateTypeBo commonRateBo, LendRateTypeBo deleteRateBo, LendRateConstraintConfigBo constraintConfig) {
        String amountRateMessage = templateInfo.getAmountRateMessage();
        if (StringUtil.isNullOrEmpty(amountRateMessage)) {
            return;
        }
        //日息费类型不校验
        if (amountRateMessage.contains("dayInterestMessage")) {
            return;
        }
        String commonRateType = commonRateBo.getRateType();
        BigDecimal commonRate = commonRateBo.getRate();
        String deleteRateType = deleteRateBo.getRateType();
        BigDecimal deleteRate = deleteRateBo.getRate();
        //包含删除线
        if (amountRateMessage.toLowerCase().contains("delete")) {
            //外层无差异
            if (BooleanUtils.isNotTrue(difference)) {
                templateInfo.setAmountRateMessage(config.getAmountRateDefault());
                checkMoreThanRate(commonRateType, commonRate, constraintConfig);
                if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
                    templateInfo.setAmountRateMessage(constraintConfig.getNoInterestMessage());
                }
                return;
            }
            //利率为0校验
            checkMoreThanRate(commonRateType, commonRate, constraintConfig);
            checkMoreThanRate(deleteRateType, deleteRate, constraintConfig);
            if (commonRate.compareTo(BigDecimal.ZERO) == 0 || deleteRate.compareTo(BigDecimal.ZERO) == 0) {
                templateInfo.setAmountRateMessage(constraintConfig.getNoInterestMessage());
            }
            return;
        }
        checkMoreThanRate(commonRateType, commonRate, constraintConfig);
        if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
            templateInfo.setAmountRateMessage(constraintConfig.getNoInterestMessage());
        }
    }

    /**
     * 还款方式位置校验
     *
     * @param config           利率配置
     * @param templateInfo     利率文案模版
     * @param difference       利率差异
     * @param commonRateBo     待处理正常利率信息
     * @param deleteRateBo     待处理删除利率信息
     * @param constraintConfig 约束配置
     */
    private void repayWayPositionRateCheck(LendRateConfigBo config, LendRateTemplateInfo templateInfo, boolean difference, LendRateTypeBo commonRateBo, LendRateTypeBo deleteRateBo, LendRateConstraintConfigBo constraintConfig) {
        if (StringUtil.isNullOrEmpty(templateInfo.getRepayWayRateMessage())) {
            return;
        }
        //日息费类型不校验
        if (templateInfo.getRepayWayRateMessage().contains("dayInterestMessage")) {
            return;
        }
        String commonRateType = commonRateBo.getRateType();
        BigDecimal commonRate = commonRateBo.getRate();
        String deleteRateType = deleteRateBo.getRateType();
        BigDecimal deleteRate = deleteRateBo.getRate();
        //包含删除线
        if (templateInfo.getRepayWayRateMessage().toLowerCase().contains("delete")) {
            //无差异
            if (BooleanUtils.isNotTrue(difference)) {
                templateInfo.setRepayWayRateMessage(config.getRepayWayRateDefault());
                checkMoreThanRate(commonRateType, commonRate, constraintConfig);
                if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
                    templateInfo.setRepayWayRateMessage(constraintConfig.getNoInterestMessage());
                }
                return;
            }
            //利率为0校验
            checkMoreThanRate(commonRateType, commonRate, constraintConfig);
            checkMoreThanRate(deleteRateType, deleteRate, constraintConfig);
            if (commonRate.compareTo(BigDecimal.ZERO) == 0 || deleteRate.compareTo(BigDecimal.ZERO) == 0) {
                templateInfo.setRepayWayRateMessage(constraintConfig.getNoInterestMessage());
            }
            return;
        }
        checkMoreThanRate(commonRateType, commonRate, constraintConfig);
        if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
            templateInfo.setRepayWayRateMessage(constraintConfig.getNoInterestMessage());
        }
    }

    private String differenceCheck(String type, String message, boolean difference, LendRateExtendConfigBo lendRateExtendConfigBo, String commonRateType, BigDecimal commonRate, String deleteRateType, BigDecimal deleteRate, LendRateConstraintConfigBo constraintConfig) {
        String result;
        if (StringUtil.isNullOrEmpty(message)) {
            return message;
        }
        if (message.toLowerCase().contains("delete")) {
            // 无差异-转成一种利率格式
            if (BooleanUtils.isNotTrue(difference)) {
                if (type.equals("dayRate")) {
                    result = lendRateExtendConfigBo.getDayRateDefaultMessage();
                } else if (type.equals("yearRate")) {
                    result = lendRateExtendConfigBo.getYearRateDefaultMessage();
                } else {
                    result = message;
                }
                // 校验单利率是否超过上限
                checkMoreThanRate(commonRateType, commonRate, constraintConfig);
                // 校验单利率是否为0
                if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
                    log.error("校验单利率是否为0异常");
                }
                return result;
            }
            // 有差异-维持两种利率：校验双利率是否超过上限，是否利率为0
            checkMoreThanRate(commonRateType, commonRate, constraintConfig);
            checkMoreThanRate(deleteRateType, deleteRate, constraintConfig);
            if (commonRate.compareTo(BigDecimal.ZERO) == 0 || deleteRate.compareTo(BigDecimal.ZERO) == 0) {
                log.error("校验单利率是否为0异常");
            }
            return message;
        }
        // 校验单利率是否超过上限
        checkMoreThanRate(commonRateType, commonRate, constraintConfig);
        // 校验单利率是否为0
        if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
            log.error("校验单利率是否为0异常");
        }
        return message;
    }

    private LendRateExtendBuild yearRatePositionRateCheckNew(LendRateExtendConfigBo config, boolean difference, LendRateTypeBo commonRateBo, LendRateTypeBo deleteRateBo, LendRateConstraintConfigBo constraintConfig) {
        if (null == config) {
            return null;
        }
        String dayRateMessage = config.getDayRateMessage();
        String yearRateMessage = config.getYearRateMessage();
        // 两者都为空
        if (StringUtil.isNullOrEmpty(dayRateMessage) && StringUtil.isNullOrEmpty(yearRateMessage)) {
            return LendRateExtendBuild.builder().bankRateTitle(config.getBankRateTitle()).bankRateMessage(config.getBankRateMessage()).build();
        }
        // 创建返回
        LendRateExtendBuild extendBuild = new LendRateExtendBuild();
        extendBuild.setBankRateTitle(config.getBankRateTitle());
        extendBuild.setBankRateMessage(config.getBankRateMessage());
        extendBuild.setYearRateTitle(config.getYearRateTitle());
        extendBuild.setDayRateTitle(config.getDayRateTitle());
        extendBuild.setDayRateMessage(config.getDayRateMessage());
        extendBuild.setYearRateMessage(config.getYearRateMessage());
        String commonRateType = commonRateBo.getRateType();
        BigDecimal commonRate = commonRateBo.getRate();
        String deleteRateType = deleteRateBo.getRateType();
        BigDecimal deleteRate = deleteRateBo.getRate();
        // 日息费不需要check
        // 是否配置了日利率
        boolean dayRateExist = StringUtil.isNullOrEmpty(dayRateMessage);
        // 是否配置了年利率
        boolean yearRateExist = StringUtil.isNullOrEmpty(yearRateMessage);
        // 没有配置日利率，配置了年利率, 年利率不包含日息费
        if (dayRateExist && BooleanUtils.isFalse(yearRateExist) && BooleanUtils.isFalse(yearRateMessage.contains("dayInterestMessage"))) {
            String yearRateResult = differenceCheck("yearRate", yearRateMessage, difference, config, commonRateType, commonRate, deleteRateType, deleteRate, constraintConfig);
            // 覆盖yearRate
            extendBuild.setYearRateMessage(yearRateResult);
            return extendBuild;
        }
        // 没有配置年利率，配置了日利率，日利率不包含日息费
        if (yearRateExist && BooleanUtils.isFalse(dayRateExist) && BooleanUtils.isFalse(dayRateMessage.contains("dayInterestMessage"))) {
            String dayRateResult = differenceCheck("dayRate", dayRateMessage, difference, config, commonRateType, commonRate, deleteRateType, deleteRate, constraintConfig);
            // 覆盖dayRate
            extendBuild.setDayRateMessage(dayRateResult);
            return extendBuild;
        }
        // 都配置了，且都不包含日息费
        if (BooleanUtils.isFalse(dayRateExist) && BooleanUtils.isFalse(yearRateExist)
                && BooleanUtils.isFalse(yearRateMessage.contains("dayInterestMessage")
                && BooleanUtils.isFalse(dayRateMessage.contains("dayInterestMessage")))) {
            String dayRateResult = differenceCheck("dayRate", dayRateMessage, difference, config, commonRateType, commonRate, deleteRateType, deleteRate, constraintConfig);
            String yearRateResult = differenceCheck("yearRate", yearRateMessage, difference, config, commonRateType, commonRate, deleteRateType, deleteRate, constraintConfig);
            extendBuild.setDayRateMessage(dayRateResult);
            extendBuild.setYearRateMessage(yearRateResult);
        }
        // 都包含
        return extendBuild;
    }

    /**
     * 年化利率方式位置校验
     *
     * @param config           利率配置
     * @param templateInfo     利率文案模版
     * @param difference       利率差异
     * @param commonRateBo     待处理正常利率信息
     * @param deleteRateBo     待处理删除利率信息
     * @param constraintConfig 约束配置
     */
    private void yearRatePositionRateCheck(LendRateConfigBo config, LendRateTemplateInfo templateInfo, boolean difference, LendRateTypeBo commonRateBo, LendRateTypeBo deleteRateBo, LendRateConstraintConfigBo constraintConfig) {
        if (StringUtil.isNullOrEmpty(templateInfo.getRateMessage())) {
            return;
        }
        //日息费类型不校验
        if (templateInfo.getRateMessage().contains("dayInterestMessage")) {
            return;
        }
        String commonRateType = commonRateBo.getRateType();
        BigDecimal commonRate = commonRateBo.getRate();
        String deleteRateType = deleteRateBo.getRateType();
        BigDecimal deleteRate = deleteRateBo.getRate();
        // 包含删除线-两种利率格式
        if (templateInfo.getRateMessage().toLowerCase().contains("delete")) {
            // 无差异-转成一种利率格式
            if (BooleanUtils.isNotTrue(difference)) {
                templateInfo.setRateMessage(config.getRateDefault());
                // 校验单利率是否超过上限
                checkMoreThanRate(commonRateType, commonRate, constraintConfig);
                // 校验单利率是否为0
                if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
                    templateInfo.setRateMessage(constraintConfig.getNoInterestMessage());
                }
                return;
            }
            // 有差异-维持两种利率：校验双利率是否超过上限，是否利率为0
            checkMoreThanRate(commonRateType, commonRate, constraintConfig);
            checkMoreThanRate(deleteRateType, deleteRate, constraintConfig);
            if (commonRate.compareTo(BigDecimal.ZERO) == 0 || deleteRate.compareTo(BigDecimal.ZERO) == 0) {
                templateInfo.setRateMessage(constraintConfig.getNoInterestMessage());
            }
            return;
        }
        // 校验单利率是否超过上限
        checkMoreThanRate(commonRateType, commonRate, constraintConfig);
        // 校验单利率是否为0
        if (commonRate.compareTo(BigDecimal.ZERO) == 0) {
            templateInfo.setRateMessage(constraintConfig.getNoInterestMessage());
        }
    }

    /**
     * 超出利率校验
     *
     * @param type             利率类型
     * @param rate             利率
     * @param constraintConfig 约束配置
     */
    private void checkMoreThanRate(String type, BigDecimal rate, LendRateConstraintConfigBo constraintConfig) {
        if (type.equals(RATE_TYPE_REAL_RATE_IRR)) {
            String realRateIrrUp = StringUtil.isNullOrEmpty(constraintConfig.getRealRateIrrUp()) ? "0.37" : constraintConfig.getRealRateIrrUp();
            BigDecimal upperRate = new BigDecimal(realRateIrrUp);
            if (rate.compareTo(upperRate) > 0) {
                logMonitorService.verifySessionException(LEND_RATE_MORE_THAN_USER_REAL);
            }
        } else if (type.equals(RATE_TYPE_LEND_RATE_IRR)) {
            String lendRateIrrUp = StringUtil.isNullOrEmpty(constraintConfig.getLendRateIrrUp()) ? "0.36" : constraintConfig.getLendRateIrrUp();
            BigDecimal upperRate = new BigDecimal(lendRateIrrUp);
            if (rate.compareTo(upperRate) > 0) {
                logMonitorService.verifySessionException(LEND_RATE_MORE_THAN_USER_ORDER);
                throw new CjjClientException(ErrorResponseConstants.RATE_MORE_THAN_ERROR_CODE, constraintConfig.getMoreThanBlockMessage());
            }
        }
    }

    /**
     * 借款标签灰度
     *
     * @param featureHubList 标签列表
     * @param timeOut        超时时间
     */
    public boolean hitGrayByFeatureHub(List<LendFeatureHubInfo> featureHubList, Integer timeOut) {
        String uid = ParameterThreadLocal.getUid();
        try {
            if (CollectionUtils.isEmpty(featureHubList)) {
                return true;
            }
            List<String> keys = featureHubList.stream().map(LendFeatureHubInfo::getKey).collect(Collectors.toList());
            List<Map<String, String>> data = featureHubLendService.getFeatureValues(uid, keys, timeOut);
            if (CollectionUtils.isEmpty(data)) {
                return false;
            }
            for (Map<String, String> map : data) {
                for (Map.Entry<String, String> entry : map.entrySet()) {
                    LendFeatureHubInfo featureHubInfo = featureHubList.stream().filter(x -> x.getKey().equals(entry.getKey())).findFirst().orElse(null);
                    if (null != featureHubInfo) {
                        if (featureHubInfo.getValue().equals(entry.getValue())) {
                            log.info("击中标签灰度:标签key-{}，value-{}", featureHubInfo.getKey(), featureHubInfo.getValue());
                            return true;
                        }
                    }
                }
            }
            return false;
        } catch (Exception e) {
            log.info("标签灰度异常,uid:{},e:{}", uid, e);
        }
        return true;
    }

    /**
     * 开始处理带删除线的 利率差异校验
     *
     * @param common           正常展示利率
     * @param delete           删除线展示利率
     * @param ratePositionEnum 位置信息
     * @param templateInfo     模版信息
     * @param config           利率配置
     */
    private void dealDifference(String common, String delete, LendRatePositionEnum ratePositionEnum, LendRateTemplateInfo templateInfo, LendRateConfigBo config, LendRateExtendBuild extendBuild, LendRateExtendConfigBo lendRateExtendConfigBo) {
        if (StringUtil.isNotEmptyToString(common).equals(StringUtil.isNotEmptyToString(delete))) {
            switch (ratePositionEnum) {
                case RATE_POSITION_RATE:
                    templateInfo.setRateMessage(config.getRateDefault());
                    return;
                case RATE_POSITION_AMOUNT:
                    templateInfo.setAmountRateMessage(config.getAmountRateDefault());
                    return;
                case RATE_POSITION_REPAY:
                    templateInfo.setRepayWayRateMessage(config.getRepayWayRateDefault());
                    return;
                case RATE_RATE_POSITION_RATE_YEAR:
                    extendBuild.setYearRateMessage(lendRateExtendConfigBo.getYearRateDefaultMessage());
                    return;
                case RATE_RATE_POSITION_RATE_DAY:
                    extendBuild.setDayRateMessage(lendRateExtendConfigBo.getDayRateDefaultMessage());
                default:
                    break;

            }
        }
    }

}
