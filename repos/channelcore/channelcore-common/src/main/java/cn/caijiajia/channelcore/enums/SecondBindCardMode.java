package cn.caijiajia.channelcore.enums;

/**
 * <pre>
 * 二次绑卡模式
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/10/16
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
}
