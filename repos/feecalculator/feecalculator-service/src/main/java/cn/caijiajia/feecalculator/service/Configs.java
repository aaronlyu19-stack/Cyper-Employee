package cn.caijiajia.feecalculator.service;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.feecalculator.common.bo.config.*;
import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.feecalculator.common.v2.bo.RefundConfig;
import cn.caijiajia.feecalculator.domain.bo.configs.BankExtraConfigs;
import cn.caijiajia.feecalculator.domain.bo.repay.BankIncomeTrialConfig;
import cn.caijiajia.feecalculator.service.adjust.order.PlanAdjustComponentOrderV1;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.google.common.collect.Maps;
import lombok.Getter;
import org.assertj.core.util.Lists;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @desc：
 * @date：2019-07-08 19:13
 * @author：lujie
 */
@Getter
@AppConf
public class Configs {

    /**
     * 放款配置
     */
    @ConfElement(name = ConfigContextConts.LEND_RULE_CONFIG)
    private Map<String, LendRule> fundsLendRule = new HashMap<>();


    /**
     * 按照资方进行还款试算配置
     */
    @ConfElement(name = "repay_trial_config_group_by_bank")
    public Map<String, Map<String, String>> repayTrialConfigGroupByBank =
            new HashMap<String, Map<String, String>>() {
                {
                    put(BankEnum.BOSC_V2.name(), new HashMap<String, String>() {
                        {
                            put(Constants.CONFIG_KEY_IS_FEE_RECALC_WHEN_EARLY_REPAY, Constants.TRUE);
                            put(Constants.CONFIG_KEY_IS_EARLY_SETTLE_FEE_RECALC_WHEN_EARLY_REPAY, Constants.TRUE);
                            put(Constants.CONFIG_KEY_IS_REDUCE_FOR_CUSTOMER_WHEN_EARLY_REPAY, Constants.TRUE);
                            put(Constants.CONFIG_KEY_EARLY_SETTLE_FEE_RATIO_WHEN_EARLY_REPAY, "0.06");
                        }
                    });
                    put("HAIER_V1", new HashMap<String, String>() {
                        {
                            put(Constants.CONFIG_KEY_IS_FEE_RECALC_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_IS_EARLY_SETTLE_FEE_RECALC_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_IS_REDUCE_FOR_CUSTOMER_WHEN_EARLY_REPAY, Constants.TRUE);
                            put(Constants.CONFIG_KEY_EARLY_SETTLE_FEE_RATIO_WHEN_EARLY_REPAY, "0.00");
                        }
                    });
                    put("HAIER_V2", new HashMap<String, String>() {
                        {
                            put(Constants.CONFIG_KEY_IS_FEE_RECALC_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_IS_EARLY_SETTLE_FEE_RECALC_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_IS_REDUCE_FOR_CUSTOMER_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_EARLY_SETTLE_FEE_RATIO_WHEN_EARLY_REPAY, "0.00");
                        }
                    });
                    put("HAIER_V3", new HashMap<String, String>() {
                        {
                            put(Constants.CONFIG_KEY_IS_FEE_RECALC_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_IS_EARLY_SETTLE_FEE_RECALC_WHEN_EARLY_REPAY, Constants.FALSE);
                            put(Constants.CONFIG_KEY_IS_REDUCE_FOR_CUSTOMER_WHEN_EARLY_REPAY, Constants.TRUE);
                            put(Constants.CONFIG_KEY_EARLY_SETTLE_FEE_RATIO_WHEN_EARLY_REPAY, "0.00");
                        }
                    });
                }
            };

    /**
     * 调用资金配置中心获取提前结清规则
     */
    @ConfElement(name = ConfigContextConts.ACCOUNTING_PROCESS_CONFIG)
    private Map<String, AccountingProcess> accountingProcess;
    /**
     * 提前结清需调资方试算的资方
     */
    @ConfElement(name = "early_settle_trial_Bank_config")
    private List<String> earlySettleFundCoreTrialBank = Lists.newArrayList("HAIER", "XWYH", "BOBCFC", "MSXFCFC");

    @ConfElement(name = "feecalculator_lpr")
    private BigDecimal lpr;

    @ConfElement(name = "feecalculator_gray_calc_version")
    private Map<String, Map<String, List<String>>> trayCalcVersion = Maps.newHashMap();

    @ConfElement(name = "feecalculator_bizFlow_config")
    private Map<String, BizFlowConfig> bizFlowConfigs = new HashMap() {
        {
            put("repaymentTrial", BizFlowConfig.builder().bizKey("fc-repaymentTrial").build());
            put("repayIncomeTrial", BizFlowConfig.builder().bizKey("fc-repayIncomeTrial").build());
        }
    };

    /**
     * 资方入账试算资方配置
     */
    @ConfElement(name = "feecalculator_bankIncomeTrial_config")
    private Map<String, BankIncomeTrialConfig> bankIncomeTrialConfigs = Maps.newHashMap();

