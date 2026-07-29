package cn.caijiajia.fundcore.enums.clearing;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清业务流程节点
 **/
public enum ClearingBizType {

    /**
     * 放款成功
     */
    LEND_SUCCESS,
    /**
     * 还款成功
     */
    REPAY_SUCCESS,

    /**
     * 还款计划变更
     */
    REPAY_PLAN_CHANGE,

    /**
     * SPARKING 计算的还款计划
     */
    SPARKLING_REPAY_PLAN,

    /**
     * 还款对账
     */
    REPAY_RECON,

    /**
     * 退汇
     */
    RE_EXCHANGE,
    /**
     * 资方退单
     */
    RE_FUND,

    /**
     * 还款成分变更
     */
    UPDATE_PLAN_2_FUND,
    ;
}
