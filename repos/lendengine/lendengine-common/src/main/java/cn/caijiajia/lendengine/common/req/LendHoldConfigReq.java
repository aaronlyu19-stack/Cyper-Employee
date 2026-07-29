package cn.caijiajia.lendengine.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("hold新增更新请求参数")
public class LendHoldConfigReq extends LendHoldConfigBaseReq{

    @ApiModelProperty(value = "资方名称")
    private String assetBankName;

    @ApiModelProperty(value = "hold帐总金额 单位万")
    private Integer totalAmount;

    @ApiModelProperty(value = "开发额度 单位万")
    private Integer releaseLimitTotal;

    @ApiModelProperty(value = "开放订单数 单位个")
    private Integer releaseOrderTotal;

    @ApiModelProperty(value = "hold类型")
    private String holdType;

    @ApiModelProperty(value = "创建人")
    private String createdBy;

    @ApiModelProperty(value = "更新人")
    private String updatedBy;

    @ApiModelProperty(value = "主键id")
    private Integer id;

    @ApiModelProperty(value = "更新类型")
    private String updateType;

    @ApiModelProperty(value = "预约时间段")
    private List<LendFuseConfigReq.DatePeriod> reserveTimes;

    @ApiModelProperty(value = "冷静期")
    private Integer freezeTime;

    @ApiModelProperty(value = "观察期")
    private Integer observeTime;

    @ApiModelProperty(value = "批量置失败账总单数")
    private Integer failOrderTotal;
}
