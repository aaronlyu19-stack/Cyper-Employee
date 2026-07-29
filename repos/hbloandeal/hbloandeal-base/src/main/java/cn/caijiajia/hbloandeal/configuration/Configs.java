package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.debitaccount.common.bo.OpenAccountSupportCard;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.hbapplycollector.common.vo.loan.supplement.LoanSupplementItem;
import cn.caijiajia.hbloandeal.bo.*;
import cn.caijiajia.hbloandeal.bo.card.CardMsgConfig;
import cn.caijiajia.hbloandeal.bo.card.*;
import cn.caijiajia.hbloandeal.bo.configs.HomeInfoConf;
import cn.caijiajia.hbloandeal.bo.configs.*;
import cn.caijiajia.hbloandeal.bo.enjoylend.ProgressBarConfig;
import cn.caijiajia.hbloandeal.bo.equity.EquityBuyPageConfBo;
import cn.caijiajia.hbloandeal.bo.equity.EquityBuyPageLayoutComponentBo;
import cn.caijiajia.hbloandeal.bo.equity.EquityHoldConfBo;
import cn.caijiajia.hbloandeal.bo.h5.*;
import cn.caijiajia.hbloandeal.bo.imprest.ImpRestConfig;
import cn.caijiajia.hbloandeal.bo.legacy.*;
import cn.caijiajia.hbloandeal.bo.lendv2.LendLocationConfigInfo;
import cn.caijiajia.hbloandeal.bo.lendv2.NoticeInfo;
import cn.caijiajia.hbloandeal.bo.loan.DarkPeriodConfig;
import cn.caijiajia.hbloandeal.bo.preloan.*;
import cn.caijiajia.hbloandeal.bo.repay.FeeDetailDescriptionModule;
import cn.caijiajia.hbloandeal.bo.repay.PendingUrl;
import cn.caijiajia.hbloandeal.bo.route.BankAssetBo;
import cn.caijiajia.hbloandeal.bo.supplement.SupplementJumpInfoConfig;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.bo.repay.DeductRule;
import cn.caijiajia.hbloandeal.common.bo.repay.PopInfo;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayDetailConfigBo;
import cn.caijiajia.hbloandeal.common.resp.h5.H5FaceOcrBaseInfo;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponent;
import cn.caijiajia.hbloandeal.lend.layout.LendLayoutComponentData;
import cn.caijiajia.hbloandeal.lend.resp.BankRateInfo;
import cn.caijiajia.hbloandeal.lend.resp.RateInfo;
import cn.caijiajia.hbloandeal.lend.resp.TryLendResp;
import cn.caijiajia.hbloandeal.lend.v2.common.AlertInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.ExitInterceptInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.LendTipInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.WaitingTimeInfo;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.LightAssetGuideResp;
import cn.caijiajia.hbloandeal.lend.v3.*;
import cn.caijiajia.hbloandeal.lend.v4.CouponLendConfigBo;
import cn.caijiajia.hbloandeal.lend.v4.EquityPopUpBo;
import cn.caijiajia.hbloandeal.repay.bo.SoldOrderRepayConfBo;
import cn.caijiajia.hbloandeal.repay.bo.UncooperativeAssetInfo;
import cn.caijiajia.hbloandeal.repay.bo.UncooperativeAssetInfoV2;
import cn.caijiajia.hbloandeal.vo.ApplyInfoTemplateVo;
import cn.caijiajia.hbloandeal.vo.configs.AppTemplateConfig;
import cn.caijiajia.hbloandeal.vo.configs.CardTemplateConfig;
import cn.caijiajia.hbloandeal.vo.configs.MainPageChannelConfig;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.loanproduct.common.constant.PointEnum;
import cn.caijiajia.loanutil.bo.BankConfigBo;
import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@AppConf
@Getter
public class Configs {

    /**
     * 轻资产资方明细名称配置
     */
    @ConfElement(name = "hbloandeal_repay_detail_configs")
    private Map<String, RepayDetailConfigBo> repayDetailConfig;

    /**
     * 查询指定资方是否有省份
     */
    @ConfElement(name = "hbloandeal_specified_asset_bank")
    private List<String> specifiedAssetBank;

    /**
     * 支持by资方将“担保费”配置成特定的名称，如“保险费”
     */
    @ConfElement(name = "hbloandeal_by_asset_warranty_fee")
    private Map<String, String> byAssetWarrantyFee;

    /**
     * 服务端lend_ip_proxy落表前进行判断，为以下任何一个开头的则落表，否则不需要落表
     */
    @ConfElement(name = "hbloandeal_remote_address_list_config")
    private List<String> remoteAddressListConfig;

    /**
     * 倒计时配置
     */
    @ConfElement(name = "lend_submit_return_countdown_time_config")
    private LendCountDownTimeConfig lendCountdownConfig;

    /**
     * 轻资产借款流程--还款计划展示明细
     */
    @ConfElement(name = "hbloandeal_light_repay_plan_details_config")
    private Map<String, String> lightRepayPlanDetailsConfig;

    /**
     * 首借自动试算金额比例
     */
    @ConfElement(name = "hbloandeal_auto_trial_scheme_ratio")
    private String autoTrialSchemeRatio;

    /**
     * 获取优惠券列表-请求优惠券的券类型
     */
    @ConfElement(name = "hbloandeal_coupon_list_couponTypes")
    private String couponListCouponTypes;


    /**
     * 额度信息优化
     */
    @ConfElement(name = "hbloandeal_get_limit_info_switch")
    private Integer limitInfoSwitch = 0;

    /**
     * 我的待还链接
     */
    @ConfElement(name = "hbloandeal_pending_url")
    private PendingUrl pendingUrl;

    /**
     * 资方名称从配置中心取
     */
    @ConfElement(name = "hbloandeal_pending_v2_config")
    private PendingV2Config pendingV2Config;

    /**
     * 待还页面还款全链路最新配置
     */
    @ConfElement(name = "hbloandeal_pending_new_config")
    private PendingV2Config pendingNewConfig;

    /**
     * 资方名称从配置中心取
     */
    @ConfElement(name = "hbloandeal_bank_name_switch")
    private Integer bankNameSwitch = 0;

    /**
     * 联合贷借款 2.0 开关
     * >1050499 为1
     */
    @ConfElement(name = "hbloandeal_union_lend_v2_switch")
    private Integer unionLendV2Switch = 0;

    /**
     * 联合放款配置
     * [
     * "MSXF_UNION"
     * ]
     */
    @ConfElement(name = "hbloandeal_union_loan_asset")
    private List<String> unionLoanAssetConfig;

    /**
     * 还款结果页提示话术支持by资方权重选择  数字越大优先级越高
     */
    @ConfElement(name = "hbloandeal_assetId_weight")
    private Map<String, Integer> assetIdWeight;

    /**
     * 还款结果页提示话术支持by资方配置
     */
    @ConfElement(name = "hbloandeal_by_assetid_return_repay_prompt")
    private Map<String, String> byAssetIdReturnRepayPrompt;

    /**
     * 待还数据是否容忍开关
     */
    @ConfElement(name = "hbloandeal_tradeorder_tolerate_switch")
    private Integer tradeorderTolerateSwitch = 0;

    /**
     * 特殊期数
     */
    @ConfElement(name = "hbloandeal_special_stages")
    private List<Integer> specialStages = Lists.newArrayList(9, 18, 24);


    /**
     * 我的待还接口优化开关
     */
    @ConfElement(name = "hbloandeal_pending_repayment_switch")
    private Integer pendingRepaymentSwitch = 0;

    /**
     * 还款订单失败结果处理开关：1
     */
    @ConfElement(name = "hbloandeal_repay_log_status_switch")
    private Integer repayLogStatusSwitch = 0;

    /**
     * 我的账单订单业务类型展示
     */
    @ConfElement(name = "hbloandeal_pending_repay_businessDesc")
    private Map<String, JSONObject> pendingRepayBusinessDescConfig;

    /**
     * 轻资产资方
     */
    @ConfElement(name = "hbloandeal_seamless_bank")
    private List<String> seamlessBanks;

    /**
     * 银行卡图片
     */
    @ConfElement(name = "payment_bank_picture_urls")
    private Map<String, Map<String, String>> bankPictureUrls;

    /**
     * 银行logo的URL
     */
    @ConfElement(name = "loan_bank_configs")
    private BankConfigBo bankConfig;

    /**
     * H5首页卡片配置
     */
    @ConfElement(name = "hbloandeal_card_template_config")
    private CardTemplateConfig cardTemplateConfig;

    /**
     * H5首页渠道配置
     */
    @ConfElement(name = "hbloandeal_mainPage_channel_config")
    private MainPageChannelConfig channelConfig;

    /**
     * H5最小可用金额
     */
    @ConfElement(name = "hbloandeal_min_available_limit_config")
    private Integer minAvailableLimit;

    /**
     * 还享花-溢缴款提现主页
     */
    @ConfElement(name = "hbloandeal_overPayCash_page")
    private Map<String, String> overPayCashPageConfigs;

    /**
     * 还享花-溢缴款-富文本
     */
    @ConfElement(name = "hbloandeal_overPayment_richText")
    private Map<String, Object> overPaymentRichTextConfigs;

    /**
     * 我的银行卡页配置
     */
    @ConfElement(name = "hbloandeal_user_card_msg_config")
    private UserCardMsgConfig userCardMsgConfig;

    /**
     * 试算富文本内容配置
     */
    @ConfElement(name = "hbloandeal_scheme_content_config")
    private SchemeContentConfig schemeContentConfig;

    /**
     * 特殊还款日
     */
    @ConfElement(name = "hbloandeal_special_repay_date_tip_config")
    private String specialRepayDateTipConfig;

    @ConfElement(name = "hbloandeal_trial_config")
    private TrialConfig trialConfig;

    /**
     * 产品开关（随借随还）
     */
    @ConfElement(name = "hbloandeal_switch_config")
    private SwitchConfig switchConfig;

    /**
     * 借款产品支持配置
     */
    @ConfElement(name = "lendengine_product_support_bank_config")
    private Map<String, List<String>> productSupportBank;

    /**
     * 缓存过期时间
     */
    @ConfElement(name = "hbloandeal_redis_timeout")
    private Integer redisTimeout = 1;

    /**
     * 还款结果页标题描述配置
     */
    @ConfElement(name = "hbloandeal_confirm_lend_msg_mapping")
    private Map<String, Map<String, String>> confirmLendMsg;

    /**
     * 还款结果页详情配置
     */
    @ConfElement(name = "hbloandeal_confirm_lend_result")
    private Map<String, ItemBo> confirmLendResult;

    /**
     * 溢缴款提现 mock开关 1,开
     */
    @ConfElement(name = "hbloandeal_withDraw_mock_flag")
    private Integer withDrawMockFlag;

    /**
     * 各功能支持的最低客户端版本配置
     */
    @ConfElement(name = "hbloandeal_app_version_supported")
    private AppVersionConfig appVersionConfig;

    @ConfElement(name = "hbloandeal_boc_configs")
    private BocConfigs bocConfigs;

    //是否在停机维护
    @ConfElement(name = "hbloandeal_available_repay_time")
    private JSONObject availableRepayTime;

    //需要去bankgateway查询卡的银行渠道列表
    @ConfElement(name = "hbloandeal_card_call_bankgateway_bank_list")
    private List<String> cardCallBankgatewaybanks;

    /**
     * 提前结清需要控制资方的列表
     */
    @ConfElement(name = "hbloandeal_early_repay_bank_list")
    private List<String> earlyRepayBankNameList;

    @ConfElement(name = "hbloandeal_asset_lite_early_repay_msg")
    private Map<String, OrderEarlyRepayMsgBo> assetLiteEarlyRepayMsg;

    @ConfElement(name = "hbloandeal_early_repay_prompt")
    private EarlyRepayConfig earlyRepayConfig;

    /**
     * 还款首期日限制
     */
    @ConfElement(name = "hbloandeal_repay_limit")
    private Map<String, RepayLimitConf> repayLimit;

    /**
     * 还款置灰限制
     */
    @ConfElement(name = "hbloandeal_order_gray")
    private OrderGrayConf orderGrayConf;

    /**
     * 还款黑暗期
     */
    @ConfElement(name = "hbloandeal_darkPeriod")
    private Map<String, Map<PointEnum, DarkPeriodConfig>> darkPeriodConfig;

    /**
     * mock开关 1,开
     */
    @ConfElement(name = "hbloandeal_cant_repay_banklist")
    private List<String> cantRepayBanklist = new ArrayList<>();

    //动码话术配置
    @ConfElement(name = "hbloandeal_vcode_config")
    private VcodeConfig vcodeConfig;

    @ConfElement(name = "hbloandeal_debit_card_list_config")
    private DebitCardListConfig debitCardListConfig;

    /**
     * {
     * "setCardMsg": "更改自动还款卡仅会影响相同放款机构的订单还款，其他放款机构的自动还款卡保持不变。",
     * "bindCardNoSupport": "当前机构不支持该银行卡",
     * "assetLiteSetDefaultCardFail": "设置默认卡失败，请去我的银行卡主动设置。"
     * }
     */
    @ConfElement(name = "hbloandeal_card_msg")
    private CardMsgConfig cardMsgConfig;

    @ConfElement(name = "hbloandeal_user_card_list_config")
    private UserCardListConfig userCardListConfig;

    /**
     * 银行卡展示相关，startColor，endColor, logo
     */
    @ConfElement(name = "hbloandeal_bank_card_view")
    private Map<String, CardView> cardViewSettings = Maps.newHashMap();

    @ConfElement(name = "loan_account_block_contract_new")
    private Map<String, JSONObject> accountBtBlock;

    @ConfElement(name = "hbloandeal_loan_select_config")
    private Integer loanSelectConfig = 0;

    @ConfElement(name = "hbloandeal_firstLend_Optimize")
    private Integer firstLendOptimize = 1;


    /**
     * 最小可借金额
     */
    @ConfElement(name = "hbloandeal_min_lend_amount_config")
    private Map<String, Map<String, Integer>> lendMinAmountConfig;


    /**
     * 开户资方配置
     * [
     * "FENGJR_HEAVY",
     * "SSJ",
     * "JINDAN",
     * "WACAI",
     * "SELF_P2P",
     * "HFB_V2",
     * "ZRB",
     * "CCICBANK",
     * "ZAFR"
     * ]
     */
    @ConfElement(name = "lendengine_need_open_account_banks_config")
    private List<String> needOpenAccountBanks;

    @ConfElement(name = "hbloandeal_default_blocked_message")
    private Map<String, String> defaultBlockedMessage;

    @ConfElement(name = "loanproduct_cash_proposes")
    private List<LendPurpose> cashLoanProposes;


    /**
     * 二次路由结果信息
     */
    @ConfElement(name = "hbloandeal_reroute_result_tip")
    private String reRouteResultTip;

    /**
     * 客户单埋点业务类型配置
     */
    @ConfElement(name = "hbloandeal_trackName_bizType")
    private Map<String, String> trackNameBizType;

    //人行协议弹框配置
    @ConfElement(name = "pbc_agreement_pop_config")
    private Map<String, PbcAgreementPopBo> pbcAgreementPopConfig;

