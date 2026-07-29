package cn.caijiajia.loancore.common.type;


/**
 * 回灌类型
 *
 * @author wangtaotao
 */
public enum TermRechargeType {

    /**
     * 无回灌
     */
    NONE,
    /**
     * 本息回灌
     */
    PRINCIPAL_INTEREST,
    /**
     * 全回灌
     */
    ALL,
    ;


    public static Indicator isPrincipalInterestRecharge(TermRechargeType rechargeType) {
        return (PRINCIPAL_INTEREST.equals(rechargeType) || ALL.equals(rechargeType)) ? Indicator.Y : Indicator.N;
    }

    public static Indicator isGuaranteeRecharge(TermRechargeType rechargeType) {
        return ALL.equals(rechargeType) ? Indicator.Y : Indicator.N;
    }
}
