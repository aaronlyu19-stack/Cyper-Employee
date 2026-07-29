package cn.sunline.cls.base.facility.util;

import java.util.HashMap;
import java.util.Map;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundconfig.common.constant.ConfigContextConts;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.CalfeeConfigV2;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.accountregulation.AccountRegulation;
import cn.sunline.cls.base.facility.bo.UserStatusSendConfig;
import lombok.Getter;

/**
 * 获取资金配置中心参数工具类
 *
 */
@AppConf
@Getter
public class FundProxyUtils {

    /*<!--------------------- 资金配置中心配置项 ---------------------->*/

    /**
     * 资金方算费配置信息V2
     */
    @ConfElement(name = ConfigContextConts.CALFEE_CONFIG_CONFIG_V2)
    private Map<String, CalfeeConfigV2> calFeeConfigV2Map = new HashMap<>();

    /**
     * 放款配置
     */
    @ConfElement(name = ConfigContextConts.LEND_RULE_CONFIG)
    private Map<String, LendRule> fundsLendRule = new HashMap<>();

    /**
     * 还款规则
     */
    @ConfElement(name = ConfigContextConts.REPAY_RULE_CONFIG)
    private Map<String, RepayRule> repayRule = new HashMap<>();

    /**
     * 账务配置
     */
    @ConfElement(name = ConfigContextConts.ACCOUNTING_PROCESS_CONFIG)
    private Map<String, AccountingProcess> accountingProcess = new HashMap<>();

    /**
     * 调账规则明细
     */
    @ConfElement(name = ConfigContextConts.ACCOUNT_REGULATION_CONFIG)
    private Map<String, AccountRegulation> accountRegulations = new HashMap<>();
    
    /*<----------------------- 资金配置中心配置项 ---------------------->*/

	public Map<String, CalfeeConfigV2> getCalFeeConfigV2Map() {
		return calFeeConfigV2Map;
	}


	@ConfElement(name = "loancore_exceed_send_config")
	private UserStatusSendConfig loanCoreExceedSend;

	public void setCalFeeConfigV2Map(Map<String, CalfeeConfigV2> calFeeConfigV2Map) {
		this.calFeeConfigV2Map = calFeeConfigV2Map;
	}

	public Map<String, LendRule> getFundsLendRule() {
		return fundsLendRule;
	}

	public void setFundsLendRule(Map<String, LendRule> fundsLendRule) {
		this.fundsLendRule = fundsLendRule;
	}

	public Map<String, RepayRule> getRepayRule() {
		return repayRule;
	}

	public void setRepayRule(Map<String, RepayRule> repayRule) {
		this.repayRule = repayRule;
	}

	public Map<String, AccountingProcess> getAccountingProcess() {
		return accountingProcess;
	}

	public void setAccountingProcess(Map<String, AccountingProcess> accountingProcess) {
		this.accountingProcess = accountingProcess;
	}

	public Map<String, AccountRegulation> getAccountRegulations() {
		return accountRegulations;
	}

	public void setAccountRegulations(Map<String, AccountRegulation> accountRegulations) {
		this.accountRegulations = accountRegulations;
	}

	public UserStatusSendConfig getLoanCoreExceedSend() {
		return loanCoreExceedSend;
	}

	public void setLoanCoreExceedSend(UserStatusSendConfig loanCoreExceedSend) {
		this.loanCoreExceedSend = loanCoreExceedSend;
	}
}
