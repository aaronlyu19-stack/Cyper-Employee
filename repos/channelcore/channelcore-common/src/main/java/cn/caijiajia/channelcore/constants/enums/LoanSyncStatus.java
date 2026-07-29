package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 订单同步状态枚举
 *
 * @author xiayu
 */
@Getter
@AllArgsConstructor
public enum LoanSyncStatus {

    /**
     * 提交处理中
     */
    PROCESSING("PROCESSING", "提交处理中"),
    /**
     * 注销成功
     */
    SUCCESS("SUCCESS", "提交成功"),
    /**
     * 注销失败
     */
    FAIL("FAIL", "提交失败");

    private final String caption;
    private final String deception;

}
