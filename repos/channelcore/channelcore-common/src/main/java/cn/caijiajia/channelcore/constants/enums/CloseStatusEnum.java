package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户注销状态枚举
 *
 * @author xiayu
 */
@Getter
@AllArgsConstructor
public enum CloseStatusEnum {

    /**
     * 提交处理中
     */
    PROCESSING("提交处理中"),
    /**
     * 注销成功
     */
    SUCCESS("注销成功"),
    /**
     * 注销失败
     */
    FAIL("注销失败");

    private final String desc;

}
