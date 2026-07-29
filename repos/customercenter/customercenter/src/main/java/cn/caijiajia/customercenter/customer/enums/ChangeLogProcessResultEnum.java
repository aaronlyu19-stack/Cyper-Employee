package cn.caijiajia.customercenter.customer.enums;

import lombok.Getter;

/**
 * 变更日志处理结果枚举
 *
 * @author 付晓飞
 * @date 2025/11/6 17:29
 */
@Getter
public enum ChangeLogProcessResultEnum {

    SUCCESS("成功"),
    ERROR("异常"),
    ;

    private final String desc;

    ChangeLogProcessResultEnum(String desc) {
        this.desc = desc;
    }
}
