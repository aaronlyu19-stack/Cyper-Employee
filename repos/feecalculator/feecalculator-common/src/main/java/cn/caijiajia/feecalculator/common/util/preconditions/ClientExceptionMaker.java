package cn.caijiajia.feecalculator.common.util.preconditions;


import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * Name: ClientExceptionMaker<br>
 * Date: 2018/9/16<br>
 * Time: 下午12:56<br>
 *
 * @author yaocheng
 */
public class ClientExceptionMaker implements ExceptionMaker<CjjClientException> {

    @Override
    public CjjClientException make() {
        return new CjjClientException();
    }

    @Override
    public CjjClientException make(final ErrorCode errorCode) {
        return new CjjClientException(errorCode.getCode(), errorCode.getValue());
    }

    @Override
    public CjjClientException make(final ErrorCode checkType, final String errorMessage) {
        return new CjjClientException(checkType.getCode(), errorMessage);
    }

    @Override
    public CjjClientException make(final ErrorCode checkType, final Throwable cause, final String errorMessage) {
        return new CjjClientException(checkType.getCode(), errorMessage, cause);
    }

}
