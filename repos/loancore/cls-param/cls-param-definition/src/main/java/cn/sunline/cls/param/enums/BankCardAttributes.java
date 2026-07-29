package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 放款审核类型
 *
 * @author zzq
 */
@EnumInfo({
        "A|储蓄卡",
        "B|信用卡",
        "C|都支持"
})
public enum BankCardAttributes {
    A,
    B,
    C;
}
