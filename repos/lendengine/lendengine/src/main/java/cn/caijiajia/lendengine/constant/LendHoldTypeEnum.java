package cn.caijiajia.lendengine.constant;

/**
 * hold帐类型
 */
public enum LendHoldTypeEnum {

    /**
     * by 资方hold订单
     */
    PUSH_ORDER,

    /**
     * 重建订单hold
     */
    POLLING,

    /**
     * hold所有订单
     */
    ALL_ORDER

}
