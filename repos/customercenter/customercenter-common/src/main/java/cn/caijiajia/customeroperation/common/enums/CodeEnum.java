package cn.caijiajia.customeroperation.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码
 *
 * @author 林选伟
 * @date 2024/4/23 16:53
 */
@AllArgsConstructor
@Getter
public enum CodeEnum {
    SUCCESS(200, "SUCCESS"),

    REQUEST_PARAM_EMPTY(1000, "参数不能为空,param:%s"),
    PARAMETER_VALIDATE_ERROR(1001, "入参%s校验失败"),
    UNSUPPORTED_TYPE(1002, "不支持的 %s 类型：%s，支持的类型：%s"),
    REQUEST_PARAM_ERROR(1003, "查询参数缺失，请检查调用参数"),
    REQUEST_PARAM_MISMATCH(1004, "查询条件不匹配"),


    CUSTOMER_TEMPLATE_CODE_EXIST(2001, "信息模板已存在"),
    CUSTOMER_TEMPLATE_CODE_NOT_EXIST(2002, "信息模板不存在"),
    CUSTOMER_TEMPLATE_CODE_HAVE_UPDATE(2003, "存在未处理的信息模板"),

    CUSTOMER_TEMPLATE_ENUM_DATA_KEY_DUP(2004, "【%s】码值被占用，请调整码值"),
    CUSTOMER_TEMPLATE_ENUM_DATA_NAME_DUP(2005, "【%s】码值被占用，业务含义为【%s】，请调整"),
    CUSTOMER_TEMPLATE_ENUM_DATA_ERROR(2006, "【%s】业务含义已有，对应码值为【%s】，请重新确认业务含义"),

    CUSTOMER_TEMPLATE_BPM_NO_CONFIG(2007, "审批配置未配置"),

    CUSTOMER_NOT_EXIST(3000, "客户不存在"),
    CUSTOMER_CHECK_ERROR(3001, "客户校验出错，请稍后再试"),
    CUSTOMER_INPUT_INVALID_ERROR(3002, "输入的手机号和uid冲突"),
    CUSTOMER_CLOSE_ERROR(3003, "客户注销失败"),
    USER_NOT_EXIST(3004, "用户不存在"),
    USER_SYSTEM_ERROR(3005, "用户系统出错，错误原因：%s"),
    CUSTOMER_INPUT_CERTIFICATENO_INVALID_ERROR(3006, "输入的客户身份证号与查询结果冲突"),
    CUSTOMER_INPUT_UID_INVALID_ERROR(3006, "输入的UID与查询结果冲突"),
    CUSTOMER_INPUT_CUSTOMERNO_INVALID_ERROR(3006, "输入客户号与查询结果冲突"),
    CUSTOMER_INPUT_CERTIFICATETYPE_INVALID_ERROR(3006, "输入证件号类型与查询结果冲突"),
    CUSTOMER_CARD_PHOTO_QUERY_LIMIT(3008,"您今日的证件查询次数已达上限"),
    CUSTOMER_CLOSE_CHECK_NOT_PASSED(3009,"客户注销校验未通过"),
    CUSTOMER_CLOSE_NOT_IN_GRAY(3010,"客户未在注销灰度内"),
    ;


    // 码值
    private final int code;

    // 错误码描述
    private final String desc;

}
