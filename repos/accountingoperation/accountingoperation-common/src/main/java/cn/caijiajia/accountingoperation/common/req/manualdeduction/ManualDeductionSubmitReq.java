package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款提交请求
 * @author: moruihai
 * @create: 2021-08-02 11:18
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = "人工扣款提交请求")
public class ManualDeductionSubmitReq {
    @NotBlank
    @ApiModelProperty("uid")
    private String uid;

    @NotNull
    @ApiModelProperty("最终扣款金额")
    private Integer deductAmount;

    @ApiModelProperty("扣款卡ID")
    private String deductCardId;

    @NotBlank
    @ApiModelProperty("查询标签")
    private String deductTag;

    @NotBlank
    @ApiModelProperty("操作人员")
    private String operator;

    @ApiModelProperty("外部操作人员")
    private String extraOperator;

    @NotBlank
    @ApiModelProperty("是否客户要求，Y:是；N：否")
    private String isRequired;

    @NotEmpty
    @ApiModelProperty("扣款订单信息")
    private List<TrailOrderInfo> trailOrderInfoList;

    @NotBlank
    @ApiModelProperty("扣款卡号是否可以为空，Y：可以，N：不可以")
    private String cardNumberBeEmpty;

}
