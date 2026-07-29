package cn.caijiajia.channelcore.difference.skzx.constants.credit;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 授信原因码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Getter
@AllArgsConstructor
public enum CreditReasonCode {

    /**
     * 黑名单
     */
    ICE3299("黑名单"),
    /**
     * 审核不通过
     */
    ICE3298("审核不通过"),
    /**
     * 资料不完善
     */
    ICE3297("资料不完善"),
    /**
     * 系统异常
     */
    ICE3296("系统异常"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
