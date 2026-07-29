package cn.caijiajia.channelcore.difference.skzx.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 授信结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Getter
@AllArgsConstructor
public enum CreditResult {
    /**
     * 授信成功
     */
    S("授信成功"),
    /**
     * 申请失败
     */
    F("申请失败"),
    /**
     * 授信拒绝
     */
    R("授信拒绝"),
    /**
     * 处理中
     */
    P("处理中"),
    /**
     * 取消
     */
    C("取消"),
    /**
     * 该申请号不存在(掉单)
     */
    U("该申请号不存在(掉单)"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
