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
public enum LendLabelEnum {
    SETTLE_ADVANCE("支持提前结清"),
    ;

    private String desc;
}
