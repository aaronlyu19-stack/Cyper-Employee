package cn.sunline.cls.param.enums;

import cn.sunline.common.annotation.enums.EnumInfo;

/**
 * 退汇操作标识
 * <p>Title:WithdrawVoidStatus</p>
 * <p>Description:   </p>
 * @author yxj
 * @date   2020年4月22日
 */
@EnumInfo({
    "Y|成功",
    "N|失败"
})
public enum WithdrawVoidStatus {
    
    /**
     * 成功
     */
    Y,
    /**
     * 失败
     */
    N

}
