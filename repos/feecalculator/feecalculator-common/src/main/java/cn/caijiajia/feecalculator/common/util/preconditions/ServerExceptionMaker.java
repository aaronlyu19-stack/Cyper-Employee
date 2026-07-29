package cn.caijiajia.feecalculator.common.util.preconditions;


import cn.caijiajia.feecalculator.common.constant.ErrorCode;
import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import cn.caijiajia.mvc.exceptions.CjjServerException;

public class ServerExceptionMaker implements ExceptionMaker<CjjServerException> {

    @Override
    public CjjServerException make() {
        return new CjjServerException();
    }

    @Override
    public CjjServerException make(final ErrorCode errorCode) {
        return this.make(errorCode, GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE);
    }

    @Override
    public CjjServerException make(final ErrorCode errorCode, final String errorMessage) {
        return new CjjServerException(errorCode.getCode(), errorMessage);
    }

    @Override
    public CjjServerException make(final ErrorCode errorCode, final Throwable cause, final String errorMessage) {
        return new CjjServerException(errorCode.getCode(), errorMessage, cause);
    }

}
