package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.openapi.constant.nwd.NwdResCode;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdResponse;
import org.apache.commons.lang3.StringUtils;

/**
 * 参数映射服务基类
 * @param <T> 参数类型
 */
public class NwdBaseConvertService<T> {

    /**
     * 响应成功
     * @param data data
     * @return NwdResponse
     */
    public NwdResponse<T> success(T data) {
        return NwdResponse.<T>builder()
                .code(NwdResCode.SUCCESS.getCode())
                .message(NwdResCode.SUCCESS.getMsg())
                .payload(data)
                .build();
    }

    /**
     * 业务异常
     *
     * @param errorMessage errorMessage
     * @return NwdResponse
     */
    public NwdResponse<T> bizError(String errorMessage) {
        return NwdResponse.<T>builder()
                .code(NwdResCode.SYSTEM_ERROR.getCode())
                .message(errorMessage)
                .build();
    }

    /**
     * 异常返回
     * @param resCode resCode
     * @param errorMessage errorMessage
     * @return NwdResponse
     */
    public NwdResponse<T> error(NwdResCode resCode,String errorMessage) {
        return NwdResponse.<T>builder()
                .code(resCode.getCode())
                .message(StringUtils.defaultIfBlank(errorMessage, resCode.getMsg()))
                .build();
    }

    /**
     * 异常信息转换
     *
     * @param throwable  异常
     * @param resCodeMsg 默认错误信息
     * @return 错误信息
     */
    protected String exceptionMsgConvert(Throwable throwable, String resCodeMsg) {
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            if (StringUtils.isNotBlank(ex.getErrorMessage())) {
                errorMessage = ex.getErrorMessage();
            }
            return StringUtils.defaultIfBlank(errorMessage, resCodeMsg);
        }
        if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            if (StringUtils.isNotBlank(ex.getErrorMessage())) {
                errorMessage = ex.getErrorMessage();
            }
            return StringUtils.defaultIfBlank(errorMessage, resCodeMsg);
        }
        return null;
    }

}
