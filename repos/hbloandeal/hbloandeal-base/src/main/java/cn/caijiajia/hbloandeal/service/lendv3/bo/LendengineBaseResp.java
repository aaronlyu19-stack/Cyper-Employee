package cn.caijiajia.hbloandeal.service.lendv3.bo;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/4/13 8:40 PM
 */

@Data
public class LendengineBaseResp {
    @ApiModelProperty(value = "响应码")
    private int respCode;

    @ApiModelProperty(value = "响应描述")
    private String respMsg;

    public void success() {
        this.respCode = 200;
    }

    public void fail(Throwable t) {
        if (t instanceof CjjException) {
            this.respCode = ((CjjException) t).getCode();
            this.respMsg = t.getMessage();
        } else if (t instanceof HttpClientException && ((HttpClientException) t).getErrorResponse() != null) {
            ErrorResponse errorResponse = ((HttpClientException) t).getErrorResponse();
            this.respCode=errorResponse.getCode();
            this.respMsg=errorResponse.getMessage();
        }else{
            this.respCode = 500;
            this.respMsg = t.getMessage();
        }
    }

    public boolean isSuccess() {
        return 200 == respCode;
    }
}
