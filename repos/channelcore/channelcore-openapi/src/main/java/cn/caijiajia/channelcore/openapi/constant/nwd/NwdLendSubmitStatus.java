package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 借款确认状态；
 001: 确认借款成功；
 002: 确认借款失败；（可不记录状态，重新提现）
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdLendSubmitStatus {
    /**
     * 允许准入
     */
    SUCCESS(1, "确认借款成功"),
    /**
     * 不允许准入
     */
    FAILED(2, "确认借款失败");
    private final Integer code;
    private final String msg;
}