    //借款轻资产协议配置
    @ConfElement(name = "light_lend_agreement_config")
    private Map<String, PbcAgreementPopBo.AgreementBo> lightLendAgreement;

    @ConfElement(name = "asset_bank_item_key_config")
    private Map<String, String> assetBankItemKeyConfig;

    //人脸识别客户端弹框配置(该配置中的所有资方在借款流程中都需要进行人脸识别）
    @ConfElement(name = "face_identify_pop_config")
    private Map<String, FaceIdentifyPopBo> faceIdentifyPopConfig;

    @ConfElement(name = "hbloandeal_overpayment_remark_config")
    private String overPaymentRemark;

    /**
     * 特殊业务走老借款流程配置
     */
    @ConfElement(name = "hbloandeal_special_businessType_config")
    private List<String> specialBusinessTypeConfig;

    @ConfElement(name = "lendengine_asset_bank_limit")
    private AssetBankLimitConfig assetBankLimitConfig;

    /**
     * 推荐签约资方列表
     */
    @ConfElement(name = "hbloeandeal_recommand_sign_capital")
    private List<String> recommendSignCapital;

    /**
     * 银行卡签约页面话术配置
     */
    @ConfElement(name = "hbloeandeal_bank_sign_page_config")
    private BankSignPageConfig bankSignPageConfig;

    /**
     * 签约错误提示信息
     */
    @ConfElement(name = "hbloeandeal_sign_error_prompt_config")
    private SignErrorPromptConfig signErrorPromptConfig;

    @ConfElement(name = "hbloandeal_exceptionMapping_msg")
    private Map<String, String> exceptionMapping;

    @ConfElement(name = "hbloandeal_pre_loan_config")
    private HeavyPreLoanConfig heavyPreLoanConfig;

    @ConfElement(name = "hbloandeal_bank_is_support_insure")
    private Map<String, Object> bankIsSupportInsure;

    @ConfElement(name = "hbloandeal_pipeline_retry_max")
    private Integer pipelineRetryMax = 200;

    //pipeline job的执行任务的线程数
    @ConfElement(name = "hbloandeal_pipeline_thread_num")
    private Integer pipelineThreadNum = 50;

    @ConfElement(name = "loan_bank_asset_conf")
    private JSONObject bankAssetConf;

    /**
     * 借款的用户职业列表
     */
    @ConfElement(name = "hbloandeal_user_profession_config")
    private Map<String, List<String>> userProfessionConfigs;

    /**
     * 借还详情订单失败话术配置
     * "lendFailPrompt": "失败原因<br/>由于银行系统原因借款失败，请重新提交。",
     * "lendDeniedPrompt": "失败原因<br/>综合评分不足，借款失败。",
     * "downgradingPrompt": "因调用外部系统异常，暂无法为您提供订单查询及还款功能，请稍后尝试。"
     */
    @ConfElement(name = "hbloandeal_lend_info_config")
    private LendInfoConfig lendInfoConfig;

    @ConfElement(name = "hbloandeal_third_pay_switcher")
    private Map<String, Boolean> thirdPaySwitcher;

    /**
     * 支持第三方支付的资金方列表
     */
    @ConfElement(name = "hbloandeal_support_bank_thirdpay")
    private List<String> thirdPaySupportBanks;

    @ConfElement(name = "hbloandeal_support_os_and_version_thirdpay")
    private Map<String, Integer> thirdPaySupportOsAndVersion;

    /**
     * 还享花APP首页改版未过审卡片配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_unaccepted_card_config")
    private Map<String, EnjoyPayAppHomePageUnacceptCardConfig> unacceptedCardConfig;
    /**
     * APP首页改版过审卡片配置
     */
    @ConfElement(name = "hbloandeal_app_card_template_config")
    private List<AppTemplateConfig> appCardTemplateConfig;

    /**
     * APP首页改版未过审卡片配置
     */
    @ConfElement(name = "loanproduct_unaccepted_card_config")
    private Map<String, ApplyInfoTemplateVo> unAcceptedAppCardConfig;

    /**
     * APP首页改版过审用户上拉显示配置
     */
    @ConfElement(name = "loanproduct_accepted_topInfo_config")
    private Map<String, ApplyInfoTemplateVo> acceptedTopInfoConfig;

    /**
     * APP首页改版未过审用户上拉显示配置
     */
    @ConfElement(name = "loanproduct_unAccepted_topInfo_config")
    private Map<String, ApplyInfoTemplateVo> unAcceptedTopInfoConfig;

    @ConfElement(name = "home_page_info_conf")
    private HomeInfoConf homeInfoConf;

    //todo 是否保留该配置
    @ConfElement(name = "userloan_audit_status_visible_delay_hour")
    private Integer auditStatusVisibleDelayHour;

    //todo 是否保留该配置
    //多久以后看见审核通过
    @ConfElement(name = "userloan_time_see_accept")
    private Integer timeSeeAccept;

    @ConfElement(name = "loan_mock_cut_day")
    private Integer mockCutDay;

    @ConfElement(name = "loan_cut_day_start_hour")
    private Integer cutDayStartHour;

    @ConfElement(name = "userloan_total_steps")
    private Integer totalSteps;

    /**
     * 小微贷首页展示入口总开关 默认0打开 1关闭
     */
    @ConfElement(name = "loanproduct_businessloan_switch_config")
    private Integer businessLoanSwitchConfig;


    /**
     * 还享花APP首页配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_home_page_config")
    private Map<String, String> enjoyPayAppHomePageConfig;

    /**
     * 还享花APP 溢缴款提现配置
     */
    @ConfElement(name = "hbloandeal_over_payment_withdraw_app_config")
    private Map<String, String> overPaymentWithdrawConfigByApp;

    /**
     * 还享花APP首页改版过审卡片配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_card_template_config")
    private List<TemplateConfig> enjoyPayCardTemplateConfig;

    /**
     * 还享花主页V2
     */
    @ConfElement(name = "hbloandeal_enjoypay_config")
    private EnjoyPayConfig enjoyPayConfig;

    /**
     * 溢缴款提现配置
     */
    @ConfElement(name = "hbloandeal_over_payment_withdraw_config")
    private Map<String, String> overPaymentWithdrawConfig;

    /**
     * 还享花主页第三部分还款相关配置
     */
    @ConfElement(name = "hbloandeal_enjoypay_payment_config")
    private EnjoyPayRepaymentConfig enjoyPayRepaymentConfig;

    /**
     * 还享花开户相关配置
     */
    @ConfElement(name = "hbloandeal_enjoypay_account_config")
    private EnjoyPayAccountConfig enjoyPayAccountConfig;

    /**
     * 还享花百信银行是否需要发动码
     */
    @ConfElement(name = "hbloandeal_has_send_Code_config")
    private Integer sendCodeConfig;

    /**
     * 还享花百信银行二维码相关配置
     */
    @ConfElement(name = "hbloandeal_qr_code_config")
    private EnjoyPayQrCodeConfig qrCodeConfig;

    /**
     * 还款成功页立即还款Button的显示
     */
    @ConfElement(name = "hbloandeal_lend_button_amount")
    private Integer lendBtnAmount;
    /**
     * 资金方信息
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerMap;// 数据Map<FundsPartner.bankCode-FundsPartner.assetId, FundsPartner>>

    /**
     * 总待还remindInfo话术特殊配置的资方列表
     */
    @ConfElement(name = "hbloandeal_remind_info_special_assets_config")
    private List<String> remindInfoSpecialAssetList;

    @ConfElement(name = "hbloandeal_bill_show_bank_list")
    private List<String> billShowBankNameList;      //去还款入口显示资方的列表

    /**
     * 还享花首页改版相关配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_new_config")
    private Map<String, Object> enjoyPayNewConfig;

    @ConfElement(name = "hbloandeal_is_support_thirdpay_switch")
    private Integer isSupportThirdPaySwitch = 0;


    @ConfElement(name = "hbloandeal_wechatpay_darkperiod_Config")
    private WeChatPayDarkPeriodConfig weChatPayDarkPeriodConfig;

    /**
     * 资金方信息
     */
    @ConfElement(name = "LendRule")
    private Map<String, LendRule> fundsPartnerConfig;

    /**
     * 资方最小金额
     */
    @ConfElement(name = "lendengine_min_lend_amount_config")
    private LendEngineMinLendAmountConfig lendEngineMinLendAmountConfig;


    @ConfElement(name = "loanproduct_repay_msg_config")
    private Map<String, String> repayMsgConfig;

    /**
     * 一键贷二期配置
     */
    @ConfElement(name = "hbloandeal_light_pre_loan_config")
    private LightPreLoanConfig lightPreLoanConfig;

    /**
     * 轻资产获取展示默认卡逻辑开关
     */
    @ConfElement(name = "hbloandeal_light_card_gray_switch")
    private Integer lightCardGraySwitch = 1;


    /**
     * assetId与bank间的关系
     */
    @ConfElement(name = "loanproduct_assertId_mapping_bank")
    private Map<String, String> mappingBank;


    /**
     * 一键贷二期，推荐签约资方列表
     */
    @ConfElement(name = "hbloandeal_light_asset_sign_payment_banks")
    private List<String> lightAssetSignPaymentBanks;

    //值为1表示走 min（客户借款金额，授信额度，账户可用额度）
    @ConfElement(name = "loanproduct_oneKey_limit_switch")
    private Integer oneKeyMinLoanLimitSwitch;

    @ConfElement(name = "loan_weixin_no")
    private String weixinNo = "huanbei_loan";

    /**
     * 首页预借款开关
     */
    @ConfElement(name = "hbloandeal_preloan_switch")
    private Integer preLoanSwitch = 0;

    @ConfElement(name = "hbloandeal_pre_loan_seamless_switch")
    private Integer preLoanSeamlessSwitch = 0;


    /**
     * 新借款流程支持还呗代偿开关
     */
    @ConfElement(name = "hbloandeal_preferred_lend_switch")
    private Integer preferredLendSwitch = 0;

    /**
     * 轻资产无需支持二次路由开关
     */
    @ConfElement(name = "hbloandeal_seamless_reroute_switch")
    private Integer seamlessRerouteSwitch = 0;

    @ConfElement(name = "hbloandeal_lend_maintainence_config")
    private LendMaintainenceConfig lendMaintainenceConfig;


    /**
     * 小微贷提额审批被拒的用户不能继续进入提额的天数
     */
    @ConfElement(name = "loanproduct_bussiness_loan_cant_raise_limit_days")
    private Integer cantRaiseLimitDays = 30;

    /**
     * 还享花app首页2.0
     * 卡片过审配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_pastAudit_card")
    private Map<String, Map<String, EnjoyPayAppPastAuditConfig>> enjoyPayAppPastAuditCard;

    /**
     * 还享花app首页2.0
     * 卡片未过审配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_noPastAudit_card")
    private Map<String, Map<String, EnjoyPayAppNoAuditConfig>> enjoyPayAppNoPastAuditCard;

    /**
     * 还享花app首页2.0
     * 业务类型对应接口配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_bizType_service_config")
    private Map<String, String> enjoyPayAppBizTypeService;

    /**
     * 还享花app首页2.0
     * 卡片配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_card_config")
    private EnjoyPayAppCardConfig enjoyPayAppCardConfig;

    /**
     * 还享花app首页2.0
     * 公告配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_announcements_config")
    private Map<String, AnnouncementBo> enjoyPayAppAnnouncementsConfig;

    /**
     * 还享花app首页2.0
     * 公告颜色优先级配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_app_announcements_color_level_config")
    private Map<String, String> enjoyPayAppAnnouncementsColorLevelConfig;

    /**
     * 人脸识别配置
     */
    @ConfElement(name = "hbloandeal_bank_face_identify_config")
    private BankFaceIdentifyConfig bankFaceIdentifyConfig;

    /**
     * 走腾讯云资方列表，方便测试
     */
    @ConfElement(name = "hbloandeal_tencent_face_asset_config")
    private List<String> tencentFaceAssetList;

    /**
     * 小微贷露出新增账户类型开关
     */
    @ConfElement(name = "hbloandeal_businessloan_show_by_account_type")
    private Map<String, Map<String, Boolean>> businessloanShowByAccountType;

    /**
     * 对外接口还享花支付展示开关
     */
    @ConfElement(name = "hbloandeal_enjoypay_open_api_show_switch")
    private Integer openApiShowEnjoyPaySwitch;

    /**
     * 对外接口还享花申请流程开放开关
     */
    @ConfElement(name = "hbloandeal_enjoypay_apply_switch")
    private Integer enjoyPayApplySwitch;

    /**
     * 对外接口还享花支付提示话术
     */
    @ConfElement(name = "hbloandeal_enjoypay_open_api_tip_config")
    private Map<String, String> enjoyOpenApiTipConfig;

    /**
     * 还享花支付默认资金方
     */
    @ConfElement(name = "hbloandeal_enjoypay_loan_asset_config")
    private Map<String, String> loanAssetConfig;


    /**
     * 放款机构为中原银行转配置文案
     */
    @ConfElement(name = "hbloandeal_configuration_copywriting_config")
    private String configurationCopyWriting = "正在为您匹配放款机构";


    /**
     * 还款方式提示话术配置 - old
     */
    @ConfElement(name = "hbloandeal_trail_annual_rate_tips_config")
    private Map<String, Map<String, String>> trailAnnualRateTipOldConfig;

    /**
     * 年化超过35.99%,兜底话术配置
     */
    @ConfElement(name = "hbloandeal_repaymentway_tip_config")
    private Map<String, String> repaymentWayTipConfig;

    /**
     * 百信二类户未开通情况弹窗配置
     */
    @ConfElement(name = "hbloandeal_bxbank_not_open_account_config")
    private Map<String, QuickAction.PopDialog> bxBankNotOpenAccountConfig;

    /**
     * 还享花app百信二类户未开通情况弹窗配置
     */
    @ConfElement(name = "hbloandeal_bxbank_open_account_popdialog_config")
    private Map<String, QuickAction.PopDialog> bxOpenAccountPopDialogConfig;

    /**
     * 百信开户身份证缓存记录时长（小时）
     */
    @ConfElement(name = "hbloandeal_id_card_timeout_config")
    private Integer idCardTimeOutConfig = 1;

    @ConfElement(name = "loanproduct_translog_businessDesc")
    private Map<String, JSONObject> transLogBusinessDescConfig;

    /**
     * 还享花微信还款开关  默认0打开 1关闭
     */
    @ConfElement(name = "loanproduct_enjoyPay_weChat_switch_config")
    private Integer enjoyPayWeChatSwitch;

    /**
     * 还享花主页利率展示切换开关
     */
    @ConfElement(name = "hbloandeal_enjoyPay_homeFeeRate_switch_config")
    private Map<String, String> enjoyPayHomeFeeRateSwitch;

    @ConfElement(name = "loanproduct_credit_amount_info_config")
    private AmountInfoConfig amountInfoConfig;    // 各账户额度配置

    @ConfElement(name = "loanproduct_channel_largeloan")
    private LargeLoanConfig largeLoanConfig;

    @ConfElement(name = "loanproduct_home_account_conf")
    private HomeAccountConf homeAccountConf;

    @ConfElement(name = "loanproduct_huge_loan_select_config")
    private Integer hugeLoanSelected = 0;   //1打开大额贷重资产

