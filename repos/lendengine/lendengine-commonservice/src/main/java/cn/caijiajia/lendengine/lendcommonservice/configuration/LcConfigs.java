package cn.caijiajia.lendengine.lendcommonservice.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.common.bo.dingnotice.FundScheduleDingNoticeConfBo;
import cn.caijiajia.lendengine.common.config.LendEngineConfig;
import cn.caijiajia.lendengine.common.config.SeamlessInputConfig;
import cn.caijiajia.lendengine.common.config.WeNaInputConfig;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.loan.feignclient.bo.BankCategoryConfig;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.google.common.collect.Maps;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

/**
 * Name: cn.caijiajia.lendengine.lendcommonservice.configuration<br>
 * Date: 2020-07-21<br>
 * Time: 16:00<br>
 *
 * @author zhangzhiwei
 */
@AppConf
@Setter
@Getter
public class LcConfigs {
    /**
     * 资金方信息
     */
    @ConfElement(name = ConfigContextConts.LEND_RULE_CONFIG)
    private Map<String, LendRule> fundsLendRule;


    /**
     * 资方assetId信息
     */
    @ConfElement(name = ConfigContextConts.FUNDS_PARTNER_CONFIG)
    private Map<String, FundsPartner> fundsPartnerConfig;

    /**
     * 维纳输入项配置
     */
    @ConfElement(name = LEConstants.CONFIG_WENA_INPUT_CONF_KEY)
    private Map<String, WeNaInputConfig> weNaInputConfig;


    /**
     * 定制输入项
     */
    @ConfElement(name = LEConstants.CONFIG_SEAMLESS_INPUT_CONF_KEY)
    private Map<String, SeamlessInputConfig> seamlessInputConfig;

    /**
     * 统一灰度开关
     */
    @ConfElement(name = "lendengine_fun_gray_switch_new")
    private FunSwitchSmartGrayConfig funGraySwitch;

    @ConfElement(name = "loan_asset_banks")
    private BankCategoryConfig bankCategoryConfig;

    /**
     * 新老核心产品配置 - 枚举映射
     * key: newEnumClassName_oldEnumClassName
     * value: newEnum : oldEnum
     */
    @ConfElement(name = "productconfig_proxy_enum_mapping")
    private Map<String, Map<String, String>> calculationMethodEnumMappings = new HashMap<>();

    /**
     * 防腐层上移动方法灰度开关
     */
    @ConfElement(name = "lendengine_loan_service_proxy_switch")
    private FunSwitchSmartGrayConfig loanServiceProxySwitch;

    @ConfElement(name = "ScheduleLightAsset")
    private Map<String, String> tcLightAssetMap;

    @ConfElement(name = "light_asset_sparkling_result")
    private String lightSparklingResult;

    /**
     * 重资产排期-新
     */
    @ConfElement(name = "ScheduleFundsLimitNew")
    private Map<String, String> tcWeNaAssetMapNew;

    /**
     * 资金排期配置
     */
    @ConfElement(name = "FundScheduleConfigs")
    private Map<String, Map<String, Object>> fundScheduleConfigs;

    @ConfElement(name = "lendengine_all_config_in")
    private LendEngineConfig lendEngineConfig;

    /**
     * 资金排期配置变更通知配置
     */
    @ConfElement(name = "fundconfig_fund_schedule_ding_notice_conf")
    private FundScheduleDingNoticeConfBo fundScheduleDingNoticeConfBo;


    /**
     * 借款第一步lendMatch额度校验优化开关
     */
    @ConfElement(name = "lendengine_lend_match_limit_check_switch_conf")
    private Map<String, Boolean> lendMatchLimitSwitch = Maps.newHashMap();

    /**
     * lendMatchV2 接口代码优化开关
     */
    @ConfElement(name = "lendengine_lend_match_code_rebuild")
    private Integer lendMatchV2CodeRebuildSwitch = 0;

    /**
     * 借款金额限制
     */
    @ConfElement(name = "lendengine_loan_limit_map_conf")
    private Map<String, Integer> loanLimitMap = new HashMap<String, Integer>() {
        {
            put("preLoanMinLimit", 100000);
            put("preLoanMaxLimit", 20000000);
        }
    };

    /**
     * lendsource 用sdk获取开关
     * 1： 使用sdk 0: 不使用sdk
     */
    @ConfElement(name = "lendengine_lend_source_sdk_switch")
    private Integer lendSourceSdkSwitch = 0;

    /**
     * 试算超时时间 毫秒
     */
    @ConfElement(name = "lendengine_trial_scheme_timeout")
    private Integer trialSchemeTimeout = 200;

    /**
     * 资金配置中心数据源 用sdk获取开关
     * 1： 使用sdk 0: 不使用sdk
     */
    @ConfElement(name = "lendengine_lend_support_channel_switch")
    private Integer lendSupportChannelSwitch = 0;


}
