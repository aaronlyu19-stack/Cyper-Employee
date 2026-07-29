package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.bankgateway.common.bo.GetLoanUseResp;
import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundcore.bo.PostpositionAssetBo;
import cn.caijiajia.fundcore.bo.cert.CertExternalData;
import cn.caijiajia.fundcore.bo.cert.CertFileApplyConfigBo;
import cn.caijiajia.fundcore.bo.cert.CertHandlerBanksBo;
import cn.caijiajia.fundcore.bo.cert.HistoryCertExcBo;
import cn.caijiajia.fundcore.bo.common.SeqGenerateRule;
import cn.caijiajia.fundcore.bo.common.SyncFlowConfig;
import cn.caijiajia.fundcore.bo.config.CreditLimitConfig;
import cn.caijiajia.fundcore.bo.config.GatewayConfig;
import cn.caijiajia.fundcore.bo.config.UniteRiskControlExtParam;
import cn.caijiajia.fundcore.bo.credit.precheck.CreditCheckRuleBo;
import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainDateExpressionBo;
import cn.caijiajia.fundcore.bo.obtaindata.TemplateAndParamKey;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.*;

@Getter
@AppConf
public class Configs {

    @ConfElement(name = "yuecai_lend_min_amount")
    private Integer lendMinAmount = 50000;

    @ConfElement(name = "fundcore_channel_config")
    private Map<String, String> channel;

    /**
     * 放款流程BsKey配置
     */
    @ConfElement(name = "fundcore_lend_bsKey_config")
    private Map<String, String> lendBsKey;

    /**
     * 资方流程控制
     */
    @ConfElement(name = "fundcore_sync_flow_config")
    private Map<String, SyncFlowConfig> syncFlowConfig;

    @ConfElement(name = "fundcore_contaract_upload_bsKey")
    private Map<String, String> contractUploadBsKey;

    @ConfElement(name = "fundcore_contaract_download_bsKey")
    private Map<String, String> contractDownloadBsKey;

    /**
     * 资方支持的业务配置
     */
    @ConfElement(name = "bank_support_biz_conf")
    private Map<String, List<String>> bankSupportBiz;

    /**
     * 资方的利率获取模板
     */
    @ConfElement(name = "annual_interest_template")
    private Map<String, String> annualInterestTemplate;

    /**
     * 资方年利率规则
     */
    @ConfElement(name = "fundcore_annual_interest_config")
    private Map<String, JSONObject> fundcoreAnnualInterestConfig;

    /**
     * 体系取数流程
     */
    @ConfElement(name = "fundcore_obtain_data_biz_flow")
    private String obtainDataBizFlow;

    /**
     * 取数模板配置
     */
    @ConfElement(name = "fundcore_obtain_data_config")
    private Map<String, List<TemplateAndParamKey>> obtainDataConfig;
    @ConfElement(name = "funcore_obtain_data_by_self_config")
    private Map<String, List<ObtainDateExpressionBo>> obtainDataBySelfConfig = new HashMap<>();

    /**
     * 放款卡类型
     */
    @ConfElement(name = "lend_card_type")
    private Map<String, List<String>> lendCardType;

    /**
     * 资方申请号生成规则
     */
    @ConfElement(name = "fundcore_seq_generate_rule")
    private Map<String, Map<String, SeqGenerateRule>> fundcoreSeqGenerateRule;

    /**
     * 资方提供的还呗商户号
     */
    @ConfElement(name = "bank_merchant_no_config")
    private Map<String, String> bankMerchantNoConfig;

    /**
     * productId的映射值
     */
    @ConfElement(name = "fundcore_product_id_config")
    private Map<String, String> productIdConfig;

    /**
     * 网关配置映射，Key=bankCode +"_" + businessType , value = {"interfaceId":"xx","appId":"xx"}
     */
    @ConfElement(name = "fundgw_mapping_config")
    private Map<String, String> fundGwMapping;

    /**
     * 网关配置映射，Key=bankCode +"_" + businessType , value = {"interfaceId":"xx","appId":"xx"}
     */
    @ConfElement(name = "fundgw_mapping_config")
    private Map<String, GatewayConfig.FundGwMappingConfig> fundGwMappingConfigMap;

    /**
     * 还呗资产对应的资方资产名称
     */
    @ConfElement(name = "fundcore_assetid_data")
    private Map<String, String> fundAssetId;

    /**
     * 不同业务的文件传输类配置信息
     */
    @ConfElement(name = "file_transfer_service_config")
    private Map<String, String> fileTransferServiceName;

    /**
     * 资方分支选择
     */
    @ConfElement(name = "fundcore_bank_biz_decision")
    private Map<String, List<String>> bankBizDecision;

    /**
     * 还款计划来源
     */
    @ConfElement(name = "fundcore_repay_sync_config")
    private Map<String, String> repaySyncConfig;

    @ConfElement(name = "fundcore_offlineRepay_biz_key")
    private Map<String, String> offlineRepayBizkey;