    @ConfElement(name = "loanproduct_credit_amount_detail_info_config")
    private DetailInfoConfig detailInfoConfig;

    @ConfElement(name = "loanproduct_credit_amount_function_info_config")
    private FunctionInfoConfig functionInfoConfig;

    @ConfElement(name = "loanproduct_support_debit_card_bank")
    private List<Map<String, String>> supportDebitCardBank;

    @ConfElement(name = "loan_support_debit_bank")
    private List<String> supportDebitBank;

    @ConfElement(name = "productbase_sign_card")
    private SignCardConf signCardConf;

    @ConfElement(name = "loanproduct_card_valid_config")
    private Map<String, JSONObject> cardVaildConfig;

    @ConfElement(name = "loan_card_unbind_msgs")
    private Map<String, String> loanCardUnbindMsgs;

    @ConfElement(name = "loanproduct_sign_card_os_version")
    private Map<String, String> signCardOsVersionConf;

    /**
     * 暂不支持静默设置默认储蓄卡的资方
     */
    @ConfElement(name = "loanproduct_default_card_after_lent_ignore_on_error_config")
    private List<String> defaultCardAfterLentOnErrorConfig = new ArrayList<>();

    /**
     * 大额贷未路由出资方的最大可借金额
     */
    @ConfElement(name = "hbloandeal_noRoute_max_Lend_Amount_hugeLoan")
    private Integer noRouteMaxLendAmountForHugeLoan;

    /**
     * 还享花是否走新接口开关 ：1
     */
    @ConfElement(name = "hbloandeal_enjoy_pay_to_submit_switch_config")
    private Integer enjoyPayToSubmit;

    /**
     * 流水双写开关
     */
    @ConfElement(name = "hbloandeal_translog_sync_switch")
    private String transLogSyncSwitch;

    /**
     * 首页重资产大额贷（hugeLoan）额度条件配置
     */
    @ConfElement(name = "hbloandeal_homePage_card_hugeLoan_limit_config")
    private Integer cardHugeLoanLimit;

    @ConfElement(name = "loanproduct_support_bank_thirdpay")
    private List<String> supportBankOfThirdPay;

    /**
     * 轻资产从docking获取
     */
    @ConfElement(name = "hbloandeal_light_asset_from_docking_switch_config")
    private Integer lightAssetFromDocking;

    /**
     * 小微贷借款用途
     */
    @ConfElement(name = "hbloandeal_businessloan_borrowing_purposes_config")
    private List<LendUseTypeBo> businessBorrowingPurposesConfig;

    /**
     * 还款确认缓存过期时间 单位秒
     */
    @ConfElement(name = "hbloandeal_repay_confirm_cache_timeout_config")
    private Integer repayConfirmCacheTimeout;

    /**
     * 微信还款校验资方是否支持开关
     */
    @ConfElement(name = "loanproduct_pack_wechat_interceptor")
    private Integer packWechatInterceptor;

    @ConfElement(name = "loanproduct_enjoylend_progressBar_config")
    private ProgressBarConfig progressBarConfig;

    @ConfElement(name = "hbloandeal_load_trans_log_list_from_tradeorder")
    private Integer loadTransLogListFromTradeOrder;

    @ConfElement(name = "loanproduct_page_size")
    private Integer pageSizeOfTransLog;

    /**
     * 提前结清减免话术提醒，重资产提前结清展示，根据uid配置是否强提示
     */
    @ConfElement(name = "hbloandeal_early_settle_tip_config")
    private Map<String, EarlySettleTipBo> earlySettleTipConfig;

    /**
     * 微信还款弹窗标题配置,key为WECHAT和DEBIT
     */
    @ConfElement(name = "hbloandeal_repay_result_config")
    private RepayResultConfig repayResultConfig;

    /**
     * 提前结清结果页按钮展示，根据uid配置
     */
    @ConfElement(name = "hbloandeal_repay_result_button_info_config")
    private ResultButtonInfoConfig resultButtonInfoConfig;

    /**
     * 额度系统迁移开关
     */
    @ConfElement(name = "hbloandeal_account_shift_switch_config")
    private Integer accountShiftSwitch;

    /**
     * limit系统迁移开关
     */
    @ConfElement(name = "hbloandeal_limit_shift_switch_config")
    private Integer limitShiftSwitch;

    /**
     * 还呗app-还享花-信用支付页logo下展示话术配置
     */
    @ConfElement(name = "hbloandeal_enjoypay_logo_text_config")
    private Map<String, String> enjoyPayLogoText;

    /**
     * 交叉订单展示开关
     * 1：展示，0：不展示
     */
    @ConfElement(name = "hbloandeal_control_order_show_config")
    private Integer crossOrderSwitch = 1;

    //---------------------------------------------------------------------
    // 以下为借款2.0配置；
    //---------------------------------------------------------------------

    //借款2.0-页面配置
    @ConfElement(name = "hbloandeal_try_lend_config")
    private Map<String, LendV2PageBo> lendV2PageConfig;

    //借款2.0-路由超时时间（以毫秒为单位）
    @ConfElement(name = "hbloandeal_lend_route_timeout_config")
    private Integer lendRouteTimeout = 2000;

    //借款2.0-路由结果无资金方配置
    @ConfElement(name = "hbloandeal_lend_route_fail_config")
    private Map<String, AlertInfo> lendRouteFailConf;

    //借款2.0-推荐金额表达式配置
    @ConfElement(name = "hbloandeal_recommend_amount_info_config")
    private List<RecommendAmountBo> recommendAmountConfig;

    //借款2.0-缓存数据的超时时间（单位为秒）
    @ConfElement(name = "hbloandeal_lend_v2_cache_timeout")
    private Integer lendV2CacheTimeout = 1800;

    //借款2.0-金额提示栏配置,支持富文本
    @ConfElement(name = "hbloandeal_lend_tip_config")
    private Map<String, Map<String, LendTipInfo>> lendTipConfig;

    //借款2.0-轻资产固定提示语配置
    @ConfElement(name = "hbloandeal_light_asset_fixed_tip_config")
    private Map<String, String> lightAssetFixedTipMap;

    //借款2.0-轻资产固定提示语配置（根据bizType配置）
    @ConfElement(name = "hbloandeal_notice_info_config")
    private Map<String, NoticeInfo> noticeInfoConfig;

    //借款2.0-还款方式默认话术配置
    @ConfElement(name = "hbloandeal_repaymethod_default_config")
    private Map<String, String> repaymethodConfig;

    //借款2.0-根据业务类型走新老流程开关配置（1：走2.0；0：走1.0）；
    @ConfElement(name = "hbloandeal_lend_v2_switch_by_biztype_config")
    private Map<String, Integer> lendV2SwitchByBizType;


    //打包还款新增协议支付功能开关 0:关闭 1:打开
    @ConfElement(name = "hbloandeal_pending_repay_sign_bank_switch")
    private Integer pendingRepaySignBankSwitch = 0;

    //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑

    /**
     * cms XX天后可重申
     */
    @ConfElement(name = "hbloandeal_cms_can_apply_again_config")
    private Map<String, String> cmsCanApplyAgainConfig;

    /**
     * 借还详情减免说明配置
     */
    @ConfElement(name = "hbloandeal_early_settle_rule_config")
    private Map<String, DeductRule> earlySettleRuleConfig;

    /**
     * 随借随还是否走新试算接口开关
     */
    @ConfElement(name = "hbloandeal_repay_any_trial_switch_config")
    private Integer repayAnyTrialSwitchConfig;

    /**
     * 提前结清，结果页hold超时时间配置
     */
    @ConfElement(name = "hbloandeal_early_settle_result_hold_time_config")
    private Integer earlySettleResultHoldtime;

    @ConfElement(name = "hbloandeal_early_settle_asset_switch_config")
    private Map<String, Boolean> earlySettleAssetSwitch;

    @ConfElement(name = "hbloandeal_limit_from_riskaccountengine_switch_config")
    private Integer riskaccountengineLimitSwitch;

    @ConfElement(name = "hbloandeal_repay_limit_recovers_config")
    private Map<String, String> limitRecoverConfig;

    @ConfElement(name = "hbloandeal_trans_detail_title_config")
    private Map<String, String> transDetailTitleConfig;

    @ConfElement(name = "hbloandeal_bizType_name_config")
    private Map<String, String> bizTypeNameConfig;

    //借还详情页面新增合规话术需求
    // 请按时还款，逾期会产生费用并上报人行征信金融信用信息基础数据库
    @ConfElement(name = "hbloandeal_reapydetail_compliance_config")
    private String reapyDetailComplianceConfig;

    //借还详情页面新增合规话术需求开关  1：开 ，0：关
    @ConfElement(name = "hbloandeal_switch_reapydetail_compliance_config")
    private Integer switchReapyDetailComplianceConfig;

    /**
     * 借还详情减免说明配置
     */
    @ConfElement(name = "hbloandeal_enjoyPay_early_settle_rule_config")
    private Map<String, String> enjoyPayEarlySettleContentConfig;
    /**
     * 还享花提前结清展示开关,全量1
     */
    @ConfElement(name = "hbloandeal_enjoyPay_early_settle_switch_config")
    private Integer enjoyPayEarlySettleSwitch;

    @ConfElement(name = "hbloandeal_set_default_lend_purpose_switch_config")
    private Map<String, Boolean> defaultLendPurposeSwitch;

    @ConfElement(name = "hbloandeal_clean_lend_confirm_record_interval_days")
    private Integer cleanLendConfirmRecordIntervalDays = -7;

    @ConfElement(name = "hbloandeal_batch_delete_size_config")
    private Integer batchDeleteSize = 1000;

    /**
     * 借款用途描述配置，根据业务类型配置
     */
    @ConfElement(name = "hbloandeal_lend_purpose_desc_config")
    private Map<String, String> lendPurposeDescMap;


    /**
     * 再米商城-借还详情展示开关（0：调用老商城接口，1：调用hbloandeal接口)
     */
    @ConfElement(name = "hbloandeal_zaimi_repayment_switch_config")
    private Integer zaimiRepaymentSwitch = 1;

    @ConfElement(name = "loanproduct_support_os_and_version_thirdpay")
    private Map<String, Integer> supportOSAndVersionOfThirdPay;

    //轻资产额度展示开关 1:展示  0：不展示
    @ConfElement(name = "hbloandeal_light_loan_config")
    private Integer lightLoanConfig = 0;

    /**
     * 预借款是否协议支付，开关
     */
    @ConfElement(name = "hbloandeal_pre_loan_sign_switch_config")
    private Integer preLoanSignSwitch;

    @ConfElement(name = "hbloandeal_verify_old_vcode_switch_config")
    private Integer verifyOldVcodeSwitch;

    /**
     * 提前结清还款确认页金额AB模式展示开关
     */
    @ConfElement(name = "hbloandeal_showActualAmountSwitch_config")
    private Integer showActualAmountSwitch;

    /**
     * 还享花开户流程是否要身份证模糊缺边校验 : 0 原逻辑不校验，1 校验
     */
    @ConfElement(name = "hbloandeal_enjoyPay_openAccount_verifyIdInfo_switch")
    private Integer enjoyPayOpenAccountVerifyIdInfoSwitch = 0;

    /**
     * 轻资产不展示提前还款减免利息金额开关
     */
    @ConfElement(name = "hbloandeal_lightAssetNotShowRemindInfo_switch")
    private Integer lightAssetNotShowRemindInfoSwitch = 0;

    /**
     * 轻资产不展示提前还款减免利息金额开关
     */
    @ConfElement(name = "hbloandeal_wechatPayFailMessage_config")
    private String wechatPayFailMessage = "该笔订单暂不支持微信支付，请使用储蓄卡还款";

    /**
     * 无轻重资产账户提示
     */
    @ConfElement(name = "hbloandeal_noAccountAlert_config")
    private AlertInfo noAccountAlertInfo;

    /**
     * 近XX分钟主动还款
     */
    @ConfElement(name = "hbloandeal_time_interval_repayment_config")
    private Integer timeIntervalRepayment = 10;

    /**
     * key为业务类型，value为标签ID
     */
    @ConfElement(name = "hbloandeal_bizTypeShowLargerStageTag_config")
    private Map<String, String> showLargerStageTagMap;


    /**
     * lendV2展示18/24期的开关，用于客户端版本控制
     */
    @ConfElement(name = "hbloandeal_lendv2_showLargerStage_switch")
    private Integer lendV2ShowLargerStageSwitch = 0;

    /**
     * 微众 百信开户银行卡支持情况
     */
    @ConfElement(name = "debitaccount_open_account_bank_card")
    private Map<String, OpenAccountSupportCard> openAccountCardMap;

    /**
     * hbloandeal 验卡迁移到cardengine开关控制 0:原逻辑hbloandeal自己绑定  1：通过cardengine绑定
     */
    @ConfElement(name = "bind_credit_card_by_cardengine")
    private Integer bindCreditCardByCardengine = 0;

    /**
     * 需要通过试算获取还款金额的资方列表
     */
    @ConfElement(name = "hbloandeal_need_trial_to_confirm_repay_amount")
    private List<String> needTrialToConfirmRepayAmount;

    /**
     * 轻资产还款准去性开关
     */
    @ConfElement(name = "hbloandeal_light_asset_repay_info_bank_list")
    private List<String> lightAssetRepayInfoBankList;


    /**
     * 还款客服审核弹框配置
     */
    @ConfElement(name = "hbloandeal_repay_audit_pop_config")
    private Map<String, PopInfo> repayAuditPopInfoMap;

    /**
     * 还享花还款客服审核弹框配置
     */
    @ConfElement(name = "hbloandeal_auto_audit_switch")
    private Integer earlySettleAutoAuditSwitch = 0;

    /**
     * 还享花异步开户开关；(0：关，1：开)
     */
    @ConfElement(name = "hbloandeal_enjoyPay_openAccount_async_switch")
    private Integer enjoyPayOpenAccountAsyncSwitch = 0;

    /**
     * 联合放款配置
     */
    @ConfElement(name = "hbloandeal_union_loan_config")
    private Map<String, UnionLoanBo> unionLoanConfig;

    /**
     * 借款2.0代偿时，资方只支持储蓄卡，安卓需要返回空对象
     */
    @ConfElement(name = "hbloandeal_lend_v2_repay_card_empty_switch")
    private Integer lendV2RepayCardEmptySwitch = 0;

    @ConfElement(name = "hbloandeal_optimize_lend_source_switch")
    private Integer optimizeLendSourceSwitch = 0;

    /**
     * 还享花二维码-交易密码展示配置
     */
    @ConfElement(name = "hbloandeal_ep_trade_password_display_config")
    private EnjoyPayQrCodePwdConfig enjoyPayTradePassWordDisplayConfig;
    /**
     * raisecredit/getUserCreditLimit灰度开关 : 0 走原rc接口，1走riskaccountengine
     */
    @ConfElement(name = "loanproduct_raise_credit_user_credit_limit_switch_config")
    private Integer raiseCreditUserCreditLimitSwitch = 0;


    /**
     * 贷中补件-总开关
     */
    @ConfElement(name = "hbloandeal_supplement_in_loaning_switch")
    private Integer supplementInLoaningSwitch = 0;

