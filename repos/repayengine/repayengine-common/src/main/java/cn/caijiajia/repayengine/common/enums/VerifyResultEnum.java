package cn.caijiajia.repayengine.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 验码结果枚举
 *
 * @author RepayEngine
 */
@Getter
@AllArgsConstructor
public enum VerifyResultEnum {

    SUCCESS("验码成功"),
    FAIL("验码失败");

    private final String desc;
}
