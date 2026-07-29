package cn.caijiajia.accountingoperation.common.exception;

import cn.caijiajia.accountingoperation.common.constants.NegotiateRepaymentResultEnum;
import lombok.Data;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 19:51
 */
@Data
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 5552247856246043653L;
    private String errorCode;
    private String errorMessage;

    public BizException(Throwable cause) {
        super(cause);
    }

    public BizException(String errorCode, Throwable cause) {
        super(cause);
        this.errorCode = errorCode;
    }

    public BizException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public BizException(String errorCode, String message, Throwable cause) {
        super(cause);
        this.errorCode = errorCode;
        this.errorMessage = message;
    }

    public BizException(NegotiateRepaymentResultEnum resultEnum) {
        super(resultEnum.getMsg());
        this.errorCode = resultEnum.getCode();
        this.errorMessage = resultEnum.getMsg();
    }

}