    /**
     * 贷中补件-灰度配置
     */
    @ConfElement(name = "hbloandeal_supplement_in_loaning_config")
    private Map<LoanSupplementItem, SupplementInLoaningConfig> supplementInLoaningConfig = Maps.newHashMap();

    /**
     * 贷中补件-单个页面补件信息
     */
    @ConfElement(name = "hbloandeal_single_supplement_info")
    private Map<BlockSupplementInfoType, SupplementInLoanConfirmInfo> singleSupplementInfoMap = Maps.newHashMap();

    /**
     * 贷中补件-列表页每项补件信息
     */
    @ConfElement(name = "hbloandeal_list_supplement_item_map")
    private Map<LoanSupplementItem, SupplementItemInfo> listSupplementItemMap = Maps.newHashMap();

    /**
     * 贷中补件-列表页信息
     */
    @ConfElement(name = "hbloandeal_list_supplement_info_config")
    private SupplementListPageConfig supplementListPageConfig;


    /**
     * 贷中补件列表项跟中台风险阻断类型映射
     */
    @ConfElement(name = "hbloandeal_loan_supplement_item_type_mapping")
    private Map<LoanSupplementItem, List<BlockSupplementInfoType>> loanSupplementItemTypeMap = Maps.newHashMap();

    /**
     * 贷中补件-单个补件项退出拦截框信息
     */
    @ConfElement(name = "hbloandeal_exit_intercept_info_map")
    private Map<LoanSupplementItem, ExitInterceptInfo> exitInterceptInfoMap = Maps.newHashMap();


    @ConfElement(name = "hbloandeal_clear_stagetore_switch")
    private Integer clearStagestoreSwitch = 0;


    /**
     * 风控审核拒绝跳转H5界面链接地址
     */
    @ConfElement(name = "hbloandeal_loan_risk_resul_refuse_url")
    private String loanRiskResulRefusedUrl;

    /**
     * 轻资产打包送审资方数
     */
    @ConfElement(name = "hbalodneal_light_apply_channel_num_config")
    private Integer lightApplyChannleNum = 3;

    /**
     * H5轻资产引流页信息
     */
    @ConfElement(name = "hbalodneal_light_asset_guide_config")
    private Map<String, LightAssetGuideResp> lightAssetGuideConfig;

    /**
     * 轻资产引流缓存时长
     */
    @ConfElement(name = "hbloandeal_light_guide_redis_timeout")
    private Integer lightGuideRedisTimeout = 5;

    /**
     * 借款审核页等待信息
     */
    @ConfElement(name = "hbloandeal_result_waiting_time_config")
    private WaitingTimeInfo waitingTimeInfo;


    /**
     * 是否进入借款结果页等待页
     */
    @ConfElement(name = "hbloandeal_entry_result_waiting_config")
    private Integer entryResultWaiting = 0;

    /**
     * 大额贷统一跳转链接 NEW
     */
    @ConfElement(name = "hbloandeal_hugeLoan_jumpUrl_new_config")
    private List<HugeLoanUrlNewConfig> hugeLoanJumpUrlNewConfig;

    /**
     * 开关打开调用TradeOrder获取待还信息，关闭还是从loan
     */
    @ConfElement(name = "hbloandeal_sevenday_repayment_from_tradeorder_config")
    private Integer sevenDayRepaymentFromTradeOrder = 0;


    /**
     * 调用tradeOrder超时时长 单位毫秒
     */
    @ConfElement(name = "hbloandeal_get_trade_order_result_timeout")
    private Integer tradeOrderResultTimeout = 1500;

    /**
     * 特殊资方列表:此次针对大地保险
     * ["CCICBANK"]
     */
    @ConfElement(name = "hbloandeal_special_banks_for_landInsure")
    private List<String> specialBanksForLandInsure;

    /**
     * 试算新增返回协议配置:此次针对大地保险
     */
    @ConfElement(name = "hbloandeal_trial_scheme_land_agreement")
    private Map<String, LandAgreementBo> trialSchemeLandAgreement;

    /**
     * 借款开户流程toast配置:此次针对大地保险
     */
    @ConfElement(name = "hbloandeal_open_account_toast_info")
    private Map<String, String> openAccountToastInfo;

    /**
     * 借款流程用户关闭开户H5页面次数配置:此次针对大地保险
     */
    @ConfElement(name = "hbloandeal_open_account_close_frequency")
    private Integer openAccountCloseFrequency = 3;

    @ConfElement(name = "hbloandeal_behavior_exception_code_list")
    private List<Integer> behaviorExceptionCodeList = new ArrayList<>();

    /**
     * 从lendengine获取用户数据进行缓存
     * 0：关，1：开
     */
    @ConfElement(name = "lend_engine_user_lend_data_cache_config")
    private Integer lendEngineUserLendDataCache = 0;


    /**
     * 微信支付是否支持走repayfront资方列表,生产为空
     */
    @ConfElement(name = "hbloandeal_support_thirdPay_from_repayfront")
    private List<String> thirdPayFromRepayFrontList;

    /**
     * 更新交易流水状态UID列表
     */
    @ConfElement(name = "hbloandeal_lend_trans_status_update_uid_list")
    private List<String> lendTransStatusUidList;

    /**
     * 解绑银行卡调用tradeorder接口降级提示
     */
    @ConfElement(name = "hbloandeal_unbind_tradeorder_downgrading_prompt")
    private String unbindTradeorderDowngradingPrompt = "系统繁忙，请稍后再试";


    /**
     * 备用金配置
     * {
     * "impRestQualifyTag": "339",
     * "toActiveImpRestMagicKey": "r_campaignview_r_unrecievedRewards",
     * "costImpRestLimitMagicKey": "r_lendengine_r_imprest_lend_totalamt",
     * "impRestEffectiveMagicKey": "r_campaignview_r_activity_offline",
     * "impRestLimit": 500000000,
     * "impRestSupportStageList": [
     * 1
     * ],
     * "costAlertInfo": {
     * "title": "温馨提示",
     * "message": "当日备用金额度已用完，请明日再来",
     * "trackName": ""
     * }
     * }
     */
    @ConfElement(name = "hbloandeal_impRest_config")
    private ImpRestConfig impRestConfig;

    /**
     * 借款的用户职业列表
     */
    @ConfElement(name = "hbloandeal_user_occupation_config")
    private Map<String, List<UserOccupationBo>> userOccupationConfig;

    /**
     * 协议需要从资方获取的资方
     */
    @ConfElement(name = "hbloandeal_agreement_from_asset_list")
    private List<String> agreementFromAssetList = Lists.newArrayList();

    /**
     * 借款优化配置开关
     */
    @ConfElement(name = "hbloandeal_lend_fixed_bottom_switch_config")
    private Integer lendFixedBottomSwitch = 0;

    /**
     * 借款优化配置
     */
    @ConfElement(name = "hbloandeal_lend_optimize_config")
    private Map<String, String> lendOptimizeConfig;

    /**
     * 马上借款提交账户异常
     */
    @ConfElement(name = "hbloandeal_preLend_msxf_account_tip_config")
    private String preLendAccountTip;

    /**
     * 还款2.0校验接口配置 全量1
     */
    @ConfElement(name = "hbloandeal_repay_v2_check_url_config")
    private Integer repayV2CheckUrl;

    /**
     * 还款全链路校验接口配置
     */
    @ConfElement(name = "hbloandeal_repay_new_check_config")
    private Integer repayNewCheckUrl;

    /**
     * 微信还款弹窗标题配置,key为WECHAT和DEBIT
     */
    @ConfElement(name = "hbloandeal_repay_v2_result_config")
    private RepayResultConfig repayV2ResultConfig;

    /**
     * 提前结清减免话术提醒，重资产提前结清展示，根据uid配置是否强提示
     */
    @ConfElement(name = "hbloandeal_early_settle_v2_tip_config")
    private Map<String, EarlySettleTipBo> earlySettleV2TipConfig;

    /**
     * 还款by订单的资方列表
     */
    @ConfElement(name = "hbloandeal_repay_by_order_bank_list_config")
    private List<String> repayByOrderBankList;

    /**
     * 老流程还享花商城退款专用
     */
    @ConfElement(name = "hbloandeal_ep_store_refund_uid_list_config")
    private List<String> enjoyPayStoreRefundUidList;

    @ConfElement(name = "hbloandeal_repay_apply_version_config")
    private String repayApplyVersion = "Ve3.1.0";

    /**
     * 提前结清结果页按钮展示，根据uid配置
     * 还款结果页
     */
    @ConfElement(name = "hbloandeal_repay_v2_result_page_info_config")
    private RepayV2ResultPageInfoConfig repayV2ResultPageInfoConfig;

    @ConfElement(name = "hbloandeal_loan_account_feign_client_proxy")
    private List<String> loanAccountFeignClientProxy;

    @ConfElement(name = "hbloandeal_loan_bill_feign_client_proxy")
    private List<String> loanBillFeignClientProxy;

    @ConfElement(name = "hbloandeal_loan_customer_feign_client_proxy")
    private List<String> loanCustomerFeignClientProxy;

    @ConfElement(name = "hbloandeal_loan_feign_client_proxy")
    private List<String> loanFeignClientProxy;

    @ConfElement(name = "hbloandeal_loan_order_feign_client_proxy")
    private List<String> loanOrderFeignClientProxy;


    /**
     * 重资产借款3.0-根据业务类型配置（1：走3.0；0：走2.0灰度规则）；
     */
    @ConfElement(name = "hbloandeal_lend_v3_heavy_switch_by_biztype_config")
    private Map<String, Integer> lendV3HeavySwitchByBizType;


    /**
     * 借还详情显示息费明细的资方列表 "MSXF",
     * "TCQZC"
     */
    @ConfElement(name = "hbloandeal_plan_detail_light_asset_list_config")
    private List<String> planDetailLightAssetList;

    /**
     * 结清证明配置
     */
    @ConfElement(name = "hbloandeal_settle_certificate_config")
    private SettleCertificateConfig settleCertificateConfig;

    @ConfElement(name = "hbloandeal_resign_payment_text")
    private ResignButtonInfo resignPaymentText;

    @ConfElement(name = "hbloandeal_lend_confirm_bottom_text")
    private String lendConfirmBottomText;

    /**
     * 协议支付签约最大次数
     */
    @ConfElement(name = "hbloandeal_max_resign_payment_times")
    private Integer maxResignPaymentTimes;

    /**
     * 协议支付签约最大次数包含资方
     */
    @ConfElement(name = "hbloandeal_resign_times_withbank_switch")
    private Integer maxResignPaymentTimesIncludeBankSwitch = 1;

    /**
     * 展示入口签约最大次数
     */
    @ConfElement(name = "hbloandeal_max_resign_entry_times")
    private Integer maxResignEntryTimes;

    // 是否展示重新签约入口开关
    @ConfElement(name = "hbloandeal_show_resign_entry_switch")
    private Integer showResignEntrySwitch;

    /**
     * 借款链接判断轻重标识灰度
     * 2020/05/13 之后版本是1
     */
    @ConfElement(name = "hbloandeal_judge_heavyLight_gray_config")
    private Integer judgeHeavyLightGray = 0;

    /**
     * 风险阻断强制阻断提示话术-by借款链接L、M、H
     */
    @ConfElement(name = "hbloandeal_risk_force_block_alert_v2_config")
    private Map<String, Map<String, RiskForceBlockAlertV2Info>> riskBizForceBlockAlertV2InfoMap = Maps.newHashMap();

    /**
     * 失败会保存到数据库
     */
    @ConfElement(name = "hbloandeal_try_again_failed_msg")
    private Integer tryAgainFailedMsg = 1;

    /**
     * 配合信息采集优化，把loanlIfeToken 放到前面生成
     */
    @ConfElement(name = "hbloandeal_collection_loanlifetoken_move_forward")
    private Integer loanLifeTokenForward = 1;

    @ConfElement(name = "hbloandeal_direct_huge_loan_switch")
    private Integer directHugeLoanSwitch = 1;

    /**
     * APP首页线下大额入口
     */
    @ConfElement(name = "hbloandeal_direct_huge_template_config")
    private List<AppTemplateConfig.AppCardConfig> directHugeTemplateConfig;

    /**
     * 借款3.0灰度开关 值为0:old 值为1:new
     */
    @ConfElement(name = "hbloandeal_lend_v3_gray")
    private Integer lendV3Gray = 0;

    /**
     * 借款3.0校验code映射话术配置
     */
    @ConfElement(name = "hbloandeal_lend_v3_error_code_message")
    private Map<String, MatchErrorCodeMsgInfo> lendV3ErrorCodeMessage;

    /**
     * 借款3.0是否需要自动试算
     */
    @ConfElement(name = "hbloandeal_lend_v3_need_auto_trialScheme")
    private Integer needAutoTrialScheme = 0;

    /**
     * 根据客户端版本区分优惠样式
     */
    @ConfElement(name = "coupon_amount_style_switch")
    private CouponAmountStyleBo couponAmountStyleSwitch;

    /**
     * 借款3.0-资金准人不通过-拦截项业务类型映射话术
     */
    @ConfElement(name = "hbloandeal_lend_v3_intercept_bizType_text")
    private Map<String, String> lendV3InterceptBizTypeText;

    /**
     * 借款3.0-补件原因映射话术
     */
    @ConfElement(name = "hbloandeal_lend_v3_supplement_reason_item")
    private Map<String, Map<String, String>> lendV3SupplementReason;

    /**
     * 借款3.0-试算页面-职业信息随机默认code
     */
    @ConfElement(name = "hbloandeal_lend_v3_occupation_random_default_code")
    private List<String> occupationRandomDefaultCode;

    /**
     * 更改缓存资金包开关
     */
    @ConfElement(name = "hbloandeal_cache_assetId_bank_switch")
    private Integer cacheAssetIdBankSwitch = 0;

    /**
     * 中原消金分润之类资方需要展示入口的资方配置
     */
    @ConfElement(name = "hbloandeal_bank_entrance_mapping_v2")
    private List<DisplayDefaultCardBo> bankEntranceMappingV2;


    /**
     * 中原消金分润之类资方需要重新签约的重资产用户
     */
    @ConfElement(name = "hbloandeal_bank_resign_list")
    private List<BankAssetBo> resignBanks = Lists.newArrayList();

    @ConfElement(name = "hbloandeal_light_magic_api_keys")
    private Map<String, String> lightMagicApiKeys;

    /**
     * 试算页面-协议里利率展示配置(重)
     */
    @ConfElement(name = "hbloandeal_sign_rateInfo_config")
    Map<String, RateInfo> signRateInfoConfig;

    /**
     * 试算页面-协议利率展示配置版本控制（轻）
     */
    @ConfElement(name = "hbloandeal_light_sign_rateInfo_config")
    Integer lightSignRateInfoConfig;

    /**
     * 借款-个人信息精简展示配置
     */
    @ConfElement(name = "hbloandeal_lend_personalInfo_config")
    LendPersonalInformationBo lendPersonalInfoConfig;

    /**
     * 借款-个人信息精简灰度
     */
    @ConfElement(name = "hbloandeal_lend_personalInfo_gray_config")
    Integer lendPersonalInfoGrayConfig = 0;

    /**
     * 轻资产重构灰度开关(值为1=new，值为0=old)
     * 2021-5-21 之后版本为1
     */
    @ConfElement(name = "hbloandeal_light_lend_optimization_gray")
    private Integer lightLendGray = 0;

