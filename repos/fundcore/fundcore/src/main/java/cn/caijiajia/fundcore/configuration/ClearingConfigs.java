package cn.caijiajia.fundcore.configuration;


import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author MJC
 * @create 2021/9/17
 * @desc 二清配置
 **/
@Getter
@AppConf
public class ClearingConfigs {


    /**
     * 二清 支持的资方
     */
    @ConfElement(name = "fundcore_clearing_bank")
    private List<String> clearingBank = new ArrayList<>(0);


    /**
     * 二清 对账时 不支持覆盖应还的资方
     */
    @ConfElement(name = "fundcore_clearing_recon_not_fill_due_banks")
    private List<String> reconNotFillDueBanks = new ArrayList<>();

    /**
     * 二清 资方的还款计划进行过缩期处理的资方  对应的资金包配置，资方不缩期也可以支持
     */
    @ConfElement(name = "fundcore_clearing_compress_plan_bank")
    private List<String> compressStageFetchRepayPlanBank = new ArrayList<>();

    /**
     * 二清 无需处理缩期金额的资方
     */
    @ConfElement(name = "fundcore_clearing_not_need_shrink_bank")
    private List<String> notNeedShrinkBanks = new ArrayList<>();

    /**
     * 二清 支持接口结算
     */
    @ConfElement(name = "fundcore_clearing_interface_settlement_assetids")
    private List<String> supportInterfaceSettlementAssetIds = new ArrayList<>();

    @ConfElement(name = "fundcore_get_fx_file_bucket")
    private String getFxFileBucket;

    @ConfElement(name = "fundcore_support_settlement_msg_banks")
    private List<String>  supportSettlementMsgBanks = new ArrayList<>();

    @ConfElement(name = "fundcore_fund_sub_account_banks")
    private List<String>  fundSubAccountBanks = new ArrayList<>();

    @ConfElement(name = "fundcore_file_sync_due_component_banks")
    private List<String>  fileSyncDueComponentBanks = new ArrayList<>();

    @ConfElement(name = "fundcore_fix_stage_orders_config")
    private Map<String, List<Map<String, Object>>> fixRepairStageOrders;


    /**
     * 二清 资方的还款计划进行过缩期处理的资方  对应的资金包配置，资方不缩期也可以支持
     */
    @ConfElement(name = "fundcore_clearing_standard_benefit_banks")
    private List<String> standardBenefitBanks = new ArrayList<>();


}
