package cn.caijiajia.accountingoperation.common.constants;

import lombok.Getter;

/**
 * 贷后接口错误码
 *
 * @author: wuqingwu
 * @create: 2025/09/23 20:03
 */
@Getter
public enum AresErrorCodeEnum {

    SUCCESS(10000, "成功"),
    DEFAULT_ERROR(99999,"失败"),//默认错误码,未知异常,详见具体描述
    OTHER_PAY_FOLW_NULL(40001, "溢缴款为空"),
    RESERVE_CHANNEL_ERROR(40002, "渠道错误,只能处理本渠道预约单"),
    RESERVE_OPERATOR_ERROR(40003, "只能处理本人发起的预约单"),
    ;


    private int code;
    private String msg;

    AresErrorCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

}
