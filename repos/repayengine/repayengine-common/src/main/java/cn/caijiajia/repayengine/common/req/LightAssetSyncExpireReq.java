package cn.caijiajia.repayengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * 轻资产同步还款失效请求
 *
 * @author RepayEngine
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "轻资产同步还款失效请求")
public class LightAssetSyncExpireReq {

    @ApiModelProperty(value = "业务流水号", required = true)
    @NotBlank(message = "业务流水号不能为空")
    private String bizSerial;

    @ApiModelProperty(value = "用户uid", required = true)
    @NotBlank(message = "用户uid不能为空")
    private String uid;

    @ApiModelProperty(value = "失效原因")
    private String expireReason;
}