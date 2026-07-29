package cn.caijiajia.loancore.common.type;

import org.springframework.util.StringUtils;

/**
 * <pre>
 * 推送台账状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/30
 */
public enum AdjustStatus {
    /**
     * 初始化
     */
    I,
    /**
     * 推送成功
     */
    S,
    /**
     * 推送失败
     */
    F;

    public static AdjustStatus valueFrom(String indicator) {
        if (StringUtils.isEmpty(indicator)) {
            return null;
        }
        return AdjustStatus.valueOf(indicator);
    }
}