    @ConfElement(name = "fundcore_bank_assetid")
    private Map<String, List<String>> bankAssetidList;

    /**
     * 兰州银行补历史配置
     * 格式：{"startDate":"20230101","endDate":"20260228","daysPerRun":"10"}
     */
    @ConfElement(name = "fundcore_lanzhoubank_backfill_config")
    private Map<String, String> lanzhoubankBackfillConfig;

    /**
     * 资方查询超时时间配置
     */
    @ConfElement(name = "fundcore_query_timeout_config")
    private Map<String, Integer> queryTimeOutConfig;

    /**
     * 绑卡申请BsKey配置
     */
    @ConfElement(name = "fundcore_try_bind_card_bsKey_config")
    private Map<String, String> tryBindCardBsKey;

    /**
     * 人脸识别BsKey配置
     * fundcore_qihu360_face_detect
     */
    @ConfElement(name = "fundcore_face_detect_bsKey_config")
    private Map<String, String> needFaceDetectBsKey;

    /**
     * 绑卡确认BsKey配置
     */
    @ConfElement(name = "fundcore_confirm_bind_card_bsKey_config")
    private Map<String, String> confirmBindCardBsKey;

    /**
     * 资方的配置信息
     */
    @ConfElement(name = "fundcore_bank_properties_config")
    private Map<String, Map<String, Object>> bankProperties = new HashMap<>();

    @ConfElement(name = "assetid_trust_plan")
    private Map<String, List<Map<String, String>>> assetIdTrustPlan;

    /**
     * 单次授信成功后有效天数
     */
    @ConfElement(name = "fundcore_single_credit_effective_day")
    private Map<String, Integer> singleCreditEffectiveDay;

    @ConfElement(name = "fundcore_fund_darkness")
    private JSONObject fundDarkness;

    /**
     * 分段黑暗期配置，可配置多组时间段
     * 例：{"bank":{
     * "begin":{["hh:mm:ss","hh:mm:ss"]},
     * "end":{["hh:mm:ss","hh:mm:ss"]}
     * }}
     * 对应时间段：begin[0]-end[0],begin[1]-end[1]...
     */
    @ConfElement(name = "fundcore_fund_time_frame_darkness")
    private JSONObject fundTimeFrameDarkness = new JSONObject();

    @ConfElement(name = "fundcore_card_support_banks")
    private JSONObject cardSupportBanks;

    //这里配置需要通过Job跑的bizflow
    @ConfElement(name = "fundcore_biz_flow_job_bskey")
    private Map<String, List<String>> bizFlowJobBsKey;

    /**
     * 还款试算BsKey配置
     */
    @ConfElement(name = "fundcore_repay_trial_bsKey_config")
    private Map<String, String> repayTrialBsKey;
    /**
     * 支持使用授信之前生成申请号的资方
     */
    @ConfElement(name = "fundcore_support_pre_crt_credit_apply_no_bank")
    private List<String> supportPreCrtCreditApplyNoBank = Lists.newArrayList();
    /**
     * 文件网关回调配置interface_id
     */
    @ConfElement(name = "fundcore_file_download_map")
    private Map<String, String> fileDownloadMap = Maps.newHashMap();
    @ConfElement(name = "fundcore_file_callback_config")
    private Map<String, List<String>> fileCallbackConfig = Maps.newHashMap();


    /**
     * 借款用途配置
     */
    @ConfElement(name = "fundcore_loan_use_config")
    private Map<String, List<GetLoanUseResp>> loanUseConfig;
    @ConfElement(name = "fundcore_compensateDays")
    private Map<String, Integer> repayCompensateDays = Maps.newHashMap();

    @ConfElement(name = "fundcore_batch_repay_bsKey_config")
    private Map<String, String> batchRepayBsKey = Maps.newHashMap();

    /**
     * 协议代码映射配置
     */
    @ConfElement(name = "fundcore_recharge_contract_config")
    private Map<String, String> contractCodeMap;

    /**
     * 网关合同回调接口id
     */
    @ConfElement(name = "fundcore_filegw_contract_interfaceid")
    private String filegwInterfaceId = "d.zycfc.contract.01";

    @ConfElement(name = "fundcore_max_file_size")
    private Integer maxsize = Integer.MAX_VALUE;
    @ConfElement(name = "fundcore_max_file_size_offset")
    private Integer offsetSize = 1024 * 400;

    /**
     * 需要借款成功后，生成担保协议的bank配置
     */
    @ConfElement(name = "fundcore_need_gen_warr_contract")
    private List<String> needgenWarrContract;

    /**
     * 需要借款成功后，生成担保协议的bank配置
     */
    @ConfElement(name = "fundcore_lend_success_gen_contract_map")
    private Map<String, String> lendSuccessGenContractMap;

    /**
     * 重跑的业务流
     */
    @ConfElement(name = "fundcore_restore_bizflow_configs")
    private String restoreBizflowConfigs = "fundcore_zyxj_lend_data";

