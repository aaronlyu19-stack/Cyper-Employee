package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款试算请求接口
 * @author: moruihai
 * @create: 2021-08-02 10:12
 **/

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel(description = "人工扣款试算请求")
public class ManualDeductionTrailReq {

    @NotBlank
    @ApiModelProperty("uid")
    private String uid;

    @NotNull
    @ApiModelProperty("试算日期")
    private Date trailDate;

    @NotBlank
    @ApiModelProperty("查询标签")
    private String deductTag;

    @NotBlank
    @ApiModelProperty("操作人员")
    private String operator;

    @NotEmpty
    @ApiModelProperty("试算订单信息")
    private List<TrailOrderInfo> trailOrderInfoList;

    @ApiModelProperty("是否跳过还款前检查")
    private boolean skipCheckRepayfront = false;

}
