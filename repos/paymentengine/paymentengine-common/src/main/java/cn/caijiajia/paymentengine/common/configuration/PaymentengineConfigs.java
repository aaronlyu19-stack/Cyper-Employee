package cn.caijiajia.paymentengine.common.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.paymentengine.common.configuration.entity.PaymentEngineWrapperConfig;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Data;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@AppConf
@Getter
public class PaymentengineConfigs {

    @ConfElement(name = "paytrade_timeout_limit")
    private PayTradeTimeoutLimit payTradeTimeoutLimit;

    @ConfElement(name = "paymentcore_deposit_accountinfo")
    private DepositAccountInfoConfig depositAccountInfos;

    //资方和产品映射记账机构、交易机构
    @ConfElement(name = "accountbalance_fundSource_product_mapping_company")
    private Map<String, Map<String, CompanyInfo>> assetBankProductMapping;

    @ConfElement(name = "paymentcore_merchid_mapping_deducttype")
    private Map<String, String> merchIdMappingDeductType;
    /**
     * 无缝银行，配置bank名称
     */
    @ConfElement(name = "loanproduct_seamless_bank")
    private List<String> seamlessBanks;

    /**
     * 历史数据assitId请款时间映射
     */
    @ConfElement(name = "paymentcore_assitid_makemoneyat_mapping")
    private Map<String, String> assitIdMakeMoneyAtMapping;
    /**
     * 特殊的资方、产品映射机构号
     */
    @ConfElement(name = "accountbalance_fundSource_product_mapping_company_special")
    private Map<String, Map<String, CompanyInfo>> assetBankProductMappingSpecial;

    @ConfElement(name = "paymentcore_cooperator_channel_info")
    private Map<String, CooperatorChannelInfo> cooperatorChannelInfo;

    @ConfElement(name = "paymentcore_traffic_trade_types")
    private List<String> trafficTradeTypes = Lists.newArrayList("EQUITY_CARD", "MEMBERSHIP");

    /**
     * true时优先查银联的卡bin，查不到则再查卡系统；false时优先查卡系统的卡bin，查不到则再查银联。默认是false
     */
    @ConfElement(name = "payment_query_cardbin_prior_from_chinapay")
    private Boolean queryCardBinPriorFromChinaPay = false;

    /**
     * 下游服务交易结果映射为 payment_engine 内部结果码
     */
    @ConfElement(name = "paymentengine_wrapper_config")
    private PaymentEngineWrapperConfig wrapperConfig = new PaymentEngineWrapperConfig();

    @ConfElement(name = "paymentengine_biz_flow_desc_mapping_config")
    private Map<String, String> bizFlowDescMappingConfig = new HashMap<String, String>() {
        {
            put("业务流执行process用户主动设置状态为ERROR", "");
            put("业务流执行process用户主动设置状态为PAUSED", "");
        }
    };

    /**
     * hbCode错误码转换配置
     */
    @ConfElement(name = "paymentengine_fail_code_config_item")
    @Deprecated
    private Map<String, List<String>> paymentengineFailCodeConfigItem = new HashMap<>();

    /**
     * hbCode错误码转换配置
     */
    @ConfElement(name = "paymentengine_fail_code_config")
    private Map<String, List<String>> paymentengineFailCodeConfig = new HashMap<>();
    ;

    @ConfElement(name = "paymentcore_feature_level_size")
    private List<Integer> featureLevelSize = Lists.newArrayList(0, 10);

    /**
     * 资金方信息
     * 引入用来替换cardengine_sign_card_asset_bank配置
     * 但cardengine_sign_card_asset_bank是bank维度，fundLendRule是asset维度
     */
    @ConfElement(name = ConfigContextConts.LEND_RULE_CONFIG)
    private Map<String, LendRule> fundsLendRule;

    /**
     * 资金方属性判断 (不需要配置)
     * 数据Map<FundsPartner.bankCode-FundsPartner.assetId, FundsPartner>>
     */
    @ConfElement(name = ConfigContextConts.FUNDS_PARTNER_CONFIG)
    private Map<String, FundsPartner> fundsPartnerConfig;

    /**
     * 场景码和资方绑卡渠道场景类型映射关系
     */
    @ConfElement(name = "paymentengine_scene_code_mapping_type")
    private Map<String, List<String>> sceneCodeMappingTypeConfig;

    /**
     * 绑卡策略异常是否使用兜底开关
     */
    @ConfElement(name = "paymentengine_channel_error_bottom")
    private Boolean channelErrorByBottomSwitch = false;

