package cn.caijiajia.channelcore.difference.yqg.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 返回码封装，用枚举类实现
 *
 * @author wangtaotao
 * @date 2023/3/18
 */
@Getter
@AllArgsConstructor
public enum YqgResponseEnum {
    /**
     * 成功状态码
     */
    SUCCESS(0, "success"),
    /**
     * 系统异常相关错误
     */
    SYSTEM_ERROR(20001, "系统内部错误，请联系管理员..."),
    /**
     * 通用的校验错误
     */
    ILLEGAL_ARGS_ERROR(20002, "非法参数错误"),
    /**
     * 推单失败，审批拒绝
     */
    CREDIT_APPLY_REJECT(20101, "推单失败，审批拒绝"),
    /**
     * 推单失败，审批拒绝
     */
    CARD_VALID_ERROR(20201, "绑卡异常"),
    /**
     * 还款相关业务异常
     */
    REPAY_ERROR_CODE(20301, "还款相关业务异常"),
    /**
     * 确认借款相关业务异常
     */
    LEND_ERROR_CODE(20400, "确认借款相关业务异常"),
    ;

    private final int code;
    private final String message;
}