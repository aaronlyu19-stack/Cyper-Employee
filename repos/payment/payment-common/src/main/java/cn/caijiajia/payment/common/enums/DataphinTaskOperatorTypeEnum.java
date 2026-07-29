package cn.caijiajia.payment.common.enums;


import lombok.Getter;

@Getter
public enum DataphinTaskOperatorTypeEnum {
    ONE_SERVICE_SQL("OneService_SQL", "一次性sql"),
    SHELL("Shell", "shell 脚本"),
    PYTHON("Python", "python 脚本"),
    ;

    private String code;
    private String desc;

    DataphinTaskOperatorTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}
