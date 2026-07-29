package cn.caijiajia.channelcore.openapi.constant.nwd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 你我贷公用错误码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/12/2
 */
@Getter
@AllArgsConstructor
public enum NwdResCode {

    /**
     * 成功
     */
    SUCCESS(0, "success"),
    /**
     * 内部错误，接口调用失败
     */
    SYSTEM_ERROR(10001, "系统错误"),
    /**
     * 参数错误
     */
    PARAM_ERROR(10003, "参数错误"),
    /**
     * 验签错误
     */
    SIGN_CHECK_ERROR(10004, "验签错误"),
    /**
     * 进件成功
     */
    CREDIT_SUCCESS(0, "success"),
    /**
     * 进件拒绝
     */
    CREDIT_REJECT(300203, "审批拒绝"),
    /**
     * 身份证活体问题被拒
     */
    CREDIT_IMG_DATA_ERROR(300203, "身份证活体问题被拒"),
    /**
     * 额度审批中
     */
    CREDIT_PROCESSING(300204, "额度审批中"),


    ;
    private final Integer code;
    private final String msg;
}
