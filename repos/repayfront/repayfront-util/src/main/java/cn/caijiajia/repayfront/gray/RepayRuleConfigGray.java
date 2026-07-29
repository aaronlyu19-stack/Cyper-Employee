package cn.caijiajia.repayfront.gray;

import cn.caijiajia.fundconfig.common.constant.AssetAttributeEnum;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.configuration.ConfigsFunction;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchAccountingConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchFundNewConfig;
import cn.caijiajia.repayfront.configuration.dto.RepayRuleSwitchGrayConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 还款校验配置切换相关灰度控制
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/25
 */
@Slf4j
@Component
public class RepayRuleConfigGray {

    @Autowired
    private Configs configs;
    @Autowired
    private ConfigsFunction configsFunction;

    /**
     * 从账务车间获取还款规则配置，仅适用于重资产。
     * 资金包已切换到账务车间-线上还款配置:
     * 1. repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchGrayConfigs repayWay == 参数repayWay,enabled == true,
     * 2. assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * 3. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     *
     * @param assetId         资金包的ID。
     * @param repayWay        还款的方式。
     * @param assetsAttribute 资金的属性。
     * @param uid             用户id。
     * @return 如果适用，返回还款规则的配置对象；否则，返回null。
     */
    public Boolean getRepayRuleFromAccountingConfigGray(String assetId, RepayWay repayWay, String assetsAttribute, String uid) {
        // 如果是轻资产，则直接返回null
        if (AssetAttributeEnum.LIGNT_ASSET.getCode().equals(assetsAttribute)) {
            return false;
        }
        // 处理还款方式的灰度配置
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        final boolean inGray = repayRuleSwitchAccountingConf.getRepayRuleSwitchGrayConfigs().stream()
                .anyMatch(grayConfig -> grayConfig.getRepayWay().equals(repayWay.name()) &&
                        grayConfig.isEnabled() &&
                        (grayConfig.isCompleted() ||
                                (grayConfig.getAssetGray().containsKey(assetId) &&
                                        (CollectionUtils.isEmpty(grayConfig.getAssetGray().get(assetId)) || grayConfig.getAssetGray().get(assetId).stream().anyMatch(uid::startsWith)))));
        // 检查资金包是否在灰度测试中
        final Boolean fundRepayRuleSwitchNew = this.fundRepayRuleSwitchNew(assetId);
        // 如果资金包在灰度测试中且还款方式也处于灰度测试，则获取还款规则配置
        boolean result = inGray && fundRepayRuleSwitchNew;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("getRepayRuleFromAccountingConfigGray other gray result {}", result);
        }
        return result;
    }

    /**
     * 从账务车间获取还款规则配置，仅适用于重资产 - 双读验证
     * 资金包已切换到账务车间-线上还款配置:
     * 1. repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchGrayConfigs repayWay == 参数repayWay,enabled == true,
     * 2. asyncCheck == true
     * 3. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     *
     * @param assetId         资金包的ID。
     * @param repayWay        还款的方式。
     * @param assetsAttribute 资金的属性。
     * @return 如果适用，返回还款规则的配置对象；否则，返回null。
     */
    public RepayRuleSwitchGrayConfig getRepayRuleFromAccountingConfigCheckGray(String assetId, RepayWay repayWay, String assetsAttribute) {
        // 如果是轻资产，则直接返回null
        if (AssetAttributeEnum.LIGNT_ASSET.getCode().equals(assetsAttribute)) {
            return null;
        }
        // 处理还款方式的灰度配置
        RepayWay actualRepayWay = ObjectUtils.defaultIfNull(repayWay, RepayWay.MANUAL_REPAY);
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        final RepayRuleSwitchGrayConfig repayRuleSwitchGrayConfig = repayRuleSwitchAccountingConf.getRepayRuleSwitchGrayConfigs().stream()
                .filter(grayConfig -> grayConfig.getRepayWay().equals(actualRepayWay.name()) && grayConfig.isAsyncCheck())
                .findFirst().orElse(null);
        // 检查资金包是否在灰度测试中
        final Boolean fundRepayRuleSwitchNew = this.fundRepayRuleSwitchNew(assetId);
        // 如果资金包在灰度测试中且还款方式也处于灰度测试，则获取还款规则配置
        return (repayRuleSwitchGrayConfig != null && fundRepayRuleSwitchNew) ? repayRuleSwitchGrayConfig : null;
    }

    /**
     * 从资金获取还款规则配置(新)
     * 仅适用于轻资产类型的资金包
     * 1. repayfront_repay_rule_switch_fund_new_conf.lightAssetSwitchFundNewConf == true
     * 2. repayfront_repay_rule_switch_fund_new_conf.lightAssetSwitchFundNewCompleted == true || 资金包 + uid灰度
     * 3. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     *
     * @param assetId         表示资金包的唯一标识
     * @param assetsAttribute 表示资金的属性，用于判断是否为轻资产
     * @param uid             用户id
     * @return 返回还款规则配置对象，如果不符合条件则返回null
     */
    public Boolean getRepayRuleFromFundConfigNewGray(String assetId, String assetsAttribute, String uid) {
        // 检查资金属性是否为轻资产，如果不是，则直接返回null
        if (!AssetAttributeEnum.LIGNT_ASSET.getCode().equals(assetsAttribute)) {
            return false;
        }
        // 获取轻资产灰度开关配置
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        final Map<String, List<String>> lightAssetSwitchFundNewGray = repayRuleSwitchFundNewConf.getLightAssetSwitchFundNewGray();
        final boolean inGray = BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLightAssetSwitchFundNewConf()) &&
                (BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLightAssetSwitchFundNewCompleted()) ||
                        (lightAssetSwitchFundNewGray.containsKey(assetId) &&
                            (CollectionUtils.isEmpty(lightAssetSwitchFundNewGray.get(assetId)) || lightAssetSwitchFundNewGray.get(assetId).stream().anyMatch(uid::startsWith))));
        // 获取资金包的还款规则灰度开关状态
        final Boolean fundRepayRuleSwitchNew = this.fundRepayRuleSwitchNew(assetId);
        // 当灰度开关开启且资金包的还款规则开关为开启状态时，获取还款规则配置
        boolean result = inGray && fundRepayRuleSwitchNew;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        if (BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("getRepayRuleFromFundConfigNewGray other gray result {}", result);
        }
        return result;
    }

    /**
     * 从资金获取还款规则配置(新) 双读验证
     * 仅适用于轻资产类型的资金包
     *
     * 1. repayfront_repay_rule_switch_fund_new_conf.asyncCheckLightAsset == true
     * 3. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     *
     * @param assetId         表示资金包的唯一标识
     * @param assetsAttribute 表示资金的属性，用于判断是否为轻资产
     * @return 返回还款规则配置对象，如果不符合条件则返回null
     */
    public Boolean getRepayRuleFromFundConfigNewCheckGray(String assetId, String assetsAttribute) {
        // 检查资金属性是否为轻资产，如果不是，则直接返回null
        if (!AssetAttributeEnum.LIGNT_ASSET.getCode().equals(assetsAttribute)) {
            return false;
        }
        // 获取轻资产灰度开关配置
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        final boolean asyncCheckLightAsset = Boolean.TRUE.equals(repayRuleSwitchFundNewConf.isAsyncCheckLightAsset());
        // 获取资金包的还款规则灰度开关状态
        final Boolean fundRepayRuleSwitchNew = this.fundRepayRuleSwitchNew(assetId);
        // 当灰度开关开启且资金包的还款规则开关为开启状态时，获取还款规则配置
        return asyncCheckLightAsset && fundRepayRuleSwitchNew;
    }

    /**
     * 查询资金还款规则开关新接口的灰度配置。
     * 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 或资金包在已对资结清资金包等不再迁移到资金还款配置(新)的资金包配置内
     *
     * 下线资金的灰度配置，默认为灰度内。
     * 因涉及点较多，本次解决生成问题一起改造此处，暂直接返回TRUE
     *
     * @param assetId 资产ID，用于查询指定资产的灰度规则。
     * @return 返回Boolean值，如果在灰度测试范围内，则返回true；否则返回false。
     */
    public Boolean fundRepayRuleSwitchNew(String assetId) {
        return Boolean.TRUE;
    }

    /**
     * 检查支付工具读取是否切换账务车间-线上还款配置
     * <p>
     * 需要同时满足:
     * 1. 支付工具切换总开关打开: repayfront_repay_rule_switch_accounting_conf.repayToolSwitchConf == true
     * 2. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 3. 资金包已切换到账务车间-线上还款配置: repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchAccountingConfigGrays repayWay == "MANUAL_REPAY",enabled == true, assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * </p>
     *
     * @param assetId 资产ID，用于检查是否针对特定资产配置了灰度规则。
     * @return 如果配置了切换资金方的功能，并且当前处于灰度测试阶段（即配置中包含了指定的资产ID或"全部银行"标识），则返回true；否则返回false。
     */
    public boolean repayToolSwitchAccountingConfigConf(String assetId, String uid) {
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        // 检查账务车间线上还款配置重资产是否迁移
        final boolean onlineSwitchAccounting = this.onlineSwitchAccountingConfigConf(null,assetId, uid);
        boolean result = BooleanUtils.isTrue(repayRuleSwitchAccountingConf.isRepayToolSwitchConf()) && onlineSwitchAccounting;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("repayToolSwitchAccountingConfigConf other gray result {}", result);
        }
        return result;
    }

    /**
     * 检查灵活还款读取是否切换账务车间-线上还款配置
     * <p>
     * 需要同时满足:
     * 1. 灵活还款切换总开关打开: repayfront_repay_rule_switch_accounting_conf.freeRepaySwitchConf == true
     * 2. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 3. 资金包已切换到账务车间-线上还款配置: repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchAccountingConfigGrays repayWay == "MANUAL_REPAY",enabled == true, assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * </p>
     *
     * @param assetId 资产ID，用于检查是否针对特定资产配置了灰度规则。
     * @return 如果配置了切换资金方的功能，并且当前处于灰度测试阶段（即配置中包含了指定的资产ID或"全部银行"标识），则返回true；否则返回false。
     */
    public boolean freeRepaySwitchAccountingConfigConf(String assetId, String uid) {
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        // 检查账务车间线上还款配置重资产是否迁移
        final boolean onlineSwitchAccounting = this.onlineSwitchAccountingConfigConf(null,assetId, uid);
        boolean result = BooleanUtils.isTrue(repayRuleSwitchAccountingConf.isFreeRepaySwitchConf()) && onlineSwitchAccounting;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("freeRepaySwitchAccountingConfigConf other gray result {}", result);
        }
        return result;
    }

    /**
     * 还款控制模块读取是否切换账务车间-线上还款配置
     * <p>
     * 需要同时满足:
     * 1. 灵活还款切换总开关打开: repayfront_repay_rule_switch_accounting_conf.repayControlModuleSwitchConf == true
     * 2. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 3. 资金包已切换到账务车间-线上还款配置: repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchAccountingConfigGrays repayWay == "MANUAL_REPAY",enabled == true, assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * </p>
     *
     * @param assetId 资产ID，用于检查是否针对特定资产配置了灰度规则。
     * @return 如果配置了切换资金方的功能，并且当前处于灰度测试阶段（即配置中包含了指定的资产ID或"全部银行"标识），则返回true；否则返回false。
     */
    public boolean repayControlModuleSwitchAccountingConfigConf(String assetId, String uid) {
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        // 检查账务车间线上还款配置重资产是否迁移
        final boolean onlineSwitchAccounting = this.onlineSwitchAccountingConfigConf(null,assetId, uid);
        boolean result = BooleanUtils.isTrue(repayRuleSwitchAccountingConf.isRepayControlModuleSwitchConf()) && onlineSwitchAccounting;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("repayControlModuleSwitchAccountingConfigConf other gray result {}", result);
        }
        return result;
    }

    /**
     * 还款检查模块读取是否切换账务车间-线上还款配置
     * <p>
     * 需要同时满足:
     * 1. 灵活还款切换总开关打开: repayfront_repay_rule_switch_accounting_conf.repayControlModuleSwitchConf == true
     * 2. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 3. 资金包已切换到账务车间-线上还款配置: repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchAccountingConfigGrays repayWay == "MANUAL_REPAY",enabled == true, assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * </p>
     *
     * @param assetId 资产ID，用于检查是否针对特定资产配置了灰度规则。
     * @return 如果配置了切换资金方的功能，并且当前处于灰度测试阶段（即配置中包含了指定的资产ID或"全部银行"标识），则返回true；否则返回false。
     */
    public boolean repayCheckModuleSwitchAccountingConfigConf(String assetBank,String assetId, String uid) {
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        // 检查账务车间线上还款配置重资产是否迁移
        final boolean onlineSwitchAccounting = this.onlineSwitchAccountingConfigConf(assetBank,assetId, uid);
        boolean result = BooleanUtils.isTrue(repayRuleSwitchAccountingConf.isRepayCheckModuleSwitchConf()) && onlineSwitchAccounting;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("repayCheckModuleSwitchAccountingConfigConf other gray result {}", result);
        }
        return result;
    }

    /**
     * 还款黑暗期读取是否切换账务车间-线上还款配置
     * <p>
     * 需要同时满足:
     * 1. 灵活还款切换总开关打开: repayfront_repay_rule_switch_accounting_conf.repayDarkPeriodSwitchConf == true
     * 2. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 3. 资金包已切换到账务车间-线上还款配置: repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchAccountingConfigGrays repayWay == "MANUAL_REPAY",enabled == true, assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * </p>
     *
     * @param assetId 资产ID，用于检查是否针对特定资产配置了灰度规则。
     * @return 如果配置了切换资金方的功能，并且当前处于灰度测试阶段（即配置中包含了指定的资产ID或"全部银行"标识），则返回true；否则返回false。
     */
    public boolean repayDarkPeriodSwitchAccountingConfigConf(String assetBank,String assetId, String uid) {
        final RepayRuleSwitchAccountingConfig repayRuleSwitchAccountingConf = configs.getRepayRuleSwitchAccountingConf();
        // 检查账务车间线上还款配置重资产是否迁移
        final boolean onlineSwitchAccounting = this.onlineSwitchAccountingConfigConf(assetBank,assetId, uid);
        boolean result = BooleanUtils.isTrue(repayRuleSwitchAccountingConf.isRepayDarkPeriodSwitchConf()) && onlineSwitchAccounting;
        // 如果配置存在且日志记录旧规则开关为真，则记录日志
        final RepayRuleSwitchFundNewConfig repayRuleSwitchFundNewConf = configs.getRepayRuleSwitchFundNewConf();
        if (repayRuleSwitchFundNewConf != null && BooleanUtils.isTrue(repayRuleSwitchFundNewConf.isLogRepayRuleConfigGray())) {
            log.info("repayDarkPeriodSwitchAccountingConfigConf other gray result {}", result);
        }
        return result;
    }

    /**
     * 检查灵线上还款配置是否切换账务车间
     * <p>
     * 需要同时满足:
     * 1. 灵活还款切换总开关打开: repayfront_repay_rule_switch_accounting_conf.freeRepaySwitchFundNewConf == true
     * 2. 资金包已切换资金还款配置(新): fundcore_standard_business_gray_banks.REPAY_CHECK 配置包含资金包或ALL_BANK
     * 3. 资金包已切换到账务车间-线上还款配置: repayfront_repay_rule_switch_accounting_conf.repayRuleSwitchAccountingConfigGrays repayWay == "MANUAL_REPAY",enabled == true, assetGray包含资金包和uid前缀 或全量灰度打开 completed == true
     * </p>
     *
     * @param assetId 资产ID，用于检查是否针对特定资产配置了灰度规则。
     * @return 如果配置了切换资金方的功能，并且当前处于灰度测试阶段（即配置中包含了指定的资产ID或"全部银行"标识），则返回true；否则返回false。
     */
    public boolean onlineSwitchAccountingConfigConf(String assetBank, String assetId, String uid) {
        ////当bank不为空时,重新获取资产属性,默认重资产
        String assetsAttribute = StringUtils.isNotBlank(assetBank) ? configsFunction.getAssetsAttributeByAssetKey(assetBank, assetId) : AssetAttributeEnum.HEAVY_ASSET.getCode();
        // 检查账务车间线上还款配置重资产迁移
        final Boolean repayRuleFromAccountingConfigGray = this.getRepayRuleFromAccountingConfigGray(assetId, RepayWay.MANUAL_REPAY, assetsAttribute, uid);
        // 判断是否开启了切换资金方的功能
        final Boolean fundRepayRuleSwitchNew = this.fundRepayRuleSwitchNew(assetId);
        return repayRuleFromAccountingConfigGray && fundRepayRuleSwitchNew;
    }


    /**
     * 校验当前资金包是否在灰度内
     * 未配置该资金包时按照默认配置进行校验
     * @param assetId 资金包
     * @param uid 用户表示
     * @return 是否在灰度内
     */
    public boolean changeNewRuleGrayConfigConf(String assetId, String uid,RepayWay repayWay){
        RepayWay actualRepayWay = ObjectUtils.defaultIfNull(repayWay, RepayWay.MANUAL_REPAY);
        if(RepayWay.isAoOffline(actualRepayWay) || RepayWay.isManualDeduct(actualRepayWay)){
            return false;
        }
        Map<String, List<String>> ruleGrayUidConf = configs.getChangeNewRuleGrayUidConf();
        //获取配置
        if(ruleGrayUidConf.containsKey(assetId)){
            //已配置资金包校验
            List<String> uidList = ruleGrayUidConf.get(assetId);
            return uidList.stream().anyMatch(uid::startsWith);
        }
        //未配置资金包校验
        List<String> defaultUidList = ruleGrayUidConf.get(Constants.DEFAULT);
        return defaultUidList.stream().anyMatch(uid::startsWith);

    }

    /**
     * 用户最大逾期状态灰度配置校验
     * @param uid 用户标识
     * @return 灰度内 true，灰度外 false
     */
    public boolean maxExceedStatusGrayConfig(String uid){
        List<String> exceedStatusGrayUids = configs.getMaxExceedStatusGrayUidConf();
        if(CollectionUtils.isEmpty(exceedStatusGrayUids)){
            return false;
        }
        return exceedStatusGrayUids.stream().anyMatch(uid::startsWith);

    }
}


