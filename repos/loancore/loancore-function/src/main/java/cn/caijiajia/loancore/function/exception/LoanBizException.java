package cn.caijiajia.loancore.function.exception;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.HttpStatus;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;

/**
 * <pre>
 * 账务中心业务异常
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/31
 */
@Getter
public class LoanBizException extends CjjException {

  private static final long serialVersionUID = -3894316342451336518L;

  /**
   * 异常码
   */
  private final int errorCode;

  /**
   * 异常信息
   */
  private final String errorMsg;

  public LoanBizException(ErrorResponseEnum errorResponseEnum) {
    super(errorResponseEnum.getHttpStatus().getValue(), errorResponseEnum.getCode(), errorResponseEnum.getMsg());
    this.errorCode = errorResponseEnum.getCode();
    this.errorMsg = errorResponseEnum.getMsg();
  }

  public LoanBizException(int errorCode, String errorMsg) {
    super(HttpStatus.INTERNAL_SERVER_ERROR.getValue(), errorCode,errorMsg);
    this.errorCode = errorCode;
    this.errorMsg = errorMsg;
  }

  public LoanBizException(ErrorResponseEnum errorResponseEnum, String message) {
    super(errorResponseEnum.getHttpStatus().getValue(), errorResponseEnum.getCode(), message);
    this.errorCode = errorResponseEnum.getCode();
    this.errorMsg = StringUtils.defaultIfBlank(message, errorResponseEnum.getMsg());
  }

}
