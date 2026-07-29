/**
 *
 */
package cn.caijiajia.payment.common.constant;

/**
 * 
 * <p>Title:ValidationResultEnum </p>
 * <p>Description: </p>
 * <p>Company: </p>
 * @author chencheng
 * @date 2017年1月16日下午2:32:46
 */
public enum ValidationResultStatus {
    SUCCESS("成功"), FAILED("失败"),UNKNOWN("未知");

    private String message;

    ValidationResultStatus(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
