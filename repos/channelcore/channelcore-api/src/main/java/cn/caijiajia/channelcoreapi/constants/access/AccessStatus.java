package cn.caijiajia.channelcoreapi.constants.access;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 撞库结果
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Getter
@AllArgsConstructor
public enum AccessStatus {
    /**
     * 初始化
     */
    INIT("I", "准入撞库处理中"),

    /**
     * 通过
     */
    ACCEPTED("P", "准入撞库通过"),
    /**
     * 拒绝
     */
    REJECT("F", "准入撞库拒绝");

    private final String code;

    private final String desc;

}
