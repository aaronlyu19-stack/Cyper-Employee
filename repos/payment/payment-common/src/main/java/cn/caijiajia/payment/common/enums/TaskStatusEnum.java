package cn.caijiajia.payment.common.enums;

import lombok.Getter;

@Getter
public enum TaskStatusEnum {

    INIT("INIT", "初始状态"),
    RETRY("RETRY", "重试状态"),
    HANDING("HANDING", "处理中"),
    SUCCESS("SUCCESS", "处理成功"),
    FAILED("FAILED", "处理失败")
    ;

    private String code;
    private String desc;

    TaskStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static boolean isFinal(TaskStatusEnum taskStatusEnum) {
        if (SUCCESS.equals(taskStatusEnum) || FAILED.equals(taskStatusEnum)) {
            return true;
        }
        return false;
    }

}
