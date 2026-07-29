package cn.caijiajia.channelcore.openapi.constant.dxm;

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
public enum DxmAccessStatus {
    /**
     * 允许准入
     */
    ALLOW("1", "success"),
    /**
     * 不允许准入
     */
    REJECT("2", "准入失败");
    private final String code;
    private final String msg;
}
