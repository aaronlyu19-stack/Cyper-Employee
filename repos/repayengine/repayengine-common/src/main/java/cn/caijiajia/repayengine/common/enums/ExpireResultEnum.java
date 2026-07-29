package cn.caijiajia.repayengine.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 失效结果枚举
 *
 * @author RepayEngine
 */
@Getter
@AllArgsConstructor
public enum ExpireResultEnum {

    SUCCESS("取消成功"),
    FAIL("取消失败");

    private final String desc;
}