    /**
     * 轻资产重构页面配置
     */

    @ConfElement(name = "hbloandeal_light_lend_page_config")
    private Map<String, String> lightLendPageConfig;

    /**
     * 轻资产重构-可继续借款配置信息
     */
    @ConfElement(name = "hbloandeal_light_confirmLend_continue_config")
    private Map<String, Object> lightConfirmLendContinueConfig;

    /**** 轻资产重构-支持储蓄卡列表  **/
    @ConfElement(name = "fundcore_card_support_banks")
    private Map<String, List<String>> fundcoreCardSupportBanks;

    @ConfElement(name = "msxfdocking_card_support_banks")
    private List<String> msxfdockingCardSupportanks;

    @ConfElement(name = "wandadocking_card_support_banks")
    private List<String> wandadockingCardSupportBanks;

    /**
     * 账单相关-过滤资方列表
     */
    @ConfElement(name = "hbloandeal_bill_filter_channel_list_config")
    List<String> filterChannelList = Lists.newArrayList();

    /**
     * 特殊资方需要人脸配置
     */
    @ConfElement(name = "hbloandeal_speical_face_assert_config")
    private List<String> specialFaceAssertConfig;

    /**
     * 轻资产重构-轻资产资方对应的跳转链接（给cms首页卡片使用）
     */
    @ConfElement(name = "hbloandeal_cms_light_bank_jump_url")
    private Map<String, String> cmsLightBankJumpUrl;

    /**
     * 轻资产路由无资方-贷超导流配置
     */
    @ConfElement(name = "hbloandeal_light_route_fail_super_loan")
    private LightRouteFailSuperLoanConfig lightRouteFailSuperLoan;

    /**
     * 借还详情页面-配置
     */
    @ConfElement(name = "hbloandeal_lend_detail_by_orderno_config")
    private LendAndRepayDetailConfig lendAndRepayDetailConfig;

    /**
     * 账单相关-过滤资方列表-by channelcore
     */
    @ConfElement(name = "channelcore_channel_params")
    Map<String, JSONObject> channelcoreChannelParams = new HashMap<>();

    /**
     * 账单相关-过滤API还款request channel
     */
    @ConfElement(name = "channelcore_repay_request_source")
    List<String> channelcoreRepaySource = Lists.newArrayList();


    /**
     * 个人信息精简-CASH额度跳转链接配置
     */
    @ConfElement(name = "hbloandeal_cash_limit_jump_url_config")
    Map<String, String> cashLimitJumpUrlConfig;

    /**
     * 借款降息显示配置
     */
    @ConfElement(name = "hbloandeal_lower_lend_rate_config")
    private UsersDiscountInfo lowerLendRateConfig;

    /**
     * 试算流程-还款计划页面-头部提示配置
     */
    @ConfElement(name = "hbloandeal_repay_plan_coupon_tip_config")
    TryLendResp.ConfirmInfo repayPlanCouponTipConfig;

    /**
     * 轻重资产超过利率配置
     */
    @ConfElement(name = "hbloandeal_more_than_rate_config")
    MoreThanRateConfig moreThanRateConfig;

    /**
     * 借款营销优惠券-标签灰度配置
     */
    @ConfElement(name = "hbloandeal_lend_coupon_market_config")
    List<String> lendCouponMarketConfig;

    /**
     * 轻资产借款营销-标签灰度配置
     */
    @ConfElement(name = "hbloandeal_light_lend_coupon_market_config")
    List<String> lightLendCouponMarketConfig;

    /**
     * 借款营销优惠券-标签灰度-测试环境mock
     */
    @ConfElement(name = "hbloandeal_lend_coupon_market_mock_config")
    Integer lendCouponMarketMockConfig = 0;

    /**
     * 轻资产提额降息-总开关
     */
    @ConfElement(name = "hbloandeal_light_lend_coupon_market_switch_config")
    Integer lightLendCouponMarketSwitchConfig = 0;

    /**
     * 借款营销优惠券-展示配置
     */
    @ConfElement(name = "hbloandeal_lend_coupon_level_info_config")
    CouponLevelInfoConfig couponLevelInfoConfigs;

    /**
     * 轻资产借款营销组件-展示配置
     */
    @ConfElement(name = "hbloandeal_light_lend_marketing_config")
    CouponLevelInfoConfig lightLendMarketingConfigs;

    /**
     * 轻资产提额降息切线值
     */
    @ConfElement(name = "hbloandeal_light_raise_rate_tangent_config")
    LightRaiseRateTangent lightRaiseRateTangentConfigs;

    /**
     * 协议传参bankName-by资方配置
     */
    @ConfElement(name = "hbloandeal_agreement_bank_name_list_config")
    List<String> agreementBankNameListConfig;

    /**
     * 反欺诈比对错误上线次数配置
     * {
     * "fastPayErrorCount": 3,
     * "faceErrorCount": 2,
     * "guideCount": 1
     * }
     */
    @ConfElement(name = "hbloandeal_anti_fraud_error_count_config")
    Map<String, Object> antiFraudErrorCountConfig;

    /**
     * 反欺诈总开关
     */
    @ConfElement(name = "hbloandeal_anti_fraud_trade_safe_switch_config")
    Integer antiFraudTradeSafeSwitchConfig = 0;

    /**
     * 反欺诈借款提交成功后-快捷交易引导开关
     */
    @ConfElement(name = "hbloandeal_anti_fraud_lend_quick_pay_guide_switch_config")
    Integer antiFraudLendQuickPayGuideSwitch = 0;

    /**
     * 反欺借款结果页协议配置
     */
    @ConfElement(name = "hbloandeal_anti_fraud_lend_result_config")
    Map<String, Object> antiFraudLendResultConfig;

    /**
     * 放款结果页-特殊资方展示逻辑
     */
    @ConfElement(name = "hbloandeal_loan_result_page_config")
    Map<String, LoanResultPageBo> loanResultPageConfig;

    /**
     * 贷中补通讯录优化-针对app渠道过滤配置
     */
    @ConfElement(name = "hbloandeal_contact_supplement_app_filter_config")
    List<String> contactSupplementAppFilter = Lists.newArrayList("hb");

    /**
     * 还款默认失败原因从字典获取；
     */
    @ConfElement(name = "hbloandeal_repay_default_failed_msg_from_dict")
    Integer repayFaildMsgFromDict = 0;

    /**
     * 反欺诈预借款改造灰度；
     */
    @ConfElement(name = "hbloandeal_antiFraud_preLend_switch_config")
    Integer antiFraudPreLendSwitch = 0;


    /**
     * 还款失败原因从字典获取；
     * 1 走字典， 0 不走字典
     */
    @ConfElement(name = "hbloandeal_repay_failed_msg_from_dict")
    Integer repayMsgFromDict = 1;

    /**
     * 资方必须获取assetProductId
     */
    @ConfElement(name = "hbloandeal_bank_must_have_assertId_config")
    List<String> bankHaveAssetId = Lists.newArrayList("SRCBANK");

    /**
     * H5借款灰度总开关
     * 2021-9-26 版本之后大部分为1
     */
    @ConfElement(name = "hbloandeal_h5_lend_gray_switch_config")
    Integer h5LendGraySwitchConfig = 0;

    /**
     * H5借款配置
     */
    @ConfElement(name = "hbloandeal_h5_lend_config")
    H5LendPageConfig h5LendConfig;

    /**
     * 监控失败次数是是否开启
     * 1 开， 0 关
     */
    @ConfElement(name = "hbloandeal_repay_monitor_switch")
    Integer repayMonitor = 1;


    /**
     * 监控失败次数是是否开启
     * 1 开， 0 关
     */
    @ConfElement(name = "hbloandeal_protocol_payment_assetId_switch")
    Integer protocolPaymentAssetSwitch = 1;


    /**
     * bankx修改临时开关
     * 1 开， 0 关
     */
    @ConfElement(name = "hbloandeal_is_out_switch")
    Integer bankIsOut = 1;


    /**
     * 线下还款显示的错误Code
     */
    @ConfElement(name = "hbloandeal_repay_display_reverse_code_list")
    private List<String> reverseCodeList = Lists.newArrayList();

    /**
     * 借款接口响应耗时阈值
     */
    @ConfElement(name = "hbloandeal_lend_api_cost_config")
    Map<String, String> lendApiCostConfig;


    /**
     * 借款退出服务
     * 业务场景对应实现
     */
    @ConfElement(name = "hbloandeal_lend_exit_service_config")
    private Map<String, String> lendExitServiceConfig;

    /**
     * 还享花灰度处理
     * 1
     */
    @ConfElement(name = "hbloandeal_enjoypay_pack_switch")
    Integer enjoyPackSwitch = 0;

    /**
     * 还享花算费处理
     */
    @ConfElement(name = "hbloandeal_enjoypay_calc_switch")
    Integer enjoyCalcSwitch = 0;

    /**
     * H5随借随还灰度配置
     */
    @ConfElement(name = "hbloandeal_any_repay_h5_lend_gray_switch_config")
    Integer anyRepayH5LendGraySwitch;

    /**
     * 判断用户轻重资产开关
     */
    @ConfElement(name = "hbloandeal_judge_account_status_switch_config")
    Integer judgeAccountStatusSwitch = 0;

    /**
     * 借款所在地改造:所在地话术配置
     */
    @ConfElement(name = "hbloandeal_lend_location_script_config")
    Map<String, String> lendLocationScriptConfig;


    /**
     * 借款所在地改造：兜底灰度开关；
     */
    @ConfElement(name = "hbloandeal_lend_location_compatibility_config")
    Integer compatibilitySwitch = 1;

    /**
     * 借款会员搭售灰度
     * 2021-9-26 版本之后为1
     */
    @ConfElement(name = "hbloandeal_lend_vip_gray")
    private Integer lendVipGray = 0;

    /**
     * 支持银行卡配置信息
     */
    @ConfElement(name = "hbloandeal_card_support_config")
    Map<String, Object> cardSupportConfig = new HashMap<String, Object>() {
        {
            put("cardPopBotomText", "如果您在上述列表没有找到所属银行，请更换银行卡");
            put("contract", "征信相关授权协议");
        }
    };

    /**
     * H5借款第一步页面:金额焦点灰度
     */
    @ConfElement(name = "hbloandeal_try_lend_page_lend_amount_focus_gray")
    private Integer tryLendPageLendAmountFocus = 0;

    /**
     * 强制阅读-取资方协议列表
     */
    @ConfElement(name = "hbloandeal_show_agreement_bank_list")
    private List<String> showAgreementBankList;


    /**
     * 商汤人脸SDK升级灰度
     **/
    @ConfElement(name = "hbloandeal_face_st_upgrade_config")
    private Integer faceRecognitionStUpgrade = 0;

    /**
     * 提前结清优化页面提示配置
     */
    @ConfElement(name = "hbloandeal_early_settle_tips_config")
    private Map<String, String> earlySettleTips;

    /**
     * 借款提交改造灰度
     */
    @ConfElement(name = "hbloandeal_lend_confirm_gray")
    private Integer lendConfirmGray = 0;

    /**
     * H5借款2期后置补件改造灰度
     */
    @ConfElement(name = "hbloandeal_h5_lend_post_risk_block_gray")
    private Integer h5LendPostRiskBlockGray = 0;

    /**
     * 借款营销优惠券2.0-试算灰度
     */
    @ConfElement(name = "hbloandeal_lend_coupon_market_v2_trialScheme_gray")
    private Integer lendCouponMarketV2TrialSchemeGray = 0;

    /**
     * 借款营销优惠券2.0-借款第一步灰度
     */
    @ConfElement(name = "hbloandeal_lend_coupon_market_v2_tryLend_gray")
    private Integer lendCouponMarketV2TryLendGray = 0;

    /**
     * 借款营销优惠券2.0-bizFlow相关
     */
    @ConfElement(name = "hbloandeal_lend_coupon_market_v2_bizFlow")
    private Map<String, String> lendCouponMarketV2BizFlow;

    /**
     * 借款营销优惠券2.0-借款试算调用sparkling超时时间（单位：毫秒）
     */
    @ConfElement(name = "hbloandeal_lend_coupon_market_v2_sparkling_time")
    private Integer lendCouponMarketV2SparklingTime = 1000;

    /**
     * 域名映射匹配 - 最终版
     */
    @ConfElement(name = "hbloandeal_ipv6_proxy_address_the_end")
    private Map<String, Map<String, String>> ipv6ProxyAddressTheEnd;

    /**
     * 网络代理-缓存标记的超时时间（单位为分）
     */
    @ConfElement(name = "hbloandeal_zone_proxy_tag_cache_timeout")
    private Integer zoneProxyTagCacheTimeout = 5;

    /**
     * 借款流程bizFlow相关
     */
    @ConfElement(name = "hbloandeal_lend_process_bizFlow")
    private Map<String, String> lendProcessBizFlow;


    /**
     * 极速借款灰度开关
     */
    @ConfElement(name = "hbloandeal_convenient_lend_gary")
    private Integer convenientLendGray = 0;

    /**
     * 极速借款相关配置
     * {
     * "completionLendOrderTime": 5,
     * "minThresholdLimit": 100000,
     * "maxLendSchemeAmount": 5000000,
     * "defaultTitleRichText": "再借一笔",
     * "titleRichText": "<font color='#FFF8D3' size='19' ><strong>借款提交成功，再借一笔可享</strong></font><font size='29' color='#FFF8D3'><strong>%s</strong></font><font size='19' color='#FFF8D3'><strong>元减免优惠</strong></font>",
     * "titlePictureUrl": "https://lattehtml.lattebank.com/cms/imageUrl/pw9tfnxokte.png",
     * "lendAmountKey": "借款金额",
     * "lendAmountUnit": "元",
     * "minAmountUnit": 10000,
     * "lendResultPageFrequency": {
     * "isAlert": true,
     * "frequency": 1
     * },
     * "homePageFrequency": {
     * "isAlert": true,
     * "frequency": 3
     * },
     * "convenientConfirmConfig": {
     * "title": "提示",
     * "message": "您发呆的时间太长了，请返回首页",
     * "trackName": "极速借款-借款提交-时效过期",
     * "negativeInfo": {
     * "text": "取消",
     * "url": "huanbei://tab/O"
     * },
     * "positiveInfo": {
     * "text": "去借款",
     * "url": "huanbei://lc/borrow?bizType=CASH"
     * }
     * },
     * "submitButton": {
     * "buttonName": "同意协议并再借一笔",
     * "jumpUrl": "",
     * "forward": true
     * },
     * "cancelButton": {
     * "buttonName": "取消",
     * "jumpUrl": "",
     * "forward": false
     * }
     * }
     */
    @ConfElement(name = "hbloandeal_convenient_lend_info")
    private ConvenientLendConfig convenientLendInfo;

    /**
     * 极速借款-强制阅读灰度开关
     */
    @ConfElement(name = "hbloandeal_convenient_lend_agreement_gary")
    private Integer convenientLendAgreementGray = 0;

    /**
     * 极速借款-业务类型过滤配置
     */
    @ConfElement(name = "hbloandeal_convenient_lend_bizType_info")
    private List<String> convenientLendBizTypeList;

