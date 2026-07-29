package cn.caijiajia.repayfront.exception;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import lombok.Getter;

/**
 * Created by zengxiaojie on 2019/07/04.
 */
@Getter
public class RepayFrontBizException extends RuntimeException {

    private final int code;

    private final String msg;

    private String detail;

    public RepayFrontBizException(int code, String msg) {
        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public RepayFrontBizException(int code, String msg, String detail) {
        this(code, msg);
        this.detail = detail;
    }

    public RepayFrontBizException(ErrorResponseConstants errorResponseConstants) {
        this(errorResponseConstants.getCode(), errorResponseConstants.getMsg());
    }

    public RepayFrontBizException(ErrorResponseConstants errorResponseConstants, String detail) {
        this(errorResponseConstants.getCode(), errorResponseConstants.getMsg(), detail);
    }

}
