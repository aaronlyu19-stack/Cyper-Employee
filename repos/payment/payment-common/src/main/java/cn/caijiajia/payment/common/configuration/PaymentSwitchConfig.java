package cn.caijiajia.payment.common.configuration;

import cn.caijiajia.switchs.starter.annotation.SwitchConf;
import cn.caijiajia.switchs.starter.annotation.SwitchElement;
import lombok.Getter;

@SwitchConf
@Getter
public class PaymentSwitchConfig {

    /**
     * bpm 流程开关,为 true 时应用 bpm 开关走bpm 流程
     * 为 false 时，不走 bpm 流程直接修改入库
     */
    @SwitchElement(name = "payment_bpm_switch")
    private Boolean bpmSwitch = false;

    /**
     * 账户交易明细导入规则编辑 bpm 流程开关
     * true 走bpm 流程
     * false 不走 bpm 流程直接修改入库
     */
    @SwitchElement(name = "payment_account_trans_import_rule_bpm_switch")
    private Boolean accountTransImportRuleBpmSwitch = false;

}