    /**
     * 修复的业务流
     */
    @ConfElement(name = "fundcore_query_restore_process")
    private String restoreProcess = "lendQuotaProcess";

    @ConfElement(name = "fundcore_restore_biz_serial")
    private List<String> restoreBizSerials;
    private String old_warranty_switch = "Y";

    @ConfElement(name = "fundcore_lend_file_trans_config")
    private Map<String, String> lendFileTranserConfig = Maps.newHashMap();
    @ConfElement(name = "fundcore_batch_plan_config")
    private Map<String, List<String>> batchPlanConfig = Maps.newHashMap();

    /**
     * 只有第一笔订单需要回灌的协议，Map<bankCode, [template,...]>, template参考{@link cn.caijiajia.fundcore.bo.common.EsignConfig.BankEsignInfo#templateCode}
     */
    @ConfElement(name = "fundcore_first_order_recharge_bank_template")
    private Map<String, List<String>> firstOrderRechargeBankTemplate;

    /**
     * 一次授信
     */
    @ConfElement(name = "fundcore_once_credit_apply")
    private List<String> onceCreditApply = Collections.emptyList();

    /**
     * 支持的放款卡bin
     */
    @ConfElement(name = "fundcore_support_lend_card_bin")
    private Map<String, List<String>> supportLendCardBin = Maps.newHashMap();

    /**
     * 还款宽限期
     */
    @ConfElement(name = "fundcore_repay_grace_period_config")
    private Map<String, Integer> fundcoreRepayGracePeriod = Maps.newHashMap();


    @ConfElement(name = "fundcore_seed_process_strategy_config")
    private Map<String, Map<String, String>> seedStraConf;

    /**
     * 需要获取试算流水号(loanTrialNo)的资方列表
     */
    @ConfElement(name = "fundcore_lend_trial_no_required_banks")
    private List<String> lendTrialNoRequiredBanks = Collections.emptyList();

    /**
     * 还款次数限制
     */
    @ConfElement(name = "fundcore_repay_count_orderno")
    private Map<String, List<String>> fundcoreRepayCountByOrderNo;

    /**
     * 不需要暂停的资方
     */
    @ConfElement(name = "fundcore_no_need_paused")
    private List<String> noNeedPaused = Lists.newArrayList();

    /**
     * 贷后数据状态biz_key
     */
    @ConfElement(name = "fundcore_post_loan_status_bsKey")
    private Map<String, String> postLoanStatusBsKey;

    @ConfElement(name = "fundcore_upload_post_loan_status_bsKey")
    private Map<String, String> uploadPostLoanStatusBzKey;

    /**
     * 资方利率配置
     */
    @ConfElement(name = "fundcore_fund_interest_rate")
    private Map<String, String> fundInterestRate;
    @ConfElement(name = "fundcore_no_siginal_card")
    private List<String> notSignalCards = Lists.newArrayList();

    @ConfElement(name = "fundcore_income_need_translog_list")
    private List<String> incomeNeedTranslogList = Lists.newArrayList();

    /**
     * 联合风控biz_key
     */
    @ConfElement(name = "fundcore_unite_risk_control_bsKey")
    private Map<String, String> uniteRiskControlBsKey;

    /**
     * lpr开关，1-开，0-关
     */
    @ConfElement(name = "fundcore_fund_lpr_switch")
    private Map<String, String> lprSwitch = Maps.newHashMap();

    /**
     * 配置不支持重试的Process名称
     */
    @ConfElement(name = "fundcore_unsupport_retry_process_name")
    private List<String> unSupportRetryProcessName = Lists.newArrayList();

    /**
     * 轻资产授信流程bsKey
     */
    @ConfElement(name = "fundcore_credit_process_bsKey")
    private Map<String, String> creaditProcessBsKey;

    /**
     * 支持轻资产借款试算的资方(临时办法，后续可进行优化)
     */
    @ConfElement(name = "fundcore_support_loan_trial")
    private List<String> supportLoanTrial = Lists.newArrayList();

    /**
     * 根据场景是否需要黑暗期拦截
     */
    @ConfElement(name = "fundcore_need_dark_period_byscene")
    private Map<String, List<String>> needDardPeriodByScene = Maps.newHashMap();

    /**
     * 对账文件加解密参数配置
     */
    @ConfElement(name = "fundcore_recon_cert_config")
    private Map<String, Map<String, String>> reconCertConf;
    /**
     * 联合风控hb审核通过后走授信流程biz_key
     */
    @ConfElement(name = "fundcore_hb_audit_pass_credit_bsKey")
    private Map<String, String> hbAuditPassCreditBsKey;

    /**
     * 根据资方和场景来做限流,
     */
    @ConfElement(name = "fundcore_limit_rate_byscene")
    private Map<String, Map<String, String>> limitRateByScene = Maps.newHashMap();

