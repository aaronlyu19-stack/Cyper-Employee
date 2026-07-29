package cn.caijiajia.paymentengine.common.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TransResultStatus {
    SUCCESS("成功"),
    FAILED("失败"),
    NOT_FOUND("不存在"),
    PROCESSING("处理中"),
    ;
    private String name;
}
