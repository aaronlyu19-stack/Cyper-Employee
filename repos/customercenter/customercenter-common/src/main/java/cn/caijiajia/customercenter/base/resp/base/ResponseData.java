package cn.caijiajia.customercenter.base.resp.base;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import lombok.Getter;
import lombok.Setter;

/**
 * http响应结果封装
 *
 * @author 林选伟
 * @date 2024/04/17 17:33
 */
@Setter
@Getter
public class ResponseData<T> {

    /**
     * 响应状态码
     */
    private int code;

    /**
     * 响应信息
     */
    private String message;

    /**
     * 异常时是否可重试
     */
    private boolean canRetry;

    /**
     * 响应对象
     */
    private T data;

    public ResponseData() {
    }

    public ResponseData(int code, String message) {
        this(code, message, null);
    }

    public ResponseData(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public ResponseData(int code, String message, boolean canRetry) {
        this.code = code;
        this.message = message;
        this.canRetry = canRetry;
    }

    public ResponseData(int code, String message, boolean canRetry, T data) {
        this.code = code;
        this.message = message;
        this.canRetry = canRetry;
        this.data = data;
    }

    /**
     * 检查当前状态是否表示成功。
     *
     * <p>该方法通过比较当前对象的代码（code）与预定义的成功代码（来自CodeEnum.SUCCESS）来判断是否成功。
     *
     * @return boolean - 如果当前代码表示成功，则返回true；否则返回false。
     */
    public boolean isSuccess() {
        return CodeEnum.SUCCESS.getCode() == code;
    }

    public boolean isFail() {
        return !isSuccess();
    }

    /**
     * 检查当前状态是否表示可重试。
     * (异常状态才可以重试)
     * @return boolean - 如果当前代码表示可重试，则返回true；否则返回false。
     */
    public boolean canRetry() {
        return isFail() && canRetry;
    }

}