    /**
     * 支持借款之前生成申请号的资方
     */
    @ConfElement(name = "fundcore_pre_lend_apply_sequence_bank")
    private List<String> supportPreLendApplyGenerateApplyNoBank = Lists.newArrayList();

    /**
     * 轻资产可用分期
     */
    @ConfElement(name = "fundcore_available_stages")
    private Map<String, List<GetAvailableStagesResp>> lightAvailableStages = new HashMap<>();

    /**
     * 轻资产额度查询缓存时间
     */
    @ConfElement(name = "fundcore_light_asset_credit_cache_time")
    public Map<String, Integer> creditCacheTime = new HashMap<>();


    /**
     * 获取token资方配置
     */
    @ConfElement(name = "fundcore_bank_token_info")
    private Map<String, Object> getBankTokenInfo;

    /**
     * 联合风控扩展参数
     */
    @ConfElement(name = "fundcore_unite_risk_control_ext_param")
    private Map<String, UniteRiskControlExtParam> uniteRiskControlExtParam;

    //这里配置需要通过Job跑的特定的bizflow
    @ConfElement(name = "fundcore_specific_biz_flow_job_bskey")
    private Map<String, List<String>> specificBizFlowJobBsKey = new HashMap<>();

    /**
     * 授信业务流Key
     */
    @ConfElement(name = "fundcore_credit_bsKey_config")
    private Map<String, String> creditBsKey;
    /**
     * 对客还款日提前天数配置
     */
    @ConfElement(name = "fundcore_customer_reapy_day_config")
    private Map<String, Integer> customerRepayDayConf = Maps.newHashMap();

    /**
     * 轻资产同步给核心还款信息业务流
     */
    @ConfElement(name = "fundcore_sync_loan_stage_bsKey")
    private Map<String, String> syncLoanStageBsKey = new HashMap<>();


    @ConfElement(name = "fundcore_fund_available_stages")
    private Map<String, Object> availableStages = new HashMap<>();

    @ConfElement(name = "fundcore_down_file_bsKey")
    private Map<String, String> downFileBsKey;

    /**
     * 二次授信
     */
    @ConfElement(name = "fundcore_second_credit_apply")
    private List<String> supSecondCreditApply = Collections.emptyList();

    /**
     * 最长查询代偿天数
     */
    @ConfElement(name = "fundcore_max_compensate_day")
    private Integer maxCompensateDay = 5;

    /**
     * 招联修复数据使用
     */
    @ConfElement(name = "fundcore_mucfc_fix_data")
    private List<String> mucfcFixData;

    /**
     * 回购列表
     */
    @ConfElement(name = "fundcore_buyback_list")
    private String buybackList;

    @ConfElement(name = "fundcore_claim_days")
    private Map<String, Object> claimDays = Maps.newHashMap();

    /**
     * 资方放款、授信查询时间配置
     */
    @ConfElement(name = "fundcore_query_wait_time_config")
    private Map<String, Map<String, Integer>> queryWaitTimeConf = Maps.newHashMap();

    /**
     * 特定时间根据场景加入的黑暗期
     */
    @ConfElement(name = "fundcore_fund_specific_darkness")
    private Map<String, Map<String, String>> fundSpecificDarkPeriod = Maps.newHashMap();
    @ConfElement(name = "fundcore_fund_nonsupport_card_list")
    private JSONObject nonsupportCard = JSONObject.parseObject("{\n" + "\"FUQIHXB\":[\n" + "\"光大银行\"\n" + "]\n" + "}");


    @ConfElement(name = "fundcore_prerepay_channel")
    private Map<String, Map<String, String>> channelByAssetId = Maps.newHashMap();

    @ConfElement(name = "fundcore_loan_end_by_assetid")
    private Map<String, List<String>> loanEndByAssetId = Maps.newHashMap();

    /**
     * 配置支持绑定资金方openId的资方名称 如FENQILEFUND
     */
    @ConfElement(name = "fundcore_support_bind_openid_config")
    private List<String> supportBindOpenIdConfig;

    /**
     * 配置资金方名称，当资金方的提前结清接口和正常到期还款接口不同时使用
     */
    @ConfElement(name = "fundcore_support_early_settle")
    private List<String> supportEarlySettle;

    @ConfElement(name = "fundcore_mq_no_perform")
    private Map<String, Map<String, String>> mqNoPerform = Maps.newHashMap();

    /**
     * job补件信息配置
     */
    @ConfElement(name = "fundcore_supplement_info_config")
    private Map<String, Map<String, String>> fundSupplementInfo = Maps.newHashMap();

    /**
     * 最大代偿天数
     * key: 资方名称
     * value: 最大代偿天数
     */
    @ConfElement(name = "fundcore_repay_max_compensate_day_config")
    private Map<String, Integer> fundcoreRepayMaxCompensateDay = Maps.newHashMap();

    /**
     * 额度计算公式
     */
    @ConfElement(name = "fundcore_credit_limit_config")
    private Map<String, CreditLimitConfig> creditLimitConfig = Maps.newHashMap();

