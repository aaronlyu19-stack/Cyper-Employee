package cn.caijiajia.channelcore.difference.tckj.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 公共错误码
 * code=0，代表业务成功；code<0，代表公共异常；code>0,代表业务异常，按具体接口情况来定
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/26
 */
@Getter
@AllArgsConstructor
public enum ResCode {
    /**
     * 成功
     */
    SUCCESS(0, "success"),
    /**
     * 业务异常
     */
    BIZ_ERROR(1, "业务异常"),
    /**
     * 缺少参数
     */
    PARAM_ERROR(-1, "缺少参数"),
    /**
     * appId 不存在
     */
    APPID_ERROR(-2, "appId 不存在"),
    /**
     * 业务参数解密失败
     */
    DECRYPT_ERROR(-3, "业务参数解密失败"),
    /**
     * 参数签名验证失败
     */
    SIGN_ERROR(-4, "参数签名验证失败"),
    /**
     * 接口请求时间过期
     */
    REQUEST_OVER_TIME(-5, "接口请求时间过期"),
    /**
     * 业务参数格式错误
     */
    PARAM_FORMAT_ERROR(-6, "业务参数格式错误"),
    /**
     * 系统异常
     */
    SYSTEM_ERROR(-99, "系统异常"),

    ;

    /**
     * 响应码
     */
    private Integer code;
    /**
     * 响应信息
     */
    private String msg;
}
