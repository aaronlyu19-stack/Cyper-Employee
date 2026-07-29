package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 是否准入
 * 0：否
 * 1：是
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum NwdAccessStatus {
    /**
     * 允许准入
     */
    ALLOW(0, "success"),
    /**
     * 不允许准入
     */
    REJECT(3000101, "准入失败");
    private final Integer code;
    private final String msg;
}
