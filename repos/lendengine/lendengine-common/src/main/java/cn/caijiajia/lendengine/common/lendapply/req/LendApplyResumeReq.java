package cn.caijiajia.lendengine.common.lendapply.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limingliang
 */
@Data
@ApiModel("借款申请继续处理请求")
public class LendApplyResumeReq {

    @ApiModelProperty(value = "uid")
    @NotBlank(message = "uid 不能为空")
    private String uid;

    @ApiModelProperty(value = "业务流水号，关联交易，幂等")
    @NotBlank(message = "bizSerial 不能为空")
    private String bizSerial;

    @ApiModelProperty(value = "借款订单号")
    @NotBlank(message = "stageOrderNo 不能为空")
    private String stageOrderNo;

    @ApiModelProperty(value = "借款发起渠道")
    @NotBlank(message = "lendSource 不能为空")
    private String lendSource;

}
