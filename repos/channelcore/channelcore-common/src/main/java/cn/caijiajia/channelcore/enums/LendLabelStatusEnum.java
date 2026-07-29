package cn.caijiajia.channelcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 借款打标
 * @author wuxiaoxing
 * @date 2025/2/17 16:10
 */
@Getter
@AllArgsConstructor
public enum LendLabelStatusEnum {
    EFFECTIVE("生效"),
    EXPIRE("失效"),
    ;

    private String desc;
}
