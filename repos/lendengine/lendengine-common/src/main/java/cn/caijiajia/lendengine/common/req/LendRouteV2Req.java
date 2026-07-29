package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Pattern;
import java.util.List;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("借款2.0路由")
public class LendRouteV2Req extends LendBaseReq {

	@ApiModelProperty(value = "借款金额")
	private Integer lendAmount;
	@ApiModelProperty(value = "期数")
	private Integer stage;
	@ApiModelProperty(value = "还款方式")
	private String repayType;
	@NotEmpty(message = "bizSerial流水号不能为空")
	@ApiModelProperty(value = "业务唯一流水号")
	private String bizSerial;
	@NotEmpty(message = "assetType资产类型不能为空")
	@ApiModelProperty(value = "资产类型")
	@Pattern(regexp = "HEAVY|LIGHT", message = "assetType不支持")
	private String assetType;
	@ApiModelProperty(value = "资方bank")
	private String bank;
	@ApiModelProperty(value = "资方assetId")
	private String assetId;
	@ApiModelProperty(value = "排除的资方bank")
	private List<String> excludeBanks;

}