    /**
     * 直销模式提前结清手续率档位规则
     */
    @ConfElement(name = "feecalculator_principalEarlySettle_config")
    private PrincipalEarlySettleConfig principalEarlySettleConfig;

    @ConfElement(name = "feecalculator_extraDeal_bank_config")
    private Map<String, BankExtraConfigs> extraDealByBank;

    /**
     * 还款V3BizFlow流程灰度
     */
    @ConfElement(name = "feecalculator_repayBizFlowGary_config")
    private RepayBizFlowGrayConfig repayBizFlowGrayConfig;

    @ConfElement(name = "feecalculator_log_monitor_config")
    private LogMonitorConfigBo logMonitorConfig;

    /**
     * 还款试算切sparkling账单制配置
     */
    @ConfElement(name = "feecalculator_repay_bill_sparkling_gary_config")
    private RepayBizFlowGrayConfig repayBillSparklingGrayConfig;

    @ConfElement(name = "feecalculator_lend_bizflow_config")
    private LendBizFlowGrayConfig lendBizFlowGrayConfig;

    @ConfElement(name = "feecalculator_ignore_fund_trial_order")
    private List<String> ignoreFundTrial = Lists.newArrayList();

    /**
     * 客账入账相关配置
     */
    @ConfElement(name = "feecalculator_customer_income_config")
    public CustomerIncomeConfig incomeConfig = new CustomerIncomeConfig();

    /**
     * 算费日志配置。
     */
    @ConfElement(name = "feecalculator_log_flag")
    private LogFlag logFlag = new LogFlag();

    /**
     * 还款回灌资方列表
     */
    @ConfElement(name = "feecalculator_repayRechargeBank_config")
    private List<String> repayRechargeBanksConfig = new ArrayList<>();

    @ConfElement(name =  "feecalculator_default_annual_fee_rate")
    private BigDecimal defaultAnnualFeeRate;

    /**
     * sparkling配置校验开关
     */
    @ConfElement(name = "feecalculator_sparkling_validate_switch")
    private SparklingConfigs sparklingConfigs = new SparklingConfigs();

    @ConfElement(name = "feecalculator_refund_config_by_product")
    private Map<String, RefundConfig> refundConfigByProductMap;

    /**
     * 资方试算、入账 相关配置
     */
    @ConfElement(name = "feecalculator_fund_recharge_gray_config")
    private FundRechargeGrayConfig fundRechargeGrayConfig;

    /**
     * 可调账成分以及顺序.
     */
    @ConfElement(name = "feecalculator_adjust_component_order")
    private List<PlanAdjustComponentOrderV1> adjustComponentOrders = Lists.newArrayList(
        new PlanAdjustComponentOrderV1(ComponentsEnum.LATE_FEE,1),
        new PlanAdjustComponentOrderV1(ComponentsEnum.INTEREST,2),
        new PlanAdjustComponentOrderV1(ComponentsEnum.EARLY_SETTLE_FEE,3),
        new PlanAdjustComponentOrderV1(ComponentsEnum.WARRANTY_FEE,4),
        new PlanAdjustComponentOrderV1(ComponentsEnum.FEE,5)
    );

    /**
     * 账期制提前还当期灰度配置（repayengine配置）
     */
    @ConfElement(name = "dcp_early_repay_curr_plan_gary_uid_conf")
    private List<String> dcpEarlyRepayCurrPlanGrayUidConf = Lists.newArrayList();

    /**
     * 订单制提前还当期灰度配置,BY资金包+uid前缀
     */
    @ConfElement(name = "feecalculator_order_early_repay_gray_asset_id")
    private Map<String, List<String>> orderEarlyRepayGrayByAssetId = Maps.newHashMap();

    /**
     * tac直销依赖离线标签配置
     */
    @ConfElement(name = "feecalculator_tac_early_settle_config")
    private TacEarlySettleConfig tacEarlySettleConfig = new TacEarlySettleConfig();

    /**
     * 还款回灌类资方配置 - 代替feecalculator_repayRechargeBank_config
     */
    @ConfElement(name = "feecalculator_repay_trial_recharge_bank_config")
    private List<RepayTrialRechargeBank> repayTrialRechargeBankConfig = new ArrayList<>();

    /**
     * byOrder/bybill 还款金额处理开关
     */
    @ConfElement(name = "feecalculator_repay_trial_order_amount_config")
    private Boolean repayTrialByOrderAmountSwitch = false;

    /**
     * 资金车间读取灰度配置
     */
    @ConfElement(name = "feecalculator_fund_rate_gray_config")
    private FundRateGrayConfigBo fundRateGrayConfig;

    /**
     * bizflow1.5版本升级
     */
    @ConfElement(name = "feecalculator_bizflow_version_up_gray_config")
    private List<BizFlowVersionUpGrayConfigBo> versionUpGrayConfigBo = new ArrayList<>();

    @ConfElement(name = "loancore_common_gray_configs")
    private Map<String, CommonGrayConfig> commonGrayConfigMap = Maps.newHashMap();

}
