package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 埋点状态
 * @author wuxiaoxing
 * @date 2024/12/12 11:08
 */
@Getter
@AllArgsConstructor
public enum TrackingStatus {
    INIT("INIT", "初始化"),
    FAIL("FAIL", "失败"),
    SUCCESS("SUCCESS", "成功"),
    ;

    private String code;
    private String desc;
}
