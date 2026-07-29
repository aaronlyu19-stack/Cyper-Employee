/**
 *
 */
package cn.caijiajia.payment.common.enums;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;

import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.PAYMENT_VALIDATION_RESULT_ENUM_TO_TRANS_RESULT_ERROR_CODE;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants.PAYMENT_VALIDATION_RESULT_ENUM_TO_TRANS_RESULT_ERROR_MSG;

/**
 * 
 * <p>Title:ValidationResultEnum </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author chencheng
 * @date 2017年1月16日下午2:32:46
 */
public enum ValidationResultEnum {
    SUCCESS("成功"), FAILED("失败"),UNKNOWN("未知");

    private String message;

    ValidationResultEnum(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    public static TransResultStatus statusToTransResult(ValidationResultEnum validationResultEnum) {
        switch (validationResultEnum) {
            case FAILED:
                return TransResultStatus.FAILED;
            case SUCCESS:
                return TransResultStatus.SUCCESS;
            case UNKNOWN:
                return TransResultStatus.UNKNOWN;
            default:
                throw new CjjServerException(PAYMENT_VALIDATION_RESULT_ENUM_TO_TRANS_RESULT_ERROR_CODE, PAYMENT_VALIDATION_RESULT_ENUM_TO_TRANS_RESULT_ERROR_MSG);
        }
    }
}
