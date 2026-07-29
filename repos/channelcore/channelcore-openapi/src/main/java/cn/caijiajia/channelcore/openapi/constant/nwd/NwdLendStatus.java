
package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 0:放款成功; （还款中）
 300502:未确认借款; （表示可重新提现）
 300503:用户取消借款；
 300504: 放款失败(合作方拒贷)；
 300505: 待放款；
 300506: 放款失败，重路由成功；
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdLendStatus {
    /**
     * 放款成功
     */
    SUCCESS(0, "放款成功"),
    /**
     * 提交失败
     */
    SUBMIT_FAIL(300502, "未确认借款"),
    /**
     * 待放款
     */
    PROCESSING(300505, "待放款"),
    /**
     * 放款失败
     */
    FAILED(300504, "放款失败");
    private final Integer code;
    private final String msg;
}
