package cn.caijiajia.customercenter.customer.enums;

import lombok.Getter;

/**
 * 异常标签修复状态枚举
 *
 * @author 付晓飞
 * @date 2025/4/8 15:18
 */
@Getter
public enum ErrTagFixStatusEnum {

    /**
     * 初始化
     */
    INIT( "初始化"),
    /**
     * 修复中
     */
    PROCESS("修复中"),
    /**
     * 修复成功
     */
    SUC("修复成功"),
    /**
     * 修复失败
     */
    FAILED("修复失败"),
    /**
     * 失效
     */
    INVALID("失效"),
    ;

    ErrTagFixStatusEnum(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;

}