    /**
     * 根据响应码将资方授信状态更新为拒绝DENIED
     * key为资方名称，vlaue为响应码list
     */
    @ConfElement(name = "fundcore_credit_status_denied_code")
    private Map<String, List<String>> creditStatusDeniedCode = Maps.newHashMap();

    /**
     * 授信阶段需要上传协议
     */
    @ConfElement(name = "fundcore_credit_need_to_upload_esign")
    private Map<String, String> creditNeedToUploadEsign = Maps.newHashMap();

    /**
     * 还款失败暂停时间配置
     * key-资方
     * value-暂停时间，单位：分钟
     */
    @ConfElement(name = "fundcore_repay_fail_paused_minute")
    private Map<String, Integer> repayFailPausedMinute = Maps.newHashMap();

    /**
     * 撞库有效时间
     * key：资方名称
     * value：撞库有效时间（单位：分钟）
     */
    @ConfElement(name = "fundcore_credit_check_valid_minute_config")
    private Map<String, Integer> fundcoreCreditCheckValidMinute = Maps.newHashMap();

    @ConfElement(name = "fundcore_config_migration_flag")
    private Map<String, String> configMigrationFlag = Maps.newHashMap();

    /**
     * 需要借款失败后，生成协议的bank配置
     */
    @ConfElement(name = "fundcore_lend_fail_gen_contract_map")
    private Map<String, String> lendFailGenContractMap;

    @ConfElement(name = "fundcore_input_item_key_cache_time")
    private Map<String, Map<String, Integer>> inputItemKeyCacheTime;


    /**
     * 放款前验证是否需要绑卡的资方
     * 按照标准文档对接的轻资产专用
     */
    @ConfElement(name = "fundcore_prelend_bind_card_check")
    private List<String> preLendBindCardCheck = new ArrayList<>();

    /**
     * 证件更换需要同步通知的资方列表
     * 按应用名区分，如{ "fundcoref":[ "PPDAIFUND" ] }
     */
    @ConfElement(name = "fundcore_id_card_change_notify_banks")
    private Map<String, List<String>> idCardChangeNotifyBanks = new HashMap<>();

    /**
     * 证件更换需要同步通知的bizFlow
     * 按应用名区分，如{ "PPDAIFUND": "xxx" }
     */
    @ConfElement(name = "fundcore_id_card_change_notify_bzkey")
    private Map<String, String> idCardChangeNotifyBzKeys = new HashMap<>();

    /**
     * 证件更换标准流程需要同步通知的资方列表
     * 按应用名区分，如{ "fundcoref":[ "ORANGEFUND" ] }
     */
    @ConfElement(name = "fundcore_standard_id_card_change_notify_banks")
    private Map<String, List<String>> standardIdCardChangeNotifyBanks = new HashMap<>();

    /**
     * 证件更换标准流程需要同步通知的bizFlow
     * 按应用名区分，如{ "ORANGEFUND": "xxx" }
     */
    @ConfElement(name = "fundcore_standard_id_card_change_notify_bzkey")
    private Map<String, String> standardIdCardChangeNotifyBzKeys = new HashMap<>();

    /**
     * 发送报文网关不用打印日志的配置
     */
    @ConfElement(name = "fundcore_not_print_log")
    private List<String> notPrintLog = new ArrayList<>();

    /**
     * 授信阶段文件流
     */
    @ConfElement(name = "fundcore_credit_need_to_upload_picIo")
    private List<String> creditNeedToUploadPicIo = new ArrayList<>();


    /**
     * 放款流程是否有未返回终态的订单
     */
    @ConfElement(name = "fundcore_hold_unknown_order_fund")
    private List<String> holdLendUnknownOrderFund = new ArrayList<>();

    /**
     * 放款流程在贷订单，拒绝新的放款申请
     */
    @ConfElement(name = "fundcore_refuse_nopayoff_order_fund")
    private List<String> refuseLendNoPayOffOrderFund = new ArrayList<>();

    /**
     * 绑卡动码不发送 直接置成功
     */
    @ConfElement(name = "fundcore_try_bind_direct_valid")
    private String tryBindDirectValid = "YES";


    /**
     * 功能灰度开关
     */
    @ConfElement(name = "fundcore_function_gray_switch")
    private FunSwitchSmartGrayConfig funGrayConfig;

    /**
     * 多笔订单同时还款等待时间
     */
    @ConfElement(name = "fundcore_check_unknown_order_timeout")
    private Integer delayTime = 100000;

    /**
     * 已签协议匹配规则
     */
    @ConfElement(name = "fundcore_contract_url_filter_regex")
    private Map<String, String> contractUrlFilterRegex;

    /**
     * 多笔订单同时还款需要等待的轻资产资方list
     */
    @ConfElement(name = "fundcore_check_unknown_order_bank_list")
    private List<String> checkBankList = new ArrayList<>();

