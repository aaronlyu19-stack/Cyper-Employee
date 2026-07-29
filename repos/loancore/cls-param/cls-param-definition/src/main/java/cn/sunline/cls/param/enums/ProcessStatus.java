package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

@EnumInfo({
        "U|未执行",
        "J|执行中",
        "S|执行成功",
        "F|执行失败"
})
public enum ProcessStatus {
    /**
     * 未执行 Un process
     */
    U,
    /**
     * 执行在途 process Journey
     */
    J,
    /**
     * 成功 process Success
     */
    S,
    /**
     * 失败 process Failure
     */
    F

}
