/**
 *
 */
package cn.caijiajia.payment.common.constant;

import org.apache.commons.lang3.EnumUtils;

import java.util.List;

public enum ValidationCodeEnum {
    /**
     * ValidationCodeEnum
     */
    NORMAL(20000, "成功"),
    TIME_OUT(20001, "超时"),
    VCODE_ERROR(20002, "动码错误"),
    VCODE_INVALID(20003, "动码无效"),
    VALID_ERROR(20004, "信息验证有误"),
    NOT_SUPPORT(20005, "不支持银行卡");

    private Integer code;

    private String message;

    ValidationCodeEnum(String message) {
        this.message = message;
    }

    ValidationCodeEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public static ValidationCodeEnum getEnumByCode(Integer code) {
        List<ValidationCodeEnum> enumList = EnumUtils.getEnumList(ValidationCodeEnum.class);
        for (ValidationCodeEnum validationCodeEnum : enumList) {
            if (validationCodeEnum.getCode().equals(code)) {
                return validationCodeEnum;
            }
        }

        return null;
    }
}