    /**
     * 额度信息同步
     */
    @ConfElement(name = "fundcore_creditInfo_Sync_bzKey")
    private Map<String, String> creditInfoSyncKey = new HashMap<>();

    /**
     * 不同资方用户注销的code集合
     */
    @ConfElement(name = "fundcore_cancel_user_code_list")
    private JSONObject codeList = new JSONObject();

    /**
     * 需要调用资方接口确认是否需要绑卡
     */
    @ConfElement(name = "fundcore_support_try_bind_query_banks")
    private List<String> supportTryBindCardQueryBanks = new ArrayList<>();

    /**
     * 临时拦截，取消JOB执行
     */
    @ConfElement(name = "fundcore_temp_cancel_job_app_list")
    private List<String> tempCancelJobAppList = new ArrayList<>();

    /**
     * 资方工作日配置
     */
    @ConfElement(name = "fundcore_work_day_conf")
    private Map<String, List<String>> workDayConfList = Maps.newHashMap();

    /**
     * 需要通过Job跑的协议回灌bizflow
     */
    @ConfElement(name = "fundcore_recharge_biz_flow_job_bskey")
    private Map<String, List<String>> rechargeBizFlowJobBsKey = new HashMap<>();

    @ConfElement(name = "fundcore_ht_pre_repay_special_order_no")
    private List<String> htPreRepaySpecialOrderNo = new ArrayList<>();

    /**
     * 还款试算可以置失败的资方配置
     */
    @ConfElement(name = "fundcore_repay_trial_fail_fund")
    private List<String> repayTrialFailFund = new ArrayList<>();

    /**
     * 信托资金包结束时间配置
     */
    @ConfElement(name = "fundcore_trust_assetId_end_time")
    private Map<String, Map<String, String>> trustAssetIdEndTime = Maps.newHashMap();

    /**
     * 轻资产配置授信超时失败时间
     */
    @ConfElement(name = "fundcore_light_credit_failed_time")
    private Map<String, Integer> lightCreditFailedTime = Maps.newHashMap();

    @ConfElement(name = "fundcore_flow_restore_size")
    private Integer flowRestoreSize = 500;

    @ConfElement(name = "fundcore_order_manual_handler_config")
    private Map<String, Map<String, String>> orderManualHandlerConfig;

    @ConfElement(name = "focusloan_lend_annualfeerate_limit_map")
    private Map<String, JSONObject> focusLoanLendAnnualFeeRateLimitMap;

    @ConfElement(name = "fundcore_card_support_type_banks")
    private Map<String, List<String>> cardSupportTypeBanks = new HashMap<>();

    @ConfElement(name = "fundcore_compensation_cert_external_data")
    private Map<String, CertExternalData> certExternalDataMap = Maps.newHashMap();

    @ConfElement(name = "fundcore_cert_handler_banks_data")
    private CertHandlerBanksBo certHandlerBanksBo;

    @ConfElement(name = "fundcore_history_cert_start_times")
    private Map<String, HistoryCertExcBo> historyCertStartTimes = Maps.newHashMap();

    /**
     * 凭证文件申请配置
     */
    @ConfElement(name = "fundcore_fund_cert_file_apply_config")
    private Map<String, CertFileApplyConfigBo> certFileApplyConfig = Maps.newHashMap();

    /**
     * 断直连资方，请求模式
     * {
     * "cutLineSubmitInfo":["AIBANK"] 是否在授信前调用信息提交
     * "cutLineCreditApply":["SRCBANK"] 授信申请走断直连
     * "cutLineLendApply":["SRCBANK"] 放款申请走断直连
     * "cutLineIncreaseApply":["SRCBANK"] 调额申请走断直连
     * }
     */
    @ConfElement(name = "fundcore_cut_line_request_model")
    private Map<String, List<String>> cutLineRequestModel = Maps.newHashMap();

    /**
     * 凭证证明文件类型申请配置
     */
    @ConfElement(name = "fund_certificate_apply_file_conf")
    private Map<String, Object> certificateApplyFileConf = Maps.newHashMap();

    /**
     * bizFlow迁移1.5灰度配置
     * "bank"{
     * 1.4:1.5
     * }
     */
    @ConfElement(name = "fundcore_biz_flow_gray_conf")
    private Map<String, Map<String, String>> bizFlowGrayConf = Maps.newHashMap();

    /**
     * 凭证证明类型申请配置
     */
    @ConfElement(name = "fund_certificate_apply_conf")
    private List<String> certificateApplyConf = new ArrayList<>();

    /**
     * 不支持线上开具凭证资方的拦截通知文案 bank -> 文案（仅债转订单发送，非债转订单静默拦截）
     * {
     *     "XZTRUSTV2": "债转订单，不支持线上开具凭证"
     * }
     */
    @ConfElement(name = "fund_certificate_notapply_notify_conf")
    private Map<String, String> certificateNotApplyNotifyConf = Maps.newHashMap();