    /**
     * 分期还款金额提示
     */
    @ConfElement(name = "hbloandeal_stage_amount_tip_config")
    private String stageAmountTipConfig;

    /**
     * 轻资产H5灰度开关
     */
    @ConfElement(name = "hbloandeal_light_h5_gray_config")
    private Integer lightH5GraySwitch = 0;

    /**
     * 极速借款标签灰度
     */
    @ConfElement(name = "hbloandeal_convenient_featureHub_list")
    private List<String> convenientFeatureHubList;

    /**
     * 极速借款标签灰度-响应最大耗时
     */
    @ConfElement(name = "hbloandeal_convenient_featureHub_time")
    private Integer convenientFeatureHubTime = 1000;

    /**
     * 借款4.0 - 第一阶段配合风险灰度（H5未上线，兼容客户端）
     */
    @ConfElement(name = "hbloandeal_lend_v4_first_step_risk_gary")
    private Integer lendV4FirstStepRiskGray = 0;

    /**
     * 借款4.0 - 第二阶段配合H5页面总灰度
     */
    @ConfElement(name = "hbloandeal_lend_v4_second_step_h5_gary")
    private Integer lendV4SecondStepH5Gray = 0;

    /**
     * 借款4.0 - 业务补件项流程配置
     * {
     * "PEOPLE_CREDIT": {
     * "name": "agreePbcAgreementResolver",
     * "order": 1
     * },
     * "OPEN_ACCOUNT": {
     * "name": "openAccountResolver",
     * "order": 2
     * },
     * "DYNAMIC_VERIFICATION_CODE": {
     * "name": "lendSubmitResolver",
     * "order": 3
     * }
     * }
     */
    @ConfElement(name = "hbloandeal_lend_v4_execution_item")
    private Map<String, ExecutionItemInfo.ItemInfo> lendV4ExecutionItem;

    /**
     * 借款4.0 - 轻资产业务补件项流程配置
     */
    @ConfElement(name = "hbloandeal_light_lend_v4_execution_item")
    private ExecutionItemInfo lightLendV4ExecutionItem;

    /**
     * 轻资产H5-借款所在地资方列表-借款提交
     */
    @ConfElement(name = "hbloandeal_light_h5_lend_location_list")
    private List<String> lightH5LendLocationBankList;

    /**
     * 轻资产H5-借款所在地弹框-借款提交
     */
    @ConfElement(name = "hbloandeal_light_h5_lend_location_config")
    private LightH5LendLocationConfig lightH5LendLocationConfig;

    /**
     * 极速借款- 需要发动码灰度
     */
    @ConfElement(name = "hbloandeal_convenient_need_send_vCode_gray")
    private Integer convenientNeedSendVCodeGray = 0;

    /**
     * 缓存数据的超时时间（单位为秒）
     */
    @ConfElement(name = "hbloandeal_h5_lend_cache_timeout")
    private Integer h5LendCacheTimeout = 1800;

    /**
     * h5 借款 业务属性配置
     */
    @ConfElement(name = "hbloandeal_h5_asset_info")
    private Map<String, ApiAssetInfoBo> apiAssetInfoBoMap;

    /**
     * h5校验code映射话术配置
     */
    @ConfElement(name = "hbloandeal_h5_error_code_message")
    private Map<String, MatchErrorCodeMsgInfo> h5ErrorCodeMessage;

    /**
     * h5风险补件弹窗话术信息
     */
    @ConfElement(name = "hbloandeal_h5_risk_block_error_code_message")
    private Map<String, Map<String, H5RiskBlockInfoBo>> h5RiskBlockInfo;

    /**
     * h5 还款方式列表，by 渠道配置
     */
    @ConfElement(name = "hbloandeal_h5_repayway_message")
    private Map<String, Map<String, H5LendTrialPageInfoBo.H5RepayWay>> h5RepayWayInfoMap;

    /**
     * h5 储蓄卡相关配置
     */
    @ConfElement(name = "hbloandeal_h5_debit_card_info_message")
    private Map<String, H5DebitCardInfoBo> debitCardInfoBoMap;

    /**
     * h5 借款默认职业信息
     */
    @ConfElement(name = "hbloandeal_h5_deafault_purpose_info_message")
    private Map<String, List<LendPurpose>> defaultPurposeInfoList;

    /**
     * h5 借款组件数据配置
     */
    @ConfElement(name = "hbloandeal_h5_component_data_config")
    private Map<String, Map<String, Object>> h5ComponentDataConfigMap;

    /**
     * h5 借款组件列表 by channel
     */
    @ConfElement(name = "hbloandeal_h5_component_list_info_config")
    private Map<String, Map<String, List<String>>> componentListInfo;

    /**
     * h5借款需要执行的补件项 by channel
     */
    @ConfElement(name = "hbloandeal_h5_execution_items_config")
    private Map<String, Map<String, List<String>>> executionItems;

    /**
     * h5 借款相关页面配置信息
     */
    @ConfElement(name = "hbloandeal_h5_lend_page_info_config")
    private H5LendPageInfoBo h5LendPageInfoBo = new H5LendPageInfoBo();


    /**
     * 人行协议弹框配置
     */
    @ConfElement(name = "hbloandeal_h5_pbc_agreement_pop_config")
    private Map<String, PbcAgreementPopBo> h5PbcAgreementPopConfig;

    @ConfElement(name = "hbloandeal_h5_lend_security_step")
    private Map<String, H5LendSecurityStepBo> h5LendSecurityStep;

    @ConfElement(name = "hbloandeal_h5_face_ocr_base_info")
    private H5FaceOcrBaseInfo h5FaceOcrBaseInfo;

    /**
     * 借款4.0 - 补件相关开关控制
     */
    @ConfElement(name = "hbloandeal_lend_v4_supplement_control_switch")
    private LendV4SupplementControlBo lendV4SupplementControlBo;

    /**
     * 借款4.0 - 保险搭售响应熔断阈值（以毫秒为单位）
     */
    @ConfElement(name = "hbloandeal_lend_v4_insure_fuse_time")
    private Integer lendV4InsureFuseTime = 0;


    /**
     * 试算页面-协议里利率资方展示配置(重)
     */
    @ConfElement(name = "hbloandeal_sign_bank_rateInfo_config")
    private Map<String, BankRateInfo> signBankRateInfoConfig;

    /**
     * 轻资产借款4.0 - 第一阶段配合风险灰度（H5未上线，兼容客户端）
     */
    @ConfElement(name = "hbloandeal_light_lend_v4_first_step_risk_gary")
    private Integer lightLendV4FirstStepRiskGray = 0;

    /**
     * 额度不足codes
     */
    @ConfElement(name = "hbloandeal_lend_match_credit_limit_codes")
    private List<String> creditLimitCodes = Lists.newArrayList();

    /**
     * h5借款-试算页面-职业信息随机默认code
     */
    @ConfElement(name = "hbloandeal_h5_lend_occupation_random_default_code")
    private Map<String, List<String>> h5LendOccupationRandomDefaultCode = Maps.newHashMap();

    /**
     * 借款确认对客错误码映射配置
     */
    @ConfElement(name = "hbloandeal_lend_confirm_error_code_config")
    private Map<String, String> lendConfirmErrorCodeConfig;

    /**
     * 主营借款流程-重资产页面布局配置
     */
    @ConfElement(name = "hbloandeal_lend_layout_heavy_page_component_config")
    private CopyOnWriteArrayList<LendLayoutComponent> lendLayoutHeavyPageComponent;

    /**
     * 主营借款流程-轻资产页面布局配置
     */
    @ConfElement(name = "hbloandeal_lend_layout_light_page_component_config")
    private CopyOnWriteArrayList<LendLayoutComponent> lendLayoutLightPageComponent;

    /**
     * 居住地展示资方需要的地址数
     */
    @ConfElement(name = "lend_location_num_by_asset_bank")
    private Map<String, LendLocationConfigInfo> lendLocationNumByAssetBank;

    /**
     * 重转轻流程灰度开关
     */
    @ConfElement(name = "hbloandeal_Lend_heavy_to_light_gray")
    private Integer lendHeavyToLightGray = 0;

    /**
     * 重转轻流程toast提示
     */
    @ConfElement(name = "hbloandeal_Lend_heavy_to_light_config")
    private HeavyToLightConfigBo lendHeavyToLightConfig;

    /**
     * 借款降息配置
     */
    @ConfElement(name = "hbloandeal_user_discount_gray_config")
    private Integer userDiscountGrayConfig = 1;

    /**
     * 灵活还款-借款流程总灰度(值为1则击中灰度，值为0未击中)
     */
    @ConfElement(name = "hbloandeal_lend_free_repay_gray")
    private Integer lendFreeRepayGray = 0;

    /**
     * 灵活还款-借款流程-还款计划页面利率展示灰度
     */
    @ConfElement(name = "hbloandeal_lend_repay_plan_free_repay_rate_gray")
    private Integer lendRepayPlanFreeRepayRateGray = 0;

    /**
     * 灵活还款相关配置
     */
    @ConfElement(name = "hbloandeal_lend_free_repay_config_info")
    private Map<String, FreeRepayConfigInfo> lendFreeRepayConfigInfo;

    /**
     * 异步绑卡相关配置
     */
    @ConfElement(name = "hbloandeal_asy_card_bank_info")
    private CardAsyConfig asyCardBankInfo;

    /**
     * 轻资产H5绑卡页灰度
     */
    @ConfElement(name = "hbloandeal_light_h5_bind_gray")
    private Integer lightH5BindGray = 0;

    /**
     * 借款协议添加字段开关
     */
    @ConfElement(name = "hbloandeal_lend_agreement_add_gray")
    private Integer lendAgreementAddGray = 0;


    /**
     * hbloandeal 调用 paymentengine / cardengine 开关控制剥离资金配置中心，改为技术开关
     * 该配置用来替代之前从资金配置中心配置 用以判断卡相关操作是走ce还是pe
     */
    @ConfElement(name = "hbloandeal_card_info_from_pe_banks")
    private List<String> cardInfoFromPeBanks;

    /**
     * 需要二次绑卡的资方列表
     */
    @ConfElement(name = "hbloandeal_need_double_bind_card_list_config")
    private List<String> doubleBindCardList = Lists.newArrayList();

    /**
     * 极速借款v2 标签灰度
     */
    @ConfElement(name = "hbloandeal_convenient_v2_featureHub_list")
    private List<String> convenientV2FeatureHubList;

    /**
     * 极速借款v2 灰度开关
     */
    @ConfElement(name = "hbloandeal_convenient_v2_lend_gary")
    private Integer convenientV2LendGray = 0;

    /**
     * 极速借款v2 相关配置
     */
    @ConfElement(name = "hbloandeal_convenient_v2_lend_info")
    private ConvenientLendV2Config convenientLendV2Config;

    /**
     * 借款结果页by资方新增logo 相关配置
     */
    @ConfElement(name = "hbloandeal_bankIcon_config")
    private Map<String, Object> bankIconConfig = new HashMap<String, Object>() {
        {
            put("supportImageSuffix", Lists.newArrayList(".png", ".PNG"));
            put("imageHtml", "</img>");
        }
    };

    @ConfElement(name = "hbloandeal_sign_entry_switch_config")
    private Map<String, Integer> signEntrySwitchConfig;

    @ConfElement(name = "hbloandeal_resign_flow_execute_param_bo")
    private ResignFlowExecuteParamBo resignFlowExecuteParamBo;


    /**
     * 借款居住地策略化灰度 - 轻资产
     */
    @ConfElement(name = "hbloandeal_lend_location_strategy_light_gray")
    private Integer lendLocationStrategyLightGray = 0;

    /**
     * 借款居住地策略化灰度 - 重资产
     */
    @ConfElement(name = "hbloandeal_lend_location_strategy_heavy_gray")
    private Integer lendLocationStrategyHeavyGray = 0;

    /**
     * 借款居住地策略化灰度 - 预借款
     */
    @ConfElement(name = "hbloandeal_lend_location_strategy_preLoan_gray")
    private Integer lendLocationStrategyPreLoanGray = 0;

    /**
     * 借款居住地策略化-兜底默认列表
     */
    @ConfElement(name = "hbloandeal_lend_location_strategy_default_list")
    private LendLocationStrategyDefault lendLocationStrategyDefaultList;

    /**
     * 灵活还款二期-借款流程灰度
     */
    @ConfElement(name = "hbloandeal_Lend_free_repay_v2_gray")
    private Integer lendFreeRepayV2Gray = 0;

    /**
     * 灵活还款二期相关配置
     */
    @ConfElement(name = "hbloandeal_lend_free_repay_config_v2_info")
    private Map<String, FreeRepayConfigV2Info> lendFreeRepayConfigV2Info;

    /**
     * 主营借款流程-结果页面布局配置
     */
    @ConfElement(name = "hbloandeal_lend_layout_result_page_config")
    private CopyOnWriteArrayList<LendLayoutComponent> lendLayoutResultPageComponent;

    /**
     * 主营借款流程-结果页面布局灰度
     */
    @ConfElement(name = "hbloandeal_lend_layout_result_page_gray")
    private Integer lendLayoutResultPageGray = 0;

    /**
     * 轻资产需要展示多协议列表且不从preLend资方接口获取的资方- add Amount
     */
    @ConfElement(name = "hbloandeal_more_agreement_light_banks")
    private List<String> moreAgreementLightBanks;

    /**
     * 重新签约页面居住地信息基础配置
     */
    @ConfElement(name = "hbloandeal_resign_location_base_info")
    private ResignLocationBaseInfoBo resignLocationBaseInfo;

    /**
     * 协议信息
     */
    @ConfElement(name = "hbloandeal_resign_contract_info_info")
    private Map<String, ContractInfoBo> contractInfoBo;

    /**
     * 极速借款2.0 - 贷中拒绝实时调价拒绝原因
     */
    @ConfElement(name = "hbloandeal_convenient_v2_adjust_reasons")
    private List<String> convenientV2AdjustReasons;

    /**
     * 借款协议强弹配置
     */
    @ConfElement(name = "hbloandeal_rebuild_pbc_agreement_pop_configs")
    private RebuildPbcAgreementPopConfigs rebuildPbcAgreementPopConfigs;

    /**
     * 页面工厂 - 借款组件化支持灰度开关
     */
    @ConfElement(name = "hbloandeal_page_factory_lend_gray")
    private Integer pageFactoryLendGray = 0;

    /**
     * 页面工厂 - 重资产固定组件信息
     */
    @ConfElement(name = "hbloandeal_page_factory_fix_area_info")
    private List<LendLayoutComponentData.ChildrenComponent> childrenComponentListConfigs;

    /**
     * 页面工厂 - 轻资产固定组件信息
     */
    @ConfElement(name = "hbloandeal_page_factory_light_fix_area_info")
    private List<LendLayoutComponentData.ChildrenComponent> lightChildrenComponentListConfigs;

    /**
     * 页面工厂 - 重资产试算页头部提示组件信息
     */
    @ConfElement(name = "hbloandeal_page_factory_heavy_scheme_title_info")
    private Map<String, LendTitleComponentConfigBo> heavyPageFactorySchemeTitleConfigs;

