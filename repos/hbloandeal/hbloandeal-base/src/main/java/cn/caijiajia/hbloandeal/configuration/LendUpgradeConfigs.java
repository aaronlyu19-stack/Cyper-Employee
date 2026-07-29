package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.hbloandeal.bo.IpConfigBo;
import cn.caijiajia.hbloandeal.bo.IpAssetBo;
import cn.caijiajia.hbloandeal.bo.configs.SimpleUidGrayConfig;
import cn.caijiajia.hbloandeal.bo.configs.UserOccupationBo;
import cn.caijiajia.hbloandeal.bo.convenient.ConvenientV4CheckConfigBo;
import cn.caijiajia.hbloandeal.bo.convenient.ConvenientV4FrequencyConfigBo;
import cn.caijiajia.hbloandeal.bo.convenient.ConvenientV4ShowConfigBo;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v3.KafkaConfigBo;
import cn.caijiajia.hbloandeal.lend.v3.LendV5SchemePageConfigInfo;
import cn.caijiajia.hbloandeal.lend.v3.UsersDiscountInfo;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class LendUpgradeConfigs {

    /**
     * 借款降额灰度总开关
     */
    @ConfElement(name = "hbloandeal_lend_reduce_limit_gray_config")
    private Integer lendReduceLimitGrayConfig = 0;

    /**
     * 借款降额灰度标签列表
     */
    @ConfElement(name = "hbloandeal_lend_reduce_limit_featureHub_list_gray")
    private LendReduceLimitFeatureHubGrayBo lendReduceLimitFeatureHubGrayBo;

    /**
     * 借款降额相关配置
     */
    @ConfElement(name = "hbloandeal_lend_reduce_limit_info_config")
    private Map<String,String> lendReduceLimitInfo;

    /**
     * 网络加速代理本地随机-资方列表-最终版本
     */
    @ConfElement(name = "hbloandeal_proxy_random_bank_end_list")
    private List<IpAssetBo> proxyRandomBankEndList;

    /**
     * 预借款利率需求-灰度
     */
    @ConfElement(name = "hbloandeal_lend_pre_rate_gray_config")
    private Integer lendPreRateGrayConfig = 0;

    /**
     * 预借款利率需求-灰度标签列表
     */
    @ConfElement(name = "hbloandeal_lend_pre_rate_featureHub_list_gray")
    private LendPreRateFeatureHubGrayBo lendPreRateFeatureHubGrayBo;

    /**
     * 预借款利率需求-话术文案配置
     */
    @ConfElement(name = "hbloandeal_preLoan_repay_text_config")
    private Map<String,String> preLoanRepayTextConfig = new HashMap<String,String>(){
        {
            put("repayDetail","本金￥#principal <br /> 利息￥#fee");
            put("repayDetailAll","本金￥#principal <br /> 利息￥#fee <br /> 担保费￥#warranty");
            put("feeTotalText","最低#lowFeeAmount元 ~ 最高#upFeeAmount元");
            put("lowestTitle","最低应还金额");
            put("highestTitle","最高应还金额");
            put("connectorText","~");
        }
    };

    /**
     * 预借款利率需求-借款利率配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_rate_optimize_config")
    private RateInfo preLendRateOptimizeConfig;


    /**
     * 网络加速代理本地随机-域名配置（支持IPV4/IPV6）
     */
    @ConfElement(name = "hbloandeal_proxy_ip_config")
    private Map<String, Map<String,IpConfigBo>> proxyIpConfig;

    /**
     * 预借款网络加速代理下线灰度开关
     */
    @ConfElement(name = "hbloandeal_pre_loan_proxy_deadLine_gray_config")
    private Integer preLoanProxyDeadLineGrayConfig = 0;

    /**
     * 预借款协议改造灰度开关
     */
    @ConfElement(name = "hbloandeal_pre_loan_agreement_gray_config")
    private Integer preLoanAgreementGray = 0;

    /**
     * 极速借款三期灰度 - 还款结果页
     */
    @ConfElement(name = "hbloandeal_convenient_v4_repay_gray_config")
    private Integer convenientV4RepayGray = 0;

    /**
     * 极速借款三期灰度 - 提额页
     */
    @ConfElement(name = "hbloandeal_convenient_v4_credit_gray_config")
    private Integer convenientV4CreditGray = 0;

    /**
     * 极速借款三期 - 校验配置
     */
    @ConfElement(name = "hbloandeal_convenient_v4_check_config")
    private ConvenientV4CheckConfigBo convenientV4CheckConfig;

    /**
     * 极速借款三期 - 频率校验配置
     */
    @ConfElement(name = "hbloandeal_convenient_v4_frequency_check_config")
    private ConvenientV4FrequencyConfigBo convenientV4FrequencyConfigBo;

    /**
     * 极速借款三期 - 对客展示配置
     */
    @ConfElement(name = "hbloandeal_convenient_v4_show_config")
    private ConvenientV4ShowConfigBo convenientV4ShowConfigBo;

    /**
     * 极速借款三期 - 推荐金额比例
     */
    @ConfElement(name = "hbloandeal_convenient_v4_recommended_amount_scale")
    private Double convenientV4RecommendedScale = 1.00;

    /**
     * 极速借款三期灰度 - 还款结果页触发-借款流程灰度
     */
    @ConfElement(name = "hbloandeal_convenient_v4_repay_lend_gray_config")
    private Integer convenientV4RepayLendGray = 0;

    /**
     * 极速借款三期灰度 - 提额页触发-借款流程灰度
     */
    @ConfElement(name = "hbloandeal_convenient_v4_credit_lend_gray_config")
    private Integer convenientV4CreditLendGray = 0;

    /**
     * 预借款试算流程路由灰度
     */
    @ConfElement(name = "hbloandeal_pre_lend_route_gray_config")
    private Integer preLendRouteGrayConfig = 0;

    /**
     * 借款2.0/3.0下线弹框配置
     */
    @ConfElement(name = "hbloandeal_old_lend_dead_line_confirm_config")
    private Map<String, ConfirmInfo> deadLineConfirmInfo;

    /**
     * 优惠券优化总灰度-三期
     */
    @ConfElement(name = "hbloandeal_coupon_upgrade_gray_config_v3")
    private Integer couponUpgradeGrayConfigV3 = 0;

    /**
     * 无优惠券场景会员引导开关
     */
    @ConfElement(name = "hbloandeal_no_coupon_vip_show_gray_config")
    private Integer noCouponVipShowGrayConfig = 0;


    /**
     * 借款5.0 其他整合区配置
     */
    @ConfElement(name = "hbloandeal_lend_v5_other_area_config")
    private Map<String, LendV5OtherLendAreaConfig> lendV5OtherLendAreaConfig;

    /**
     * 借款5.0 借款利率展示配置
     */
    @ConfElement(name = "hbloandeal_lend_v5_rate_config")
    private Map<String, LendRateConfigBo> lendV5RateConfig;

    /**
     * 借款5.0 轻资产重构页面配置
     */

    @ConfElement(name = "hbloandeal_light_lend_v5_page_config")
    private Map<String, String> lightLendV5PageConfig;

    /**
     * 借款5.0 轻资产重构页面配置
     */
    @ConfElement(name = "hbloandeal_lend_v5_repay_plan_config")
    private Map<String, String> lendV5RepayPlanConfig;


    /**
     * 借款5.0 借款用途、借款居住地公告栏位置信息
     */
    @ConfElement(name = "hbloandeal_lend_v5_descPosition_config")
    private DescPositionBo lendV5DescPositionConfig = new DescPositionBo();

    /**
     *  借款5.0 借款降息显示配置
     */
    @ConfElement(name = "hbloandeal_lower_lend_v5_rate_config")
    private UsersDiscountInfo lowerLendV5RateConfig;


    /**
     *  借款5.0 显示优化配置汇总
     */
    @ConfElement(name = "hbloandeal_lend_v5_schemePage_config")
    private LendV5SchemePageConfigInfo lendV5SchemePageConfig;

    /**
     * 借款5.0 预借款第二步页面布局配置
     */
    @ConfElement(name = "hbloandeal_pre_scheme_layout_v5_component_config")
    private List<cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent> preSchemeLayoutComponentConfig;

    /**
     * 借款5.0 预借款结果页面布局配置
     */
    @ConfElement(name = "hbloandeal_pre_result_layout_v5_component_config")
    private List<cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent> preResultLayoutComponentConfig;

    /**
     *  借款补件改调用客户中心灰度开关
     */
    @ConfElement(name = "hbloandeal_supplement_customerCenter_gray_config")
    private Integer supplementCustomerCenterGrayConfig = 0;

    /**
     *  借款耗时埋点kafka发送灰度
     */
    @ConfElement(name = "hbloandeal_lend_cost_kafka_gray_config")
    private Integer lendCostKafkaGrayConfig = 0;

    /**
     *  借款耗时埋点kafka相关配置
     */
    @ConfElement(name = "hbloandeal_lend_cost_kafka_info_config")
    private KafkaConfigBo lendCostKafkaInfoConfig;

    /**
     * 轻资产非预借款走还呗试算资方列表
     */
    @ConfElement(name = "lendengine_lightHb_scheme_assetId_config")
    private List<String> lightHbSchemeAssetIdConfig;

    /**
     * 借款试算-职业信息优化灰度开关
     */
    @ConfElement(name = "hbloandeal_occupation_optimize_gray_config")
    private Integer occupationOptimizeGrayConfig = 0;

    /**
     * 借款的用户职业列表配置
     */
    @ConfElement(name = "hbloandeal_user_occupation_optimize_config")
    private List<UserOccupationBo> userOccupationOptimizeConfig;

    /**
     * 新客户中心sdk迁移灰度
     */
    @ConfElement(name = "hbloandeal_customercenter_ld_sdk_gray_config")
    private Integer ccLdSdkGrayConfig = 0;

    /**
     * 强制阅读协议链接-需要拼接参数的资方列表
     */
    @ConfElement(name = "hbloandeal_popupProtocolUrl_need_param_bank_list")
    private List<String> protocolUrlNeedParamBankList;

    /**
     * 通用uid灰度配置
     */
    @ConfElement(name = "hbloandeal_simple_uid_gray_config")
    private SimpleUidGrayConfig simpleUidGrayConfig;
 }