    /**
     * 资方复借间隔天数
     */
    @ConfElement(name = "fundcore_reloan_days")
    private Map<String, Integer> reloanDaysMap = Maps.newHashMap();

    /**
     * 放款单生命周期节点配置
     */
    @ConfElement(name = "fundcore_stage_order_life_cycle_node_conf")
    private Map<String, Object> stageOrderLifeCycleNodeConf = Maps.newHashMap();

    /**
     * 非业务相关业务流配置
     */
    @ConfElement(name = "fundcore_non_business_flow_conf")
    private Map<String, List<String>> nonBusinessFlowConf = Maps.newHashMap();

    /**
     * 资方桶名
     */
    @ConfElement(name = "fundcore_cert_bucket_mapping_conf")
    private Map<String, String> certBucketMapping = Maps.newHashMap();

    /**
     * 非标准协议FileGenerateConfigs配置
     */
    @ConfElement(name = "fundcore_contract_migrate_file_generate_conf")
    private Map<String, Map<String, Object>> contractFileGenerateConfigs = Maps.newHashMap();

    /**
     * 授信字段校验规则配置: bank -> 规则列表
     * 由 {@code CreditFieldRuleCheckProcess} 节点消费, 在业务流图中插入该节点后, 按 bank 取规则进行字段合规校验.
     *
     * <p><b>REGEX_MATCH 配置注意</b>: 禁用嵌套量词如 {@code (a+)+} / {@code (.*)*} 等灾难性回溯模式,
     * Java 标准 Pattern 不支持执行超时, 误配会导致授信线程 CPU 飙升甚至雪崩.</p>
     *
     * <p><b>SPEL_EXPR 配置注意</b>: 表达式上下文已限定为只读数据绑定, dataJson 通过 {@code #data} 变量访问,
     * 推荐用 indexer 形式如 {@code #data['idAddress']?.length() > 10}.
     * 禁止使用类型引用 {@code T(...)} / 构造调用 {@code new ...} / Bean 引用 {@code @beanName}.</p>
     */
    @ConfElement(name = "fundcore_credit_field_rule_check_config")
    private Map<String, List<CreditCheckRuleBo>> creditFieldRuleCheckConfig = new HashMap<>();

    /**
     * dcp提前还当期还款
     */
    @ConfElement(name = "dcp_early_repay_curr_plan_gary_uid_conf")
    private List<String> dcpEarlyRepayCurrPlanGrayUidConf = new ArrayList<>();

    /**
     * 资金功能by业务场景，资方加uid灰度配置 bank = bank/assetId
     * {@link cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum}
     * <p>
     * {@link cn.caijiajia.fundcore.bo.common.StandardBusinessGrayBo}
     */
    @ConfElement(name = "fundcore_standard_business_gray_banks")
    private Map<String, JSONObject> businessGrayBanks = new HashMap<>();

    /**
     * 授信共享组配置，后续用参数控制台的配置
     * "bank":{
     * "1":[assetId1,assetId2],
     * "2":[assetId3,assetId4],
     * "3":[assetId5]
     * }
     */
    @ConfElement(name = "fundcore_share_group_conf")
    private Map<String, Map<String, List<String>>> shareGroupConf = Maps.newHashMap();

    /**
     * 资方查询超时时间配置
     */
    @ConfElement(name = "fundcore_lend_msg_delay_time")
    private Map<String, Integer> lendMsgDelayTime = new HashMap<>();

    /**
     * 额度产品类型配置
     * CASH/BT/API_ASSET = API_ASSET_LV1 HB_MICROCREDIT_LV1
     * ENJOY_PAY/FUN_PAY = HB_MICROCREDITBILL_LV1
     */
    @ConfElement(name = "fundcore_limit_business_type")
    private Map<String, List<String>> limitBusinessTypeMap = new HashMap<>();

    /**
     * 业务流重试次数校验
     * {lend/credit:{bank:123}}
     */
    @ConfElement(name = "fundcore_biz_flow_retry_limit_conf")
    private Map<String, Map<String, Integer>> bizFlowRetryLimitConf = new HashMap<>();

    /**
     * 协议回灌补推confplus配置
     */
    @ConfElement(name = "fundcore_repush_contract_recharge_conf")
    private Map<String, Map<String, Object>> contractRechargeConf = Maps.newHashMap();

    /**
     * 人行/资信 : 是否推送小贷,返回资信结果
     * "00":"false#SUCCESS#协议缺失兼容场景",
     * "01":"false#SUCCESS##协议缺失兼容场景",
     * "10":"true#SUCCESS#成功",
     * "11":"true#SUCCESS#缺少协议",
     */
    @ConfElement(name = "fundcore_focusloanxd_gray_temp_conf")
    private Map<String, String> focusloanxdGrayTempConf = Maps.newHashMap();

