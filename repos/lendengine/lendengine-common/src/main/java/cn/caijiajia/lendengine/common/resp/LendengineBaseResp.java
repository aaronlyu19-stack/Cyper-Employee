package cn.caijiajia.lendengine.common.resp;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.framework.global.ErrorResponse;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("借款引擎通用响应")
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