    /**
     * 页面工厂 - 轻资产试算页头部提示组件信息
     */
    @ConfElement(name = "hbloandeal_page_factory_light_scheme_title_info")
    private Map<String, LendTitleComponentConfigBo> lightPageFactorySchemeTitleConfigs;

    /**
     * 页面工厂 - 结果页头部提示组件信息
     */
    @ConfElement(name = "hbloandeal_page_factory_result_title_info")
    private Map<String, LendTitleComponentConfigBo> pageFactoryResultTitleConfigs;

    /**
     * 借款凭证上传入口展示资方列表配置
     */
    @ConfElement(name = "hbloandeal_lend_evidence_entrance_configs")
    private List<String> lendEvidenceEntranceConfigs = Lists.newArrayList();

    /**
     * 借款凭证上传一个订单一天最大的上传次数
     */
    @ConfElement(name = "hbloandeal_lend_evidence_limitNum_configs")
    private Integer lendEvidenceLimitNumConfigs = 100;

    /**
     * 极速借款二期-金额切换开关 0取上次金额 1取一期逻辑
     */
    @ConfElement(name = "hbloandeal_convenient_v2_amount_config")
    private Integer convenientV2AmountSwitch = 0;

    /**
     * 预借款重构流程-借款第一步页面布局配置
     */
    @ConfElement(name = "hbloandeal_pre_try_lend_layout_component_config")
    private List<cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent> preTryLendLayoutComponentConfig;

    /**
     * 预借款重构流程-页面标题/在线客服配置/公告栏
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_title_config")
    private Map<String, PreLoanPageTitleBo> preLendPageTitleConfig;

    /**
     * 预借款重构流程-页面金额配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_amount_config")
    private PreLoanPageAmountBo preLendPageAmountConfig;

    /**
     * 预借款重构流程-页面按钮配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_button_config")
    private Map<String, String> preLendPageButtonConfig;

    /**
     * 预借款重构流程-试算分期配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_stage_config")
    private LendPlanStageBo preLendStageConfig;

    /**
     * 预借款重构流程-借款第二步页面布局配置
     */
    @ConfElement(name = "hbloandeal_pre_scheme_layout_component_config")
    private List<cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent> preSchemeLayoutComponentConfig;

    /**
     * 预借款重构流程-试算还款配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_repay_config")
    private LendPlanRepayBo preLendPageRepayConfig;

    /**
     * 预借款重构流程-试算还款计划配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_repay_plan_config")
    private LendPlanRepayPlanBo preLendPageRepayPlanConfig;

    /**
     * 预借款重构流程-试算优惠券配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_coupon_config")
    private LendPlanCouponBo preLendPageCouponConfig;

    /**
     * 预借款重构流程-试算页面职业信息配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_occupation_config")
    private LendPlanOccupationBo preLendPageOccupationConfig;

    /**
     * 预借款重构流程-试算页面婚姻配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_marriage_config")
    private MarriageInfo preLendPageMarriageConfig;

    /**
     * 预借款重构流程-试算页面收入配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_income_config")
    private IncomeInfo preLendPageIncomeConfig;

    /**
     * 预借款重构流程-试算页面公司配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_company_config")
    private CompanyInfo preLendPageCompanyConfig;

    /**
     * 预借款重构流程-个人信息灰度配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_personal_gray_config")
    private Map<String, PersonalInformationItem> preLendPagePersonalGrayConfig;

    /**
     * 预借款重构流程-借款用途展示配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_purpose_config")
    private LendPlanPurposeBo preLendPagePurposeConfig;

    /**
     * 预借款重构流程-借款利率配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_page_rate_config")
    private RateInfo preLendPageRateConfig;

    /**
     * 页面工厂 - 放款机构名称从配置中心取
     */
    @ConfElement(name = "hbloandeal_lend_institution_name_gray")
    private Integer lendInstitutionNameGrayConfig = 0;

    /**
     * 页面工厂 - 借款通用富文本配置
     */
    @ConfElement(name = "hbloandeal_page_factory_lend_text_config")
    private Map<String, String> pageFactoryLendTextConfig;

    /**
     * 动码发送调用paymentengine 扩展参数池
     */
    @ConfElement(name = "paymentengine_bind_card_ext_limit_key")
    private List<String> peVcodeExtendPatams;

    /**
     * 预借款重构流程-自动试算灰度
     */
    @ConfElement(name = "hbloandeal_pre_lend_auto_amount_gray_config")
    private Integer preLendAutoAmountGrayConfig = 0;

    /**
     * 预借款重构流程-整体流程灰度
     */
    @ConfElement(name = "hbloandeal_pre_lend_process_gray_config")
    private Integer preLendProcessGrayConfig = 0;

    /**
     * 预借款重构流程-T0加载页配置
     */
    @ConfElement(name = "hbloandeal_pre_lend_t0_config")
    private LendPlanT0Bo preLendT0Config;

    /**
     * 预借款重构流程-借款结果页面布局配置
     */
    @ConfElement(name = "hbloandeal_pre_result_layout_component_config")
    private List<cn.caijiajia.hbloandeal.bo.layout.LendLayoutComponent> preResultLayoutComponentConfig;

    /**
     * 预借款重构流程-借款结果页面-头部栏位配置
     */
    @ConfElement(name = "hbloandeal_pre_result_top_title_config")
    private Map<String, LendPlanResultTitleBo> preResultTopTitleConfig;

    /**
     * 预借款重构流程-借款结果页面-描述栏位配置
     */
    @ConfElement(name = "hbloandeal_pre_result_describe_config")
    private LendPlanResultDescribeBo preResultDescribeConfig;

    /**
     * 预借款重构流程-借款结果页面-底部描述配置
     */
    @ConfElement(name = "hbloandeal_pre_result_bottom_describe_config")
    private String preResultBottomDescribeConfig;
    /**
     * 协议异步获取的资方bank
     */
    @ConfElement(name = "hbloandeal_protcol_async_banks")
    private List<String> protcolAsyncBanks;

    /**
     * 试算展示联合贷信息bank MSXF
     */
    @ConfElement(name = "hbloandeal_lend_union_show_info_banks")
    private List<String> unionLoanBanks = Lists.newArrayList();

    /**
     * 借款卡过滤策略超时时间
     */
    @ConfElement(name = "hbloandeal_card_filter_sprkling_time_out")
    private Integer cardFilterSprklingTimeOut = 500;

    /**
     * 借款金额单位配置-by 业务类型&productCd
     */
    @ConfElement(name = "hbloandeal_lend_amount_unit_config")
    private Map<String, Map<String, Integer>> lendAmountUnitConfig;

    /**
     * 小程序渠道
     */
    @ConfElement(name = "hbloandeal_webapp_channels_config")
    private List<String> webappChannels = Lists.newArrayList();


    /**
     * 默认借款用途勾选项配置
     */
    @ConfElement(name = "hbloandeal_default_lend_use_info")
    private LendUseInfoBo defaultLendUseInfo;

    /**
     * 借款用途放行业务列表
     */
    @ConfElement(name = "hbloandeal_lend_use_pass_bizType_list")
    private List<String> lendUsePassBizTypeList;

    /**
     * 极速借款v3-接受借款结果消息配置
     */
    @ConfElement(name = "hbloandeal_convenient_lend_fail_config")
    private ConvenientLendFailConfig convenientLendFailConfig;

    /**
     * 极速借款v3-（借款结果资方拒绝） 相关配置
     */
    @ConfElement(name = "hbloandeal_convenient_v2_lend_result_adjust")
    private ConvenientLendV2Config convenientLendV2LendResultAdjustInfoConfig;

    /**
     * 极速借款v3 -借款结果资方拒绝，金额切换开关 0取上次金额 1取一期逻辑
     */
    @ConfElement(name = "hbloandeal_convenient_v3_amount_config")
    private Integer convenientV3AmountSwitch = 0;

    /**
     * 极速借款v3 -接受借款结果消息灰度开关
     */
    @ConfElement(name = "hbloandeal_convenient_v3_gray_config")
    private Integer convenientV3GrayConfig = 0;

    /**
     * 还款方式提示话术配置
     */
    @ConfElement(name = "hbloandeal_trail_annual_rate_tip_new_config")
    private TrailAnnualRateTipNewBo trailAnnualRateTipNewBo;

    /**
     * 预借款贷中补件标签列表灰度
     */
    @ConfElement(name = "hbloandeal_pre_loan_supplement_featureHub_list")
    private List<String> preLoanSupplementFeatureHubList;

    /**
     * 预借款贷中补件配置
     */
    @ConfElement(name = "hbloandeal_pre_loan_supplement_Info")
    private SupplementInfoConfigBo preLoanSupplementInfo;

    /**
     * 协议签约策略执行配置
     */
    @ConfElement(name = "hbloandeal_exe_protocol_sign_sprkling_config")
    private ExeProtocolSignSprklingConfBo exeProtocolSignSprklingConfBo;

    /**
     * 借款利率展示灰度开关
     */
    @ConfElement(name = "hbloandeal_lend_rate_gray_config")
    private Integer lendRateGrayConfig = 0;

    /**
     * 借款利率展示标签灰度列表
     */
    @ConfElement(name = "hbloandeal_lend_rate_featureHub_list_gray")
    private LendRateFeatureHubGrayBo lendRateFeatureHubListGray;


    /**
     * 借款利率展示配置
     */
    @ConfElement(name = "hbloandeal_lend_rate_config")
    private Map<String, LendRateConfigBo> lendRateConfig;

    /**
     * 借款利率约束配置
     */
    @ConfElement(name = "hbloandeal_lend_rate_constraint_config")
    private LendRateConstraintConfigBo lendRateConstraintConfig;

    /**
     * 预借款洞察补件配置
     */
    @ConfElement(name = "hbloandeal_preloan_insight_supplement_cof")
    private Map<String, PreloanInsightSupplementCofBo> preloanInsightSupplementCof = Maps.newHashMap();


    /**
     * 对客额度灰度开关
     */
    @ConfElement(name = "hbloandeal_customer_limit_gray_config")
    private Integer customerLimitGray = 0;

    /**
     * 客户端版本配置小程序支持渠道列表
     */
    @ConfElement(name = "hbloandeal_appVersion_support_mini_channel")
    private List<String> appVersionSupportMiniChannel;


    /**
     * 跳转外部第三方绑卡页面配置
     */
    @ConfElement(name = "hbloandeal_outside_bind_card_page_conf")
    private OutSideBindCardPageBo outSideBindCardPageBo = new OutSideBindCardPageBo();

    /**
     * 优惠券优化总灰度
     */
    @ConfElement(name = "hbloandeal_coupon_upgrade_gray_config")
    private Integer couponUpgradeGrayConfig = 0;

    /**
     * 优惠券优化总灰度
     */
    @ConfElement(name = "hbloandeal_coupon_upgrade_gray_config_v2")
    private Integer couponUpgradeGrayConfigV2 = 0;

    /**
     * 优惠券栏位不展示灰度配置
     */
    @ConfElement(name = "hbloandeal_coupon_not_show_gray_config")
    private Integer couponNotShowGrayConfig = 0;

    /**
     * 优惠券栏位不展示标签配置
     */
    @ConfElement(name = "hbloandeal_coupon_not_show_featureHub_config")
    private LendCouponFeatureHubGrayBo couponNotShowFeatureHubConfig;

    /**
     * 优惠券不可用原因对客映射话术
     */
    @ConfElement(name = "hbloandeal_coupon_disable_message_config")
    private Map<String, String> couponDisableMessage;

    /**
     * 优惠券对客栏位展示信息
     */
    @ConfElement(name = "hbloandeal_coupon_show_message_config")
    private CouponLendConfigBo couponLendConfigBo;

    /**
     * 极速借款2.0 - 风险消息分期处理开关
     */
    @ConfElement(name = "hbloandeal_convenient_v2_stage_gray_config")
    private Integer convenientV2StageGrayConfig = 0;

    /**
     * 贷中补件重构-补件跳转对客信息配置
     */
    @ConfElement(name = "hbloandeal_jump_info_supplement_config")
    private SupplementJumpInfoConfig supplementJumpInfoConfig;

    /**
     * 贷中补件重构总灰度开关
     */
    @ConfElement(name = "hbloandeal_supplement_upgrade_gray_config")
    private Integer supplementUpgradeGrayConfig = 0;

    /**
     * 借款1.0下线配置优化
     */
    @ConfElement(name = "hbloandeal_lend_v1_deadLine_map_config")
    private Map<String, TryLendResp.AlertInfo> lendV1DeadLineMapConfig;

    /**
     * 卡相关配置展示信息
     */
    @ConfElement(name = "hbloandeal_cards_show_info_bo_config")
    private CardListShowInfoConfBo cardListShowInfoConf;

    /**
     * 绑卡相关子场景码
     */
    @ConfElement(name = "hbloandeal_bind_card_sub_scene_codes_config")
    private Map<String, String> bindCardSubSceneCodes;

    /**
     * 协议对账发送邮件对客配置信息
     */
    @ConfElement(name = "hbloandeal_agreement_email_customer_config")
    private Map<String, AlertInfo> agreementEmailCustomerConfig;

    /**
     * 结清证明页信息配置
     */
    @ConfElement(name = "hbloandeal_settle_cert_page_conf")
    private SettleCertPageConfBo settleCertPageConfBo;

    /**
     * 不合作资方信息配置 当不合作资方新逻辑全量，本配置废弃
     */
    @ConfElement(name = "hbloandeal_uncooperative_asset_info_config")
    private Map<String, UncooperativeAssetInfo> uncooperativeAssetInfoConfigs = Maps.newHashMap();

    /**
     * 不合作资方信息配置
     */
    @ConfElement(name = "hbloandeal_uncooperative_asset_info_v2_config")
    private Map<String, UncooperativeAssetInfoV2> uncooperativeAssetInfoV2Configs = Maps.newHashMap();

    @ConfElement(name = "hbloandeal_process_bizFlow_v2")
    private Map<String, String> lendProcessBizFlowV2;

    @ConfElement(name = "hbloandeal_bizflow_upgrade_switch_config")
    private Map<String, Boolean> bizFlowUpgradeSwitch;

    @ConfElement(name = "hbloandeal_trials_cheme_card_optimize_conf")
    private TrialschemeCardListOptimizeConfBo cardListOptimizeConfBo = new TrialschemeCardListOptimizeConfBo();

    /**
     * 试算页银行卡功能优化开关 - 预借款
     */
    @ConfElement(name = "hbloandeal_trial_scheme_optimize_conf")
    private Map<String, Boolean> trialSchemeOptimizeConf;

    /**
     * 试算页银行卡功能优化开关 - 主营借款
     */
    @ConfElement(name = "hbloandeal_loan_trial_scheme_optimize_conf")
    private Map<String, Boolean> loanTrialSchemeOptimizeConf;

    /**
     * 一键绑卡支持卡的信息
     */
    @ConfElement(name = "paymentengine_bind_card_supported_bank")
    private Map<String, Map<String, CardSupportedBankBo>> paymentEngineBindCardSupportedBank;

    /**
     * 一键绑卡通用配置
     */
    @ConfElement(name = "hbloandeal_bindcard_common_config")
    private QuickBindCommonCardConfig quickBindCardCommonConfig;


    /**
     * 一键绑卡不展示的资方
     */
    @ConfElement(name = "quick_bind_card_not_show_assetbank")
    private List<String> quickBindCardNotShowAssetBank;

