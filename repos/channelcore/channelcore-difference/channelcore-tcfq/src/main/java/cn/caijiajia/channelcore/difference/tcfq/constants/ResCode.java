package cn.caijiajia.channelcore.difference.tcfq.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 交易动作代码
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
    SUCCESS("010A00", "成功"),
    /**
     * 系统错误
     */
    SYSTEM_ERROR("010A01", "系统错误"),
    /**
     * 解密失败
     */
    DECRPT_ERROR("010A02", "解密失败"),
    /**
     * 原始报文加密失败
     */
    ENCRPT_ERROR("010A03", "原始报文加密失败"),
    /**
     * 传入参数格式错误
     */
    REQUEST_PARAM_ERROR("020A01", "传入参数格式错误"),
    /**
     * 请求返回参数错误
     */
    RESPONSE_PARAM_ERROR("020A02", "请求返回参数错误"),
    ;
    private final String code;
    private final String msg;
}
