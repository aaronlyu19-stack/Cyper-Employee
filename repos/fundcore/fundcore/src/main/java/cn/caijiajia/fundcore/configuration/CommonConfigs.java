package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundcore.bo.cert.CertFlowConfigBo;
import cn.caijiajia.fundcore.bo.cert.config.CertConfigBo;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.Getter;

/**
 * @author MJC
 * @create 2021/8/2
 * @desc 通用配置, 一些杂乱或者临时配置
 **/
@Getter
@AppConf
public class CommonConfigs {

    @ConfElement(name = "fundcore_tmp_loan_warranty_fee")
    private Map<String, String> tmpLoanWarrantyFee = new HashMap<>();


    /**
     * 轻资产 提额/降息 start
     */
    @ConfElement(name = "fundcore_light_asset_rate_interval_day")
    private Integer lightAssetRateIntervalDay;

    @ConfElement(name = "fundcore_light_asset_limit_interval_day")
    private Integer lightAssetLimitIntervalDay;

    @ConfElement(name = "fundcore_light_asset_credit_log_support")
    private List<String> lightAssetCreditLogSupportList = new ArrayList<>();

    @ConfElement(name = "fundcore_light_asset_last_rate")
    private String lightAssetLastRate;

    /**
     * 轻资产 提额/降息 end
     */

    @ConfElement(name = "fundcore_credit_info_support_fund")
    private List<String> creditInfoSupportFund = new ArrayList<>();

    @ConfElement(name = "fundcore_not_drop_account_change_log")
    private List<String> notDropAccountChangeLog = new ArrayList<>();
    /**
     * 订单扩展信息落库支持的资方
     */
    @ConfElement(name = "fundcore_order_extend_support")
    private List<String> orderExtendSupport = new ArrayList<>();
    /**
     * 重资产可用额度刷新支持的资方
     */
    @ConfElement(name = "fundcore_credit_limit_refresh_support")
    private List<String> creditLimitRefreshSupport = new ArrayList<>();
    /**
     * 轻资产账户信息获取支持的资方
     */
    @ConfElement(name = "fundcore_accountInfo_SupportFund")
    private List<String> accountInfoSupportFund = new ArrayList<>();
    /**
     * 重资产客户调额调价配置
     */
    @ConfElement(name = "fundcore_credit_limit_adjust_config")
    private Map<String, Integer> creditLimitAdjustConfig = new HashMap();

    /**
     * 资方重新推送响应吗
     */
    @ConfElement(name = "fundcore_adjust_limit_repush_code")
    private Map<String, List<String>> adjustLimitRePushCode = Maps.newHashMap();

    @ConfElement(name = "fundcore_adjust_limit_time_wait")
    private Integer adjustLimitTimeWait = 2;
    /**
     * 中信assertId配置对客利率
     */
    @ConfElement(name = "fundcore_assetid_fee_rate_config")
    private Map<String, JSONObject> assetIdFeeRateConfig = new HashMap();

    /**
     * 异步业务流
     */
    @ConfElement(name = "sync_biz_flow_biz_key_config")
    private Map<String, String> syncBizFlowKeyConfig = new HashMap<>();

    /**
     * 上送还款计划的资方
     */
    @ConfElement(name = "send_repay_plan_to_fund")
    private List<String> sendRepayPlanToFundBankList = new ArrayList<>();

    /**
     * 人工扣款调整prerepay接口
     **/
    @ConfElement(name = "fundcore_prerepay_adjust_supportfund")
    private List<String> prerepayAdjustSupportFund = new ArrayList<>();

    /**
     * 协议s3地址配置
     **/
    @ConfElement(name = "fundcore_contract_s3_path_config")
    private Map<String, List<Map<String, String>>> contractS3PathConfig = new HashMap<>();
    /**
     * 协议回灌流程BsKey配置
     */
    @ConfElement(name = "fundcore_recharge_bsKey_config")
    private Map<String, String> contractRechargeBsKey = new HashMap<>();

    /**
     * 资方对应的回购天数
     */
    @ConfElement(name = "fundcore_fund_to_buy_back_day")
    private Map<String, Integer> fund2BuyBackDay = new HashMap<>();

    @ConfElement(name = "fundcore_confirm_card_not_fill_msg_banks")
    private List<String> confirmCardNotFillMsgBanks = new ArrayList<>();


    @ConfElement(name = "fundcore_support_trust_end_banks")
    private List<String> supportTrustEndBanks = new ArrayList<>();

    /**
     * 授信成功放款失败也拉取回灌协议的资方
     */
    @ConfElement(name = "fundcore_credit_contract_recharge")
    private List<String> creditContratcRecharge = new ArrayList<>();
    /**
     * 担保费开关-后续下线，默认不配置
     **/
    @ConfElement(name = "fundcore_warranty_fee_config")
    private List<String> warrantyFeeConfig = new ArrayList<>();

    /**
     * 还款提前结清容许最小期数配置
     */
    @ConfElement(name = "fundcore_repay_min_stage_no_config")
    private Map<String, Integer> repayMinStageNo = new HashMap();

    /**
     * 统一取数流程中，需要针对输入项做特殊取值逻辑的魔方输入项
     */
    @ConfElement(name = "fundcore_obtain_special_scene_magic_key")
    private Map<String, List<String>> obtainSpecialSceneAndMagicKey = new HashMap<>();

    @ConfElement(name = "fundcore_settle_cert_day_list")
    private Map<String, List<Integer>> fundcoreSettleCertDayList = new HashMap<>();
    @ConfElement(name = "fundcore_settle_filegw_trans_banks")
    private List<String> fundcoreSettleFileGwTransBanks = new ArrayList<>();
    @ConfElement(name = "fundcore_skip_idcard_change_query_banks")
    private List<String> fundCoreSkipIdCardChangeQueryBanks = new ArrayList<>();
    /**
     * 老资方协议迁移取数配置
     */
    @ConfElement(name = "fundcore_contract_param_generate_config")
    private Map<String, List<SparklingStrategyOutBo.FileGenerateConfig>> fundcoreContractParamGenerateConfig = new HashMap<>();

    @ConfElement(name = "fundcore_fund_repay_not_change_fund_status")
    private List<String> fundRepayNotChangeFundStatus = new ArrayList<>();

    @ConfElement(name = "fundcore_pay_sign_infos")
    private Map<String, Map<String, List<String>>> paySignInfosList = new HashMap<>();

    @ConfElement(name = "fundcore_gray_feature_api")
    private Map<String, Map<String, List<String>>> grayFeatureApiMap = new HashMap<>();

    /**
     * 用于存储凭证相关的配置， 资方-凭证类型-配置 与 fundwall 共享配置
     * {
     *     "bank":{
     *         "certType":{}
     *     }
     * }
     */
    @ConfElement(name = "fundcore_stand_bank_cert_config")
    private Map<String, Map<String, CertConfigBo>> fund2CertType2ConfigMap = new HashMap<>();

    @ConfElement(name = "fundcore_stand_cert_flow_config")
    private CertFlowConfigBo certFlowConfigBo = new CertFlowConfigBo();

    /**
     * 需要计算应计利息的资方列表
     */
    @ConfElement(name = "fundcore_interest_accrual_support_funds")
    private List<String> interestAccrualSupportFunds = new ArrayList<>();

}
