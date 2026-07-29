package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
@AppConf
public class FundConfigs {
    /**
     * 配置中心-放款配置
     */
    @ConfElement(name = "LendRule")
    private Map<String, LendRule> lendRule;
    /**
     * 配置中心-还款配置
     */
    @ConfElement(name = "RepayRule")
    private Map<String, RepayRule> repayRule;

    /**
     * 配置中心-账务配置
     */
    @ConfElement(name = "AccountingProcess")
    private Map<String,AccountingProcess> accountingProces;

    /**
     * 配置中心-资方信息配置 bankcode - assetId
     */
    @ConfElement(name = "FundsPartner")
    private Map<String, FundsPartner> fundsPartnerMap = new HashMap<>();

    /**
     * 新算费配置
     * key:bank-assetId
     */
    @ConfElement(name = ConfigContextConts.CALFEE_CONFIG_CONFIG_V3)
    private Map<String, CalfeeConfigV2> calfeeConfigV2Map = new HashMap<>();;
}
