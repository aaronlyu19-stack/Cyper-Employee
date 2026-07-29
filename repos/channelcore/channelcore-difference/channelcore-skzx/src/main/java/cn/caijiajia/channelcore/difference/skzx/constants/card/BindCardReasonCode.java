package cn.caijiajia.channelcore.difference.skzx.constants.card;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 绑卡原因码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Getter
@AllArgsConstructor
public enum BindCardReasonCode {

    /**
     * 系统异常
     */
    ICE3719("系统异常"),
    /**
     * 已鉴权
     */
    ICE3718("已鉴权"),
    /**
     * 其他失败(具体原因)
     */
    ICE3717("其他失败(具体原因)"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
