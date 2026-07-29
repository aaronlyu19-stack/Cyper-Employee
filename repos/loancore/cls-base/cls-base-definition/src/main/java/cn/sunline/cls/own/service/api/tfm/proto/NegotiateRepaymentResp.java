package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.rpc.common.txn.process.RespInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 10:37
 */
@ApiModel("协商还款申请响应")
public class NegotiateRepaymentResp extends RespInfo {

    private static final long serialVersionUID = 1687580566378178056L;

    @ApiModelProperty("接口响应码")
    @JsonProperty
    private String code;

    @ApiModelProperty("接口响应说明")
    @JsonProperty
    private String msg;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }
}