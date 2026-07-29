package cn.caijiajia.payment.common.enums;


import lombok.Getter;

@Getter
public enum DataphinTaskExecuteStatusEnum {
    INIT("INIT", "初始化"),
    RUNNING("RUNNING", "运行中"),
    SUCCESS("SUCCESS", "执行成功且有结果"),
    FAILED("ERROR", "异常"),
    ;

    private String code;
    private String desc;

    DataphinTaskExecuteStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
