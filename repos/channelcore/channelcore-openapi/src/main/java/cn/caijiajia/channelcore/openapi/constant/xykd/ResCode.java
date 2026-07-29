package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 公用错误码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/2
 */
@Getter
@AllArgsConstructor
public enum ResCode {

    /**
     * 成功
     */
    SUCCESS(0, "成功"),
    /**
     * 业务异常
     */
    BIZ_ERROR(1, "业务异常"),
    /**
     * 系统错误
     */
    SYSTEM_ERROR(99, "系统错误"),
    /**
     * 可重试的服务异常
     */
    SYSTEM_REPEATED_ERROR(11400034, "服务异常，请重试"),
    /**
     * 短信验证码校验未通过
     */
    VCODE_CHECK_ERROR(11400030, "短信验证码校验未通过"),
    ;
    private final Integer code;
    private final String msg;
}
