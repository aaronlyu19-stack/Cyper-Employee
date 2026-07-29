package cn.sunline.cls.own.service.api.tfb.proto;

import cn.sunline.cls.own.service.api.common.LockReqInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 账务申请锁单请求体
 *
 * @author wangtaotao
 */
@Getter
@Setter
@ApiModel(value = "账务申请锁单请求体")
public class AccountingApplyReq extends LockReqInfo {

    private static final long serialVersionUID = -2366773870022203829L;

    @NotBlank(message = "申请流水号不能为空")
    @JsonProperty
    @ApiModelProperty(value = "申请流水号")
    private String bizSerial;

    @NotNull(message = "订单号列表不能为空")
    @Valid
    @JsonProperty
    @ApiModelProperty(value = "订单号列表")
    private List<String> orderNoList;

}
