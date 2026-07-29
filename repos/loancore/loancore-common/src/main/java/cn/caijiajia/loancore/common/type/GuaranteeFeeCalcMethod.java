package cn.caijiajia.loancore.common.type;

/**
 * desc: 担保费收取方式
 *
 * @author 1+7
 * @date 2024/8/2 1:52 PM
 */
public enum GuaranteeFeeCalcMethod {
    /**
     * 固定金额收取
     */
    FIX_AMT,
    /**
     * 按比例收取
     */
    PERCENT,
    /**
     * 按差额收取
     */
    DIFF,

}
