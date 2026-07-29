package cn.caijiajia.lendengine.service.impl.trial.resolver;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.RepayPlanWay;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.trial.resolver.ITrialResolver;
import com.google.common.base.Preconditions;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 16:47
 * @Description:
 */
@Component
@Slf4j
public class TrialResolverFactory {

    private static final List<BizTypeCode> useFeeCalculatorTrialBizTypes = Arrays.asList(BizTypeCode.ECOM_PAY,
            BizTypeCode.HB_IMPREST, BizTypeCode.FLASH_PAY, BizTypeCode.ENJOY_PAY, BizTypeCode.FLASH_PAY_EMPLOYEE);
    @Autowired
    private Configs configs;
    @Autowired
    private LightTrialV2Resolver lightTrialV2Resolver;
    @Resource(name = "preLendTrialResolver")
    private PreLendTrialResolver preLendTrialResolver;
    @Resource(name = "feeCalculatorTrialResolver")
    private FeeCalculatorTrialResolver feeCalculatorTrialResolver;

    @Resource(name = "heavyTrialV2Resolver")
    private HeavyTrialV2Resolver heavyTrialV2Resolver;

    @Autowired
    private LendFunctionService lendFunctionService;

    public ITrialResolver getResolver(ResolverCondition condition) throws CjjServerException {
        Preconditions.checkNotNull(condition);

        // 主营重资产
        if (heavyTrialV2(condition)) {
            return heavyTrialV2Resolver;
        }

        // 预借款& 产品划定的轻资产资方列表
        if (isUsePreLoanTrial(condition)) {
            return preLendTrialResolver;
        }

        // 轻资产
        if (LendUtils.isLightAsset(condition.getAssetBank(), configs)) {
            return lightTrialV2Resolver;
        }
        if (isUseFeeCalculatorTrial(condition)) {
            return feeCalculatorTrialResolver;
        }
        log.warn("试算兜底逻辑不应该走到：{}", condition);
        return feeCalculatorTrialResolver;
    }

    /**
     * 重资产试算v2方法调用条件判断
     *
     * @param condition 条件参数
     * @return 是否走重资产试算v2
     */
    private boolean heavyTrialV2(ResolverCondition condition) {
        try {
            // 调用开关
            boolean useHeavyTrialV2 = LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.HEAVY_TRIAL_V2_SWITCH, condition.getUid(), configs.getFunGraySwitchNew());
            if (BooleanUtils.isFalse(useHeavyTrialV2)) {
                return false;
            }

            // 如果当前资方是轻资产资方则不走当前方法
            boolean isLightAsset = LendUtils.isLightAsset(condition.getAssetBank(), configs);
            if (BooleanUtils.isTrue(isLightAsset)) {
                return false;
            }

            // 特殊业务类型不走此方法
            if (useFeeCalculatorTrialBizTypes.contains(condition.getBizType())) {
                return false;
            }

            // api借款不走此方法
            if (BizTypeCode.API_ASSET == condition.getBizType()) {
                return false;
            }

            // 24利率试算灰度
            boolean trialGray = lendFunctionService.getTwentyFourTrialGray(condition.getUid(), condition.getAssetBank(),
                    condition.getAssetProductId(), condition.getLendSource());
            if (BooleanUtils.isTrue(trialGray)) {
                return true;
            }

            // 当前不需要计算息差（不支持权益）不走此方法
            if(BooleanUtils.isNotTrue(condition.getCanUseEquity())){
                return false;
            }

            return StringUtils.isNoneBlank(condition.getProductCd());
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * 判断是否使用预借款试算
     * <p>
     * repayPlanWay 为路由策略吐出
     *
     * @param condition 结算条件，包含借贷类型和资产产品ID等信息
     * @return 如果适用预借款试算则返回true，否则返回false
     */
    private boolean isUsePreLoanTrial(ResolverCondition condition) {
        if (LendTypeCode.isPreLoan(condition.getLendType())) {
            return true;
        }
        // 轻资产预借款必定走还呗试算
        if (LendTypeCode.isLightPreLoan(condition.getLendType()) && RepayPlanWay.isSelf(condition.getRepayPlanWay())) {
            return true;
        }
        // 产品划定的轻资产资方列表需要走还呗试算
        return isLightHbScheme(condition.getAssetProductId(), condition.getRepayPlanWay());
    }

    private boolean isUseFeeCalculatorTrial(ResolverCondition condition) {
        if (LendUtils.isSpecialLightAsset(condition.getAssetBank(), configs)) {
            return false;
        }
        if (useFeeCalculatorTrialBizTypes.contains(condition.getBizType())) {
            return true;
        }

        if (BizTypeCode.API_ASSET == condition.getBizType()) {
            return true;
        }


        return StringUtils.isNoneBlank(condition.getProductCd());
    }

    /**
     * 判断是否轻资产非预借款走还呗试算资方列表
     *
     * @param assetProductId 资产产品ID
     * @param repayPlanWay   还款计划方式，
     * @return 如果资产产品ID配置不为空，且包含指定的资产产品ID，且还款计划方式为自定义，则返回true，否则返回false
     */
    public boolean isLightHbScheme(String assetProductId, RepayPlanWay repayPlanWay) {
        // 获取 轻资产非预借款走还呗试算资方列表
        List<String> lightHbSchemeAssetIdConfig = configs.getLightHbSchemeAssetIdConfig();

        return CollectionUtils.isNotEmpty(lightHbSchemeAssetIdConfig)
                && lightHbSchemeAssetIdConfig.contains(assetProductId)
                && RepayPlanWay.isSelf(repayPlanWay);
    }
}
