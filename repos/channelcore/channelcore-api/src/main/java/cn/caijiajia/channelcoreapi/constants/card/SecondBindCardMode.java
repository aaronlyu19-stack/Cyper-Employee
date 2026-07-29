package cn.caijiajia.channelcoreapi.constants.card;

/**
 * 二次绑卡模式
 *
 * @author: wuqingwu
 * @create: 2025/02/17 18:15
 */
public enum SecondBindCardMode {
    /**
     * 简易模式
     * 仅需要判断卡是否绑定资金包任一支付通道即可,否则需要二次绑定
     */
    SIMPLE,
    /**
     * 完整模式
     * 只要卡没绑定资金包,即需要二次绑定
     */
    COMPLETE;

    public static SecondBindCardMode getByName(String name) {
        for (SecondBindCardMode secondBindCardMode : SecondBindCardMode.values()) {
            if (secondBindCardMode.name().equals(name)) {
                return secondBindCardMode;
            }
        }
        return null;
    }
}
