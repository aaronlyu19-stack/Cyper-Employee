package cn.caijiajia.repayfront.configuration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 预审规则配置化灰度配置
 *
 * @date 2026-03-05
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PreAuditPolicyGrayConfig {
    /**
     * 整体开关：false=关闭（使用旧逻辑），true=开启（使用新逻辑+灰度）
     */
    private boolean enabled;

    /**
     * UID按比例灰度列表（支持UID前缀）
     * 示例：["1", "2", "3"] 表示UID以1、2、3开头的用户进入灰度
     * 为空表示全量放开
     */
    private List<String> uidPrefixList;

    /**
     * 灰度日志开关：true=打印灰度日志，false=不打印
     */
    private boolean logEnabled;
}