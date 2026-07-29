package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/4/20 14:49
 */
@Getter
@AllArgsConstructor
public enum ValidateTypeEnum {
    NOTNULL("非空"),
    NOT_EMPTY("字符串非空"),
    NOT_EMPTY_LIST("数组非空"),
    RANGE("范围"),
    ENUM("枚举"),
    ;
    private final String desc;
}
