package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.springframework.http.HttpStatus;

public class BizFlowRetryException extends CjjClientException {
  public BizFlowRetryException(String message) {
    super(HttpStatus.UNPROCESSABLE_ENTITY.value(), 12001, message);
  }
}
