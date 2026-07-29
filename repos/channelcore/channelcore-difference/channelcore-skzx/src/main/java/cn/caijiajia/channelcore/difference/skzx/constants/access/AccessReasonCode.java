package cn.caijiajia.channelcore.difference.skzx.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库原因码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/13
 */
@Getter
@AllArgsConstructor
public enum AccessReasonCode {

    // ===  可申请 ===
    /**
     * 非存量用户
     */
    ICE3101("非存量用户"),
    /**
     * 存量用户有余额
     */
    ICE3102("存量用户有余额"),
    /**
     * 存量用户无余额
     */
    ICE3103("存量用户无余额"),
    // ===  不可申请 ===
    /**
     * 黑名单
     */
    ICE3199("黑名单"),
    /**
     * 内部审批不通过
     */
    ICE3198("内部审批不通过"),
    /**
     * 存量用户有余额
     */
    ICE3197("存量用户有余额"),
    /**
     * 存量用户有余额
     */
    ICE3196("存量用户无余额"),

    ;

    /**
     * 响应信息
     */
    private final String msg;
}
