package cn.caijiajia.channelcore.openapi.constant.msxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 账户状态
 *
 * @author wuxiaoxing
 * @date 2024/5/30 11:36
 */
@Getter
@AllArgsConstructor
public enum MsxjAccountStatus {

    NORMAL("001", "正常"),
    OVERDUE("002", "逾期"),
    CLOSE("005", "关闭"),
    EXPIRE("006", "过期"),

    ;


    private final String code;
    private final String msg;
}
