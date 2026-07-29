package cn.caijiajia.channelcoreapi.constants.file;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 文件标签枚举
 * 用于标识数据来源
 * </pre>
 *
 * @author shaowei.duan
 * @date 2025-06-22
 */
@Getter
@AllArgsConstructor
public enum FileTag {
    /**
     * 来源于借款分期计划快照
     */
    LEND_SNAPSHOT("LEND_SNAPSHOT", "借款分期计划快照"),

    /**
     * 来源于原始文件
     */
    ORIGINAL("ORIGINAL", "原始文件"),

    /**
     * 来源于手动补充
     */
    MANUAL("MANUAL", "手动补充");

    private final String code;
    private final String desc;
}