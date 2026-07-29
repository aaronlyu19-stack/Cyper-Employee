package cn.caijiajia.lendengine.util;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author zhangxin
 * @date 2019-08-15 10:41
 */
@RequiredArgsConstructor
@Getter
public enum CheckTypesEnum {

    CHECK_ARGUMENT(1000000),
    CHECK_STATE(1000001),
    CHECK_NOT_NULL(1000002),
    CHECK_IS_NULL(1000003),
    IS_TRUE(1000004),
    IS_FALSE(1000005),
    NOT_EMPTY(1000006),
    NOT_BLANK(1000007),
    IS_INSTANCE_OF(1000008),
    IS_ASSIGNABLE_FROM(1000009),
    DOES_NO_CONTAIN(1000010),
    FAIL(1000011),
    ASSERT_EQUALS(1000012),
    ASSERT_NOT_EQUALS(1000013),
    ASSERT_SAME(1000014),
    ASSERT_NOT_SAME(1000015);

    private final int code;

}
