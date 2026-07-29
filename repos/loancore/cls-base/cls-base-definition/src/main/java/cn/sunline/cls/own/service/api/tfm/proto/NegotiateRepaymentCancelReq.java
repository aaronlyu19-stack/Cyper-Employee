package cn.sunline.cls.own.service.api.tfm.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 10:37
 */
@ApiModel("协商还款确认请求")
public class NegotiateRepaymentCancelReq extends LockReqInfo {

    private static final long serialVersionUID = 2231136814484985390L;

    @ApiModelProperty("申请流水号")
    @JsonProperty
    @NotNull(message = "申请流水号不能为空")
    private String bizSerial;

    public String getBizSerial() {
        return bizSerial;
    }

    public void setBizSerial(String bizSerial) {
        this.bizSerial = bizSerial;
    }
}
