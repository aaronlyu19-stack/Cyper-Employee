package cn.sunline.feignclient.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * term余额成分枚举
 *
 * @author wangtaotao
 * @date 2020/4/20
 */
@AllArgsConstructor
@Getter
public enum BnpTypeEnum {

    /**
     * 本金
     */
    PRINCIPAL("PRINCIPAL", "本金"),
    /**
     * 利息
     */
    INTEREST("INTEREST", "利息"),
    /**
     * 逾期利息
     */
    INTEREST_DELAY("INTEREST_DELAY", "逾期利息"),
    /**
     * 罚息
     */
    PENALTY("PENALTY", "罚息"),
    /**
     * 挪用罚息
     */
    PENALTY_PURPOSE("PENALTY_PURPOSE", "挪用罚息"),
    /**
     * 复利
     */
    COMPOUND("COMPOUND", "复利"),
    /**
     * 罚金
     */
    MULCT_FEE("MULCT_FEE", "罚金"),
    /**
     * 滞纳金
     */
    LATE_FEE("LATE_FEE", "滞纳金"),
    /**
     * 手续费
     */
    TXN_FEE("TXN_FEE", "手续费"),
    /**
     * 提前结清手续费
     */
    ADV_SETTLE_FEE("ADV_SETTLE_FEE", "提前结清手续费"),
    /**
     * 担保费
     */
    GUARANTEE_FEE("GUARANTEE_FEE", "担保费"),
    /**
     * 资产管理咨询费
     */
    AMC_FEE("AMC_FEE", "资产管理咨询费"),

    ;

    private String bnpType;

    private String bnpName;
}
