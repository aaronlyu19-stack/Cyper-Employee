package cn.caijiajia.hbloandeal.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.hbloandeal.bo.FreeRepayConfigInfo;
import cn.caijiajia.hbloandeal.bo.RepayMethodConfigInfo;
import cn.caijiajia.hbloandeal.bo.card.AppendAgreementByHLConfig;
import cn.caijiajia.hbloandeal.bo.card.CardNoTrailConfig;
import cn.caijiajia.hbloandeal.bo.card.CardOptimizeConfig;
import cn.caijiajia.hbloandeal.common.bo.OtherLendAreaConfig;
import cn.caijiajia.hbloandeal.bo.configs.MultiAgreementConfig;
import cn.caijiajia.hbloandeal.bo.earlysettle.EarlySettleRuleConfig;
import cn.caijiajia.hbloandeal.common.bo.SupportBankBo;
import com.google.common.collect.Lists;
import lombok.Getter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * @author: gyk
 * @describle: 试算相关配置
 */
@AppConf
@Getter
public class LendSchemeConfigs {

    /**
     * 支持储蓄卡银行信息
     */
    @ConfElement(name = "hbloandeal_debit_support_banks")
    private List<SupportBankBo> supportBanks = Lists.newArrayList();

    /**
     * 试算页卡列表优化
     */
    @ConfElement(name = "hbloandeal_card_list_optimize")
    private CardOptimizeConfig cardListOptimize;

    /**
     * 试算页卡列表优化
     */
    @ConfElement(name = "hbloandeal_exchange_card_no_trail")
    private CardNoTrailConfig cardNoTrailConfig;


    /**
     * 借款竞品对齐总灰度
     */
    @ConfElement(name = "hbloandeal_lend_competing_products_gray_config")
    private Integer lendAlignmentCompetingProductsGray = 0;

    /**
     * 息费明细多资方展示方式切换开关（REQ-35008 重资产借款权益模式利率展示改造）
     * 0-多资方统一展示（默认）；1-多资方按各资方实际价格分别展示。
     * 同时门控：功能一（试算 scheme 勾选权益是否抑制 hasUsedEquity）与功能二（息费明示多资方展示方式）。
     */
    @ConfElement(name = "hbloandeal_lend_feedetail_multi_asset_show_config")
    private Integer feeDetailMultiAssetShowConfig = 0;

    /**
     * 组件化借款整合区信息配置
     */
    @ConfElement(name = "hbloandeal_other_lend_area_info_config")
    private Map<String, OtherLendAreaConfig> otherLendAreaInfo;

    /**
     * 借款竞品对齐-借多久新样式灰度
     */
    @ConfElement(name = "hbloandeal_lend_competing_stage_gray_config")
    private Integer lendAlignmentCompetingStageGray = 0;

    /**
    * 多协议场景优化相关配置
     */
    @ConfElement(name = "hbloandeal_multi_agreement_config")
    private MultiAgreementConfig multiAgreementConfig;

    /**
     * 不by资方 by轻重配置追加协议
     */
    @ConfElement(name = "hbloandeal_no_by_asset_append_agreement_config")
    private AppendAgreementByHLConfig appendAgreementByAccountType;

    /**
     * 提前结清规则按钮
     */
    @ConfElement(name = "hbloandeal_early_settlement_rule")
    private EarlySettleRuleConfig earlySettleRuleConfig;

    /**
     * 中禾信和资方协议先后顺序配置 打开则中合信协议在前
     */
    @ConfElement(name = "hbloandeal_zhx_agreement_sort_config")
    private Map<String, Boolean> zhxAgreementSortConfig = new HashMap<String, Boolean>() {
        {
            put("zhxSortSwitch", Boolean.FALSE);
        }
    };

    /**
     * 【借款要素】随借随还展示优化灰度
     */
    @ConfElement(name = "hbloandeal_repay_method_upgrade_gray_config")
    private Integer repayMethodUpgradeGray = 0;

    /**
     * 【借款要素】随借随还优化配置
     */
    @ConfElement(name = "hbloandeal_lend_any_repay_config_info")
    private Map<String, RepayMethodConfigInfo> lendAnyRepayConfigInfo;

    /**
     * 【5.0】组件并行化灰度配置
     */
    @ConfElement(name = "hbloandeal_lend_parallel_gray_config")
    private Integer lendParallelGrayConfig = 0;
}
