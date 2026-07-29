package cn.caijiajia.lendengine.constant;

/**
 * @author : wangtingting
 * @version V1.0
 * @Project: lendengine-parent
 * @Package cn.caijiajia.lendengine.constant
 * @Description: 异常订单处理类型
 * @date Date : 2018年07月12日 下午5:01
 */
public enum BlockHandleType {
    UNHANDLED,
    ASSET_BANK_FAILED,
    BIZ_ORDER_FAILED,
    AUTOHANDLED;

    public static boolean isBizOrderFailed(String value) {
        return BIZ_ORDER_FAILED.name().equals(value);
    }

    public static boolean isUnHandled(String value) {
        return UNHANDLED.name().equals(value);
    }
}
