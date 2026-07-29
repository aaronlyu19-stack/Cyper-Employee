package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 用户逾期状态是否发送
 */
@EnumInfo({
        "U|未发送",
        "S|已发送"
})
public enum UserExceedStatusDeal {
    U,
    S;
}
