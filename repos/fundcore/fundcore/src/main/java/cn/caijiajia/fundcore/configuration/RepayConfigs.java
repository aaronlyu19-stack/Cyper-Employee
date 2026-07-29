package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 还款配置信息
 *
 * @Author wangjingyuan
 * @Date 2019-06-04 10:47
 * @Version 1.0
 **/
@Getter
@AppConf
public class RepayConfigs {

    /**
     * 还款流程BsKey配置
     */
    @ConfElement(name = "fundcore_repay_biz_key")
    private Map<String, String> repayBizkey;

    /**
     * 还款前置检查项
     */
    @ConfElement(name = "fundcore_pre_repay_check_config")
    private Map<String, List<String>> preRepayCheckConfig;

    /**
     * 提前结清是否差额扣款
     */
    @ConfElement(name = "fundcore_split_warranty_fee")
    private List<String> splitForWarrantyFee;

    /**
     * 是否拆分还款，未配置默认false
     */
    @ConfElement(name = "fundcore_repay_can_split")
    private List<String> canSplit;

    @ConfElement(name = "fundcore_repay_channel_config_v2")
    private Map<String, Map<String, String>> repayChannelConfigV2;

    @ConfElement(name = "fundcore_repay_card_limit")
    private Map<String, List<String>> repayCardLimit;

    /**
     * 用于补订单，核心订单号映射资金原始订单号
     */
    @ConfElement(name = "fundcore_loan_order_mapping")
    private Map<String, Map<String, String>> loanOrderMapping = Maps.newHashMap();

    /**
     * 回购日期
     */
    @ConfElement(name = "fundcore_buyback_period_config")
    private Map<String, Integer> buyBackPeriod = new HashMap<>();

    /**
     * 同步资方还款计划
     */
    @ConfElement(name = "fundcore_sync_repay_plan_bsKey")
    private Map<String, String> syncPlanBsKey = new HashMap<>();

    /**
     * 试算配置启用通用开关
     */
    @ConfElement(name = "fundcore_comm_repay_trial_open")
    private Boolean repayTrialOpen = true;

    /**
     * 是否使用标准化通用入账接口的资方
     */
    @ConfElement(name = "fundcore_standard_comm_income_notify_banks")
    private List<String> standardCommIncomeNotifyBanks = new ArrayList<>();

    @ConfElement(name = "fundcore_standard_comm_deduct_notify_banks")
    private List<String> standardBatchDeductNotifyBanks = new ArrayList<>();


    @ConfElement(name = "fundcore_standard_gray_income_notify_banks")
    private Map<String, List<String>> grayIncomeNotifyBanks = new HashMap<>();
}