    /**
     * 绑卡策略异常兜底输出项
     */
    @ConfElement(name = "paymentengine_bind_card_channel_bottom_config")
    private Map<String, Object> bindCardChannelBottomConfig = new HashMap<String, Object>() {
        {
            put("isPaymentDefaultCard", Boolean.TRUE);
            put("isDockingDefaultCard", Boolean.FALSE);
            put("transChannel", "PAYMENT");
        }
    };

    /**
     * 调用card系统绑卡允许失败次数。达到后不在调用。
     */
    @ConfElement(name = "paymentengine_try_card_error_times")
    private Integer paymentengineTryCardErrorTimes;

    @ConfElement(name = "cardengine_mapping_business_type")
    private Map<String, List<String>> mappingBusinessType;

    /**
     * 预借款时绑卡子场景码配置，是此场景码时表示是预借款绑卡
     */
    @ConfElement(name = "paymentengine_pre_loan_sub_secne_code_list")
    private List<String> preLoanSubSceneCodeList = Lists.newArrayList();
    /**
     * 确认绑卡流程，执行新子流程灰度配置
     */
    @ConfElement(name = "use_new_sub_flow_gray_uid_list")
    private List<String> useNewSubFlowGrayUidList = Lists.newArrayList();

    @ConfElement(name = "paymentengine_card_asset_bank")
    private AssetBankConfig assetBankConfig;


    /**
     * 绑卡申请流程，扩展参数限制key集合
     * 只允许传此集合内的key
     */
    @ConfElement(name = "paymentengine_bind_card_ext_limit_key")
    private List<String> bindCardExtLimitKeyList = Lists.newArrayList();

    /**
     * payment发码返回无渠道时，返回给上游指定错误码灰度uid
     */
    @ConfElement(name = "payment_send_no_channel_uid_list")
    private List<String> grayPaymentSendNoCodeByUid = Lists.newArrayList();

    /**
     * 合作方绑卡完成时间限制分钟数，分钟内未获取则置为失败。
     */
    @ConfElement(name = "paymentengine_partner_finish_limit_minutes")
    private Integer partnerFinishLimitMinutes = 10;

    /**
     * 1.5新版本BizFlow流程灰度uid
     */
    @ConfElement(name = "paymentengine_new_bizflow_gary_uid_conf")
    private List<String> newBizFlowGrayUidConf = Lists.newArrayList();

    /**
     * bizflow流程key，新版本1.5不支持自定义。测试、生产会不同
     */
    @ConfElement(name = "paymentengine_bizflow_bizKey_conf")
    private Map<String, String> bizFlowBizKeyConf = new HashMap<>();

    /**
     * 主动唤醒异步主流程开关配置，1.5新版本BizFlow迁移过程需要。迁移完成后直接打开
     */
    @ConfElement(name = "paymentengine_manual_notify_flow_conf")
    private Boolean manualNotifyFlowConf = Boolean.FALSE;

    /**
     * 一键绑卡发送消息时如果出现非终态，处理为失败开关。
     */
    @ConfElement(name = "paymentengine_one_bind_card_msg_conf")
    private Boolean oneBindCardMsgConf = Boolean.TRUE;


    /**
     * 协议生成灰度uid配置，by绑卡流程
     */
    @ConfElement(name = "paymentengine_create_contract_gary_uid_conf")
    private Map<String, List<String>> createContractGrayUidMap = new HashMap<>();;


    /**
     * 迁移客户中心写操作灰度uid配置，by绑卡流程
     */
    @ConfElement(name = "paymentengine_card_to_customercenter_gary_uid_conf")
    private Map<String, List<String>> cardToCustomercenterGrayUidMap = new HashMap<>();;

    /**
     * 迁移客户中心灰度uid配置
     */
    @ConfElement(name = "paymentengine_gray_customercenter_uid_config")
    private Map<String,List<String>> grayCustomercenterUidConfigMap = Maps.newHashMap();

    @Data
    class CooperatorChannelInfo {
        private String merchId;
        private String deductType;
    }

    @Data
    class CompanyInfo {

        private String companyCode;

        private String tradeCompanyCode;
    }

    @Data
    public static class PayTradeTimeoutLimit {

        private Map<String, Long> timeoutMap;

        public long getPayTradeTimeoutLimit(String key) {
            if (timeoutMap.containsKey(key)) {
                return timeoutMap.get(key);
            } else {
                return timeoutMap.get("default");
            }

        }
    }

}
