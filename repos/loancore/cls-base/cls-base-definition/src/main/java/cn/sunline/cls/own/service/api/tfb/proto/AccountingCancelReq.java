package cn.sunline.cls.own.service.api.tfb.proto;

import cn.sunline.rpc.common.txn.process.ReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 账务申请解锁请求体
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ApiModel(value = "账务申请解锁请求体")
public class AccountingCancelReq extends ReqInfo {

    private static final long serialVersionUID = -1571333698067167221L;

    @NotBlank(message = "申请流水号不能为空")
    @JsonProperty
    @ApiModelProperty(value = "申请流水号")
    private String bizSerial;

}
