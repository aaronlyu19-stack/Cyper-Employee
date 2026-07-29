package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author 黄昊
 * @date 2025/12/25 3:40 PM
 * 解绑卡校验结果枚举
 */
public enum UnbindCardCheckResultEnums {

    SUPPORT("支持解绑"),
    UNSUPPORT("不支持解绑"),
    UNKNOWN("未知");

    String message;

    UnbindCardCheckResultEnums(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
