package cn.caijiajia.lendfacade.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "借款门面通用响应")
public class LendFacadeBaseResp {

    @ApiModelProperty(value = "响应码")
    private int respCode;

    @ApiModelProperty(value = "响应描述")
    private String respMsg;

    public void success() {
        this.respCode = 200;
    }

    public boolean isSuccess() {
        return 200 == respCode;
    }

}
