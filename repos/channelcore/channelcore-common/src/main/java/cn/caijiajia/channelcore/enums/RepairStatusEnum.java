package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 修复状态
 * @author wuxiaoxing
 * @date 2025/1/10 11:41
 */
@Getter
@AllArgsConstructor
public enum RepairStatusEnum {
    SUCCESS("成功"),
    FAIL("失败"),
    IGNORE("忽略");

    private final String desc;
}
