package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.hbloandeal.bo.ApiUserLabelBo;
import cn.caijiajia.hbloandeal.bo.repay.*;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class RepayConfigs {

    /**
     * 资金方定义的不允许还款规则(不需要配置)
     */
    @ConfElement(name = "RepayRule")
    private Map<String, RepayRule> repayRuleMap;


    /**
     * N天之内的次数，允许5天之内的数据
     */
    @ConfElement(name = "hbloandeal_resign_allow_days")
    private int reSignAllowDays = 1;


    /**
     * 异步超时时间处理,毫秒秒作为单位
     */
    @ConfElement(name = "hbloandeal_repay timeout_config")
    private Map<String, Long> hbloandealRepayTimeOutConf = new HashMap<String, Long>() {
        {
            put("common", 8000L);
            put("resign", 5000L);
        }
    };

    /**
     * repayfront返回的code不能通过字典获取msg的code列表
     */
    @ConfElement(name = "hbloandeal_repayfront_cannot_getmsg_code_config")
    public List<Integer> repayFrontCanNotGetMsgFromDictList = Lists.newArrayList();

    /**
     * api渠道待还订单展示icon
     */
    @ConfElement(name = "hbloandeal_api_channel_repay_icon_configs")
    private final Map<String, ApiInfoBo> apiChannelRepayIconConfigs = Maps.newHashMap();


    /**
     * 判断是否为api回流用户标签配置
     */
    @ConfElement(name = "hbapplycollector_judge_apiuser_label_configs")
    private ApiUserLabelBo judgeApiUserLabelConfigs;

    /**
     * api渠道与资产车间映射配置
     */
    @ConfElement(name = "channelcore_api_config_map")
    private Map<String, String> apiConfigMap = new HashMap<>();

    /**
     * 还享花关闭提前还款
     */
    @ConfElement(name = "hbloandeal_enjoy_pay_close_pre_repay")
    private Integer enjoyPayClosePrepaymentConfig = 0;

    /**
     * 还款流程6.0优化开关
     */
    @ConfElement(name = "hbloandeal_repay_optimization")
    private Integer repayOptimizationSwitch = 0;

    /**
     * 还款6.0优化中的cms功能开关
     */
    @ConfElement(name = "hbloandeal_repay_cms_config")
    private Integer repayCmsOptimizationSwitch = 0;

    /**
     * 还款规则对客话术
     */
    @ConfElement(name = "hbloandeal_repay_rule_to_customer_tip_config")
    private Map<String, Map<String, String>> repayRuleToCustomerTipConfig;

    /**
     * 还款规则页面配置
     */
    @ConfElement(name = "hbloandeal_repay_rule_config")
    private RepayRuleBo repayRuleConfig;

    /**
     * 借款机构是否展示开关
     */
    @ConfElement(name = "hbloandeal_repay_detail_show_config")
    private Integer repayDetailShow;

    /**
     * 待还页页大小 和 缓存时间 和 开关
     */
    @ConfElement(name = "hbloandeal_pending_repay_cache_pagesize_config")
    private PendingRepayCachePageSizeBo pendingRepayPageSize;

    /**
     * 赋强公正状态和步骤状态页面配置
     */
    @ConfElement(name = "hbloandeal_notary_step_page_config")
    private NotaryStepPageBo notaryStepPageBo;

    /**
     * 协商还款计划页面配置
     */
    @ConfElement(name = "hbloandeal_notary_repay_plan_page_config")
    private NotaryRepayPlanPageBo notaryRepayPlanPageBo;

    /**
     * 协商还款协议签署配置
     */
    @ConfElement(name = "hbloandeal_notary_contract_page_config")
    private NotaryContractInfoPageBo notaryContractInfoPageBo;

    /**
     * 贷后减免和步骤状态页面配置
     */
    @ConfElement(name = "hbloandeal_reduce_notary_step_page_config")
    private ReduceNotaryStepPageBo reduceNotaryStepPageBo;

    /**
     * AMC拆分开关
     * 0: 关闭AMC拆分，1: 开启AMC拆分
     */
    @ConfElement(name = "hbloandeal_amc_split_switch")
    private Integer amcSplitSwitch = 0;
}