    /**
     * 资方回调通知的时候,支持发送订单生命周期到fundwall的业务场景
     */
    @ConfElement(name = "fundcore_fund_call_back_send_msg_biz_type")
    private List<String> fundCallBackSendMsgBizType = new ArrayList<>();

    @ConfElement(name = "fundcore_get_assetId_from_conf")
    private Map<String, String> assetIdByConfig = Maps.newHashMap();


    @ConfElement(name = "fundcore_sync_stage_fail_day")
    private Integer syncStageFailDay = 1;

    /**
     * 工作日配置
     * key:年份，value:工作日列表
     */
    @ConfElement(name = "fundcore_workday")
    private Map<String, List<String>> workDayMap;

    /**
     * 处理文件并发线程数量
     */
    @ConfElement(name = "fundcore_deal_file_thread_num")
    private Integer dealFileThreadNum = 5;

    /**
     * 业务流表查询sql上的force index开关
     */
    @ConfElement(name = "fundcore_bf_flow_info_forceindex_flag")
    private String forceindexFlag = "NO";

    /**
     * 轻资产用户注销检查相关配置
     */
    @ConfElement(name = "fundcore_light_asset_user_deregister_check_config")
    private final Map<String, Object> lightAssetUserDeregisterCheckConfig = new HashMap<>();


    /**
     * 获取资金标准取数模版配置
     * key为输出的标准key，value为取数配置bo
     *  "customerInfo": {
     *         "obtainType": "RPC",
     *         "sourceSystem": "customercenter",
     *         "sourceService": "getUserApplyInfo",
     *         "spelExpression": "@obtainUserInfoService.getUserInfo(#this.getLendForm().getUid())",
     *         "defaultValue": "",
     *         "paramKeys": "",
     *         "fallbackDataKeys": []
     *     },
     */
    @ConfElement(name = "fundcore_obtain_template_conf")
    private final Map<String, DynamicObtainDataBo> obtainTemplateConf = new HashMap<>();

    /**
     * 用于将hengine里面的配置转移到标准配置的一个映射关系
     * key为hengine的配置key，value为标准配置key
     */
    @ConfElement(name = "fundcore_obtain_key_mapping")
    private final Map<String, Map<String, String>> obtainKeyMapping = new HashMap<>();

    /**
     * 获取资金标准取数配置关系
     * key为场景，value是common/bank/asset下的取数key
     * {
     *   "CREDIT": {
     *     "COMMON": ["lendComParams","userOccupationInfo","ipv6ProxyCodeInfo","customerMainInfo","hbCreditLimitByRisk"],
     *     "BANK": {"FOCUS_LOAN_XD": ["idImageAndLiveImageSupplier","cardInfoByUid"]},
     *     "ASSET": {"FOCUS_LOAN_XD_XXX": []}
     *   }
     * }
     */
    @ConfElement(name = "fundcore_obtain_config_relate")
    private final Map<String, JSONObject> obtainConfigRelate = new HashMap<>();

    /**
     * 放款试算，授信，放款，绑卡等业务场景，错误码标准化映射配置
     */
    @ConfElement(name = "fundcore_standard_error_code_map")
    private Map<String, Map<String, Object>> standardErrorCodeMap = Maps.newHashMap();

    /**
     * 客服工单对接配置
     * <p>
     * 附件下载-出口网关 host 替换映射收敛在 key "egress_gateway_host_map" 下：
     * - 外层 key: 资方编码 (channel, 如 ZYCFCV6)
     * - 内层 key: 资方原始下载链接 host (如 fg-sit.hnzycfc.com)
     * - 内层 value: 出口网关 host (如 egress-sit.shuhe.com)
     * - 匹配规则: fileUrl.contains(host)
     * <p>
     * 客服系统完结状态集合收敛在 key "completed_status" 下，结构 completed_status.mapping.list：
     * - list: 完结状态码字符串数组 (如 ["completed", "closed", "pendingReview"])
     * - 用途: 判定 handleStatus 是否为完结态，缺省值见 WorkOrderService.COMPLETED_STATUS_SET
     */
    @ConfElement(name = "fundcore_work_order_config")
    private Map<String, Map<String, Map<String, Object>>> workOrderConfig;

    /**
     * 漂洗IP以及GPS
     * {
     *   "ZXBANK": {
     *     "IPAndGPS": ["辽宁省"]
     *   },
     *   "MSXF": {
     *     "IPAndGPS": ["湖南省"]
     *   }
     * }
     */
    @ConfElement(name = "fundcore_ip_gps_reset")
    private Map<String, Map<String, List<String>>> fundIpGpsReset = Maps.newHashMap();

    /**
     * hengine的key映射关系
     */
    @ConfElement(name = "fundcore_hengine_key_mapping")
    private Map<String,String> hengineKeyMapping = Maps.newHashMap();


    /**
     * 资方动码后置资方列表
     */
    @ConfElement(name = "fundcore_postposition_asset_conf")
    private List<PostpositionAssetBo> postpositionAssetBoList = Lists.newArrayList();
}
