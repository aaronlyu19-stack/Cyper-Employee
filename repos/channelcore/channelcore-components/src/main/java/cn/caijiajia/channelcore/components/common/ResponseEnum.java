package cn.caijiajia.channelcore.components.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 响应枚举 - 统一的响应码定义
 *
 * @author wangtaotao
 * @date 2024/12/17
 */
@Getter
@AllArgsConstructor
public enum ResponseEnum {

    /**
     * 成功
     */
    SUCCESS(200, "成功"),

    /**
     * 客户端错误 (4xx)
     */
    PARAM_ERROR(400, "参数异常"),

    /**
     * 服务端错误 (5xx)
     */
    SYS_ERROR(500, "系统异常"),
    MESSAGE_BODY_EMPTY(500, "请求体为空"),
    BASE_REQ_EMPTY(500, "请求为空"),
    METHOD_ERROR(500, "请求方法错误"),
    CHANNEL_ERROR(500, "请求渠道错误"),
    NOTIFY_ERROR(500, "推送渠道失败"),

    /**
     * 外部调用错误 (9xx)
     */
    CALL_EXTERNAL_ERROR(900, "调用外部系统异常"),
    CALL_REPOSITORY_ERROR(910, "调用存储层异常"),
    CHANNEL_CONFIG_NULL(930, "渠道配置为空"),
    MIGRATE_USER_ERROR(940, "用户迁移失败"),

    /**
     * 加解密错误
     */
    DECRYPT_ERROR(960, "参数解密异常"),
    ENCRYPT_ERROR(970, "参数加密异常"),
    ;

    private final int code;
    private final String msg;

    /**
     * 根据错误码获取响应枚举
     *
     * @param code 错误码
     * @return 响应枚举，未找到时返回 SYS_ERROR
     */
    public static ResponseEnum fromCode(Integer code) {
        if (code == null) {
            return SYS_ERROR;
        }
        return Arrays.stream(ResponseEnum.values())
            .filter(responseEnum -> responseEnum.code == code)
            .findFirst()
            .orElse(SYS_ERROR);
    }

}
