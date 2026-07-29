package cn.caijiajia.channelcore.openapi.constant.lxj;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 乐享借响应
 *
 */
@Getter
@AllArgsConstructor
public enum LxjResponseCode {

    OK("200", "响应成功"),
    SYS_ERROR("1001", "系统异常"),
    PARAM_ERROR("1002", "参数错误"),
    SIGN_ERROR("1003", "签名错误"),
    OTHER("1100", "其他"),

    ;


    private final String code;
    private final String msg;
}
