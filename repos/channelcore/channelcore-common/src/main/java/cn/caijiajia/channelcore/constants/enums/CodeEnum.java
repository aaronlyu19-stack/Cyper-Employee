package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码
 * 位数：4位
 * 通用0开头，授信1开头，借款2开头
 *
 * @author 林选伟
 * @date 2024/4/23 16:53
 */
@AllArgsConstructor
@Getter
public enum CodeEnum {
    SUCCESS(200, "SUCCESS"),


    // 通用0开头
    REQUEST_PARAM_EMPTY(0000, "参数不能为空,param:%s"),
    PARAMETER_VALIDATE_ERROR(0001, "入参%s校验失败:"),
    UNSUPPORTED_TYPE(0002, "不支持的 %s 类型：%s，支持的类型：%s"),

    // 授信1开头
    IMAGE_TOO_MUCH(1001, "图片超过四张"),


    //借款2开头
    ;


    // 码值
    private final int code;

    // 错误码描述
    private final String desc;

}
