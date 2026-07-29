package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("借款2.0试算")
public class LendSchemeTrailV2Req extends LendBaseReq {
	@ApiModelProperty(value = "资方")
	private String assetBank;
	@ApiModelProperty(value = "资方产品")
	private String assetProductId;
	@ApiModelProperty(value = "借款账户类型")
	private String lendAccountType;
	@ApiModelProperty(value = "借款金额")
	@NotNull(message = "lendAmount不能为空")
	private Integer lendAmount;
	@ApiModelProperty(value = "业务类型标签")
	private String bizTypeTag;
	@NotNull(message = "stage不能为空")
	@ApiModelProperty(value = "期数")
	private Integer stage;
	@ApiModelProperty(value = "优惠券id")
	private String couponId;
}
