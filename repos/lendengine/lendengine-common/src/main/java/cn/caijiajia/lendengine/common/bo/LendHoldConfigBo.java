package cn.caijiajia.lendengine.common.bo;

import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LendHoldConfigBo {

    @ApiModelProperty(value = "查询页码")
    private Integer id;

    @ApiModelProperty(value = "资方名称")
    private String assetBankName;

    @ApiModelProperty(value = "hold账总金额")
    private String totalAmount;   //hold帐总金额 单位万

    @ApiModelProperty(value = "hold账总单数")
    private String totalOrders;

    @ApiModelProperty(value = "开放额度开始时间")
    private Date limitLendStartTime;

    @ApiModelProperty(value = "assetId")
    private String assetProductId;

    @ApiModelProperty(value = "开放额度")
    private Integer releaseLimitTotal;      //开发额度 单位万

    @ApiModelProperty(value = "开放订单数")
    private Integer releaseOrderTotal;

    @ApiModelProperty(value = "hold账类型")
    private String holdType;    // 

    @ApiModelProperty(value = "hold账开关")
    private String holdStatus;   //是否hold帐 ，状态

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "更新时间")
    private Date updatedAt;

    @ApiModelProperty(value = "冷静期")
    private Integer freezeTime;

    @ApiModelProperty(value = "版本")
    private Integer version;

    private Date observeStartTime;

    private Date observeEndTime;

    @ApiModelProperty(value = "置失败总条数")
    private Integer failOrderTotal;

    @ApiModelProperty(value = "是否展示置失败按钮")
    private boolean showFailButton = false;

    @ApiModelProperty(value = "预约时间")
    private List<Map<String, LendFuseConfigReq.DatePeriod>> reserveTimes;

}