    @ConfElement(name = "hbloandeal_repay_lend_detail_desc_config")
    private Map<String, String> repayLendDetailDescConfig;

    /**
     * 借款路由失败专项-额度降额灰度开关
     */
    @ConfElement(name = "hbloandeal_limit_less_gray_config")
    private Integer limitLessGrayConfig = 0;

    /**
     * 不合作资方列表（关联资金组的配置）
     */
    @ConfElement(name = "offline_docking_conf")
    private List<String> notCooperationAssetBanks = Lists.newArrayList();


    /**
     * 卡解绑相关提示话术
     */
    @ConfElement(name = "hbloandeal_card_unbind_msgs")
    private Map<String, String> cardUnbindMsgs = Maps.newHashMap();

    /**
     * 借款发起时机：静默触发补件身份证OCR
     * 1 生效
     */
    @ConfElement(name = "hbloandeal_lend_silence_ocr_config")
    private Integer lendSlienceOcr = 0;

    /**
     * 弹窗配置
     */
    @ConfElement(name = "hbloandeal_popup_box_conf")
    private Map<String, PopupBoxBo> popupBoxBo;

    /**
     * 借款5.0总灰度 - 重资产
     */
    @ConfElement(name = "hbloandeal_lendV5_gray_config")
    private LendV5GrayConfig lendV5GrayConfig;

    /**
     * 借款5.0总灰度 - 轻资产
     */
    @ConfElement(name = "hbloandeal_lendV5_light_gray_config")
    private LendV5GrayConfig lendV5LightGrayConfig;

    /**
     * 借款5.0总灰度 - 预借款
     */
    @ConfElement(name = "hbloandeal_lendV5_preLoan_gray_config")
    private LendV5GrayConfig lendV5GrayPreLoanConfig;

    /**
     * 魔方特征sdk迁移灰度
     */
    @ConfElement(name = "hbloandeal_magicquery_gray_config")
    private Integer magicQueryGrayConfig = 0;

    /**
     * DCP账单提交校验调用账务车间熔断时间配置
     */
    @ConfElement(name = "hbloandeal_bill_repay_check_fuse_times")
    private Integer billRepayCheckFuseTimes = 5000;

    /**
     * 额度重审后预借款灰度开关,0关闭,1打开
     */
    @ConfElement(name = "hbloandeal_limit_review_preloan_gray_config")
    private Integer limitReviewPreloanGrayConfig = 0;

    /**
     * 订单号缓存超时时间
     */
    @ConfElement(name = "hbloandeal_repay_order_list_timeout")
    private Integer repayOrderListTimeout = 1800;

    /**
     * 会员试算用券优化 REQ-30315
     */
    @ConfElement(name = "hbloandeal_vip_trial_scheme_use_coupon_config")
    private Integer vipTrialSchemeUseCoupon = 0;

    /**
     * 试算流程会员弹窗开关配置
     */
    @ConfElement(name = "hbloandeal_vip_pop_up_switch_config")
    private Map<String, Boolean> vipPopupSwitchConfig;

    /**
     * 提额降息功能开关支持by资方配置
     */
    @ConfElement(name = "hbloandeal_user_discount_gray_new_config")
    private Map<String, Boolean> userDiscountGray = Maps.newHashMap();


    /**
     * 费用明细描述配置 REQ-30340
     */
    @ConfElement(name = "hbloandeal_fee_detail_description_config")
    private Map<String, List<FeeDetailDescriptionModule>> feeDetailDescriptionConfig = new HashMap<>();

    /**
     * 展示订单的日期上限 单位:天
     */
    @ConfElement(name = "hbloandeal_show_order_threshold_days")
    private Integer showOrderThresholdDays;

    /**
     * 解绑卡改调用paymentengine开关,0关闭,1打开
     */
    @ConfElement(name = "hbloandeal_unbind_card_paymentengine_gray_config")
    private Integer unbindCardPaymentengineGrayConfig = 0;

    /**
     * 解绑卡调用paymentengine异常映射
     */
    @ConfElement(name = "hbloandeal_unbind_card_exception_map")
    private Map<String, JSONObject> unbindCardExceptionMap = new HashMap<>();

    /**
     * 轻资产t0页流程开关，因为需要by版本，所以单独写了开关
     */
    @ConfElement(name = "hbloandeal_light_t0_page_cut_conf")
    private Integer lightT0PageSwitch = 0;

    /**
     * 还款校验话术字典映射 by资方
     */
    @ConfElement(name = "hbloandeal_repay_check_error_dictionary_map")
    private Map<String, Map<String, String>> repayCheckErrorDictMap = Maps.newHashMap();

    /**
     * 借款bizType修正配置，配置规则中配置对应标签
     */
    @ConfElement(name = "hbloandeal_biz_type_fix_conf")
    private BizTypeFixBo bizTypeFixBo;

    /**
     * REQ-30180 协议优化弹窗
     */
    @ConfElement(name = "hbloandeal_agreement_conf_better")
    private Map<String, Integer> agreementConfBetterSwitch = Maps.newHashMap();

    /**
     * 协议配置，用以替代pbc_agreement_pop_config,REQ-30180需求上线后，可不再维护pbc_agreement_pop_config
     */
    @ConfElement(name = "hbloandeal_agreement_pop_v2_config")
    private Map<String, PbcAgreementPopBo> agreementConf;

    /**
     * 还款结果页会员资源位展示开关
     */
    @ConfElement(name = "hbloandeal_repay_result_vip_display_config")
    private Integer repayResultVipDisplayConfig = 0;

    /**
     * 还款结果页保险资源位展示开关
     */
    @ConfElement(name = "hbloandeal_repay_result_insurance_display_config")
    private Integer repayResultInsuranceDisplayConfig = 0;

    /**
     * 借款提交强弹多份协议开关
     */
    @ConfElement(name = "hbloandeal_popup_many_agreement_config")
    private Integer popupManyAgreementConfig = 0;

    /**
     * 协议弹窗样式控制
     * popup 底部弹窗、dialog 居中弹窗。如果没有开关字段，默认为 dialog。
     */
    @ConfElement(name = "hbloandeal_agreement_style_config")
    private Map<String, String> agreementStyleConf = Maps.newHashMap();
    /**
     * 24权益hold单配置
     */
    @ConfElement(name = "lendengine_24_equity_conf")
    private EquityHoldConfBo equityHoldConf;

    @ConfElement(name = "lendengine_24_equity_conf_light")
    private Map<String, EquityHoldConfBo> lightEquityHoldConf = Maps.newHashMap();
    /**
     * 24权益支持开关配置
     */
    @ConfElement(name = "hbloandeal_p24_equity_support_config")
    private Integer p24EquitySupportSwitch = 0;

    /**
     * 权益弹窗展示控制配置
     */
    @ConfElement(name = "hbloandeal_p24_equity_conf")
    private EquityPopUpBo equityPopUpConfig;

    /**
     * 轻资产权益支持开关
     */
    @ConfElement(name = "hbloandeal_light_equity_support_config")
    private Integer lightEquitySupportConfig = 0;


    /**
     * 线下对公还款账户信息缓存过期时间 单位小时
     */
    @ConfElement(name = "hbloandeal_offline_account_cache_timeout")
    private Integer offlineAccountCacheTimeout = 12;

    /**
     * 查询资方支持的银行超时时间
     */
    @ConfElement(name = "hbloandeal_query_support_bank_timeout")
    private Integer querySupportBankTimeOut = 200;

    /**
     * 权益购买页组件配置
     */
    @ConfElement(name = "hbloandeal_equity_buy_page_layout_component")
    private EquityBuyPageLayoutComponentBo layoutComponentBo;

    /**
     * 权益购买页配置信息
     */
    @ConfElement(name = "hbloandeal_equity_buy_page_conf")
    private EquityBuyPageConfBo equityBuyPageConfBo;

    /**
     * 权益购买拦截开关
     */
    @ConfElement(name = "hbloandeal_equity_buy_intercept_switch_conf")
    private Integer equityBuyInterceptSwitch;

    /**
     * 渠道拦截配置
     */
    @ConfElement(name = "hbloandeal_channel_intercept_conf")
    private ChannelInterceptConfBo channelInterceptConf;

    /**
     * 通用开关切换配置
     * <p>
     * lend_purpose_qry_switch 查询le借款所在地开关
     * light_repay_amc_show_conf 轻资产amc 展示控制  1 = 其他服务费 其他则默认amc展示
     * ....其他系统开关可扩展
     */
    @ConfElement(name = "hbloandeal_common_switch_conf")
    private Map<String, Integer> commonSwitchConf = new HashMap<>();

    /**
     * 订单查询结果缓存时间
     */
    @ConfElement(name = "hbloandeal_order_query_result_cache_time")
    private Map<String, Integer> cacheOrderTime = Maps.newHashMap();

    /**
     * 首次试算是否勾选权益
     */
    @ConfElement(name = "hbloandeal_first_trialscheme_selected_equity")
    private Integer firstTrialSchemeLowInterest = 0;

    /**
     * 借款耗时优化开关总配置
     */
    @ConfElement(name = "hbloandeal_time_better_switch_conf")
    private Map<String, Boolean> timeBetterConf = Maps.newHashMap();

    /**
     * 0 其他费用显示在提前结清规则中
     * 1 其他费用显示在试算还款分期列表中
     */
    @ConfElement(name = "hbloandeal_other_fee_show_style")
    private Integer otherFeeShowStyle = 0;

    /**
     * 其他服务费展示信息详情
     */
    @ConfElement(name = "hbloandeal_other_fee_details_conf")
    private OtherFeeDetailsBo otherFeeDetailsBo;

    /**
     * 借款流程搭售开关配置
     */
    @ConfElement(name = "hbloandeal_loan_tying_switch_conf")
    private LoanTyingSwitchBo loanTyingSwitch;

    /**
     * trylend结果缓存配置
     */
    @ConfElement(name = "hbloandeal_preload_try_lend_config")
    private PreloadTryLendConfig preloadTryLendConfig;

    /**
     * 试算组件并行化-组件分组配置
     */
    @ConfElement(name = "hbloandeal_trial_scheme_parallel_component_group")
    private List<List<String>> parallelComponentKeyListGroup = Lists.newArrayList();


    /**
     * 重资产借款流程--还款计划展示明细
     */
    @ConfElement(name = "hbloandeal_heavy_repay_plan_details_config")
    private Map<String, HeavyRepayPlanDetailsBo> heavyRepayPlanDetailsConfig;

    /**
     * 重资产借款流程--还款计划费用合并
     */
    @ConfElement(name = "hbloandeal_heavy_repay_plan_fee_merge")
    private Integer heavyRepayPlanFeeMerge = 0;

    /**
     * 轻资产试算异常码分流灰度开关
     */
    @ConfElement(name = "hbloandeal_light_trial_error_gray_conf")
    private Integer lightTrialErrorGrayConf = 0;

    /**
     * 轻资产试算异常分流配置
     */
    @ConfElement(name = "hbloandeal_light_trial_error_routing_config")
    private Map<String, LightTrialErrorRoutingConfig> lightTrialErrorRoutingConfig = new HashMap<>();


    /**
     * 连续借款配置信息
     */
    @ConfElement(name = "hbloandeal_continue_lend_conf")
    private ContinueLendConfBo continueLendConf;

    /**
     * 试算页试算信息半屏弹窗开关
     */
    @ConfElement(name = "hbloandeal_half_screen_page_switch_conf")
    private Map<String, Integer> halfScreenPageSwitch = Maps.newHashMap();

    /**
     * hengine策略配置集合
     */
    @ConfElement(name = "hbloandeal_hengine_strategy_config")
    private Map<String, String> hengineStrategyMap = Maps.newHashMap();

    /**
     * 通用问卷场景配置（REQ-34783）
     * <p>
     * key 为 scene（如 SETTLEMENT），value 为该场景的开关/decisionKey/超时阈值；新增场景在此追加一项。
     */
    @ConfElement(name = "hbloandeal_survey_config")
    private Map<String, SurveySceneConfig> surveyConfig = Maps.newHashMap();

    /**
     * 借款试算数据准备节点获取数据并行化任务超时时间配置 单位：毫秒
     */
    @ConfElement(name = "hbloandeal_data_prepare_parallel_timeout")
    private Integer dataPrepareParallelTimeout = 300;

    /**
     * 试算时切换会员方案
     */
    @ConfElement(name = "hbloandeal_trial_change_vip_scheme")
    private Integer vipMemberCallOnTrialSwitch = 0;

    /**
     * 卡详情页配置
     */
    @ConfElement(name = "hbloandeal_card_details_conf")
    private CardDetailsConfBo cardDetailsConfBo;

    /**
     * redis缓存清理参数
     */
    @ConfElement(name = "hbloandeal_redis_clear_params")
    private RedisClearParamsBo redisClearParamsBo;

    /**
     * 验码后置资方配置
     */
    @ConfElement(name = "fundcore_postposition_asset_conf")
    private List<PostpositionAssetBo> fundcoreVerifyPostpositionAssetConf;

    /**
     * 出让订单还款配置
     */
    @ConfElement(name = "hbloandeal_sold_order_repay_config")
    private SoldOrderRepayConfBo soldOrderRepayConfig = new SoldOrderRepayConfBo();

    /**
     * VIP自动用券扩展配置 REQ-34460
     */
    @ConfElement(name = "hbloandeal_vip_auto_coupon_ext_config")
    private VipAutoCouponExtConfig vipAutoCouponExtConfig;

    /**
     * 首次试算是否走VIP自动用券 REQ-34460
     */
    @ConfElement(name = "hbloandeal_first_trialscheme_vip_auto_coupon")
    private Integer firstTrialSchemeVipAutoCoupon = 0;

    /**
     * REQ-34839 息费明细配置
     * 格式: {"lenderCount":3, "gray":1}
     */
    @ConfElement(name = "hbloandeal_cost_detail_config")
    private CostDetailConfig costDetailConfig;

    /**
     * REQ-34839 极速借款息费明细配置
     * 极速借款场景走此独立配置，与通用配置区分灰度与外露资方数量
     * 格式: {"lenderCount":3, "gray":1}
     */
    @ConfElement(name = "hbloandeal_convenient_cost_detail_config")
    private CostDetailConfig convenientCostDetailConfig;

    /**
     * REQ-35108 分区确认弹窗配置（常规 + 极速共用一份），与一期息费灰度解耦。
     * 含灰度开关与息费明示表 contractType 列表，格式:
     * {"gray":1,"costDetailContractTypes":["综合融资成本明细"]}
     */
    @ConfElement(name = "hbloandeal_cost_detail_separate_config")
    private CostDetailSeparateConfig costDetailSeparateConfig;

    /**
     * 资方H5跳转配置（按资方维度），key=资方编码，value=资方跳转配置 REQ-34771
     *
     * <p>不在 map 中的资方视为不支持H5跳转。
     * 配置示例：{"CITICCFC":{"enabled":true,"callbackUrl":"https://xxx","timeoutMs":2000,"rateCap":"0.24"}}
     */
    @ConfElement(name = "hbloandeal_fund_h5_redirect_bank_config")
    private Map<String, FundH5RedirectBankConf> fundH5RedirectBankConfig;
}


