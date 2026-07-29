package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author : wangzhicheng
 * @create 2023/1/28 3:51 PM
 */
@Getter
@Setter
public class ManualDeductionAresSubmitReq {

    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("订单扣款金额")
    private Integer orderAmount;

    @ApiModelProperty("账单扣款金额")
    private Integer billAmount;

    @NotBlank(message = "操作人员不能为空")
    @ApiModelProperty("操作人员")
    private String operator;

    @NotBlank(message = "实际操作人不能为空")
    @ApiModelProperty("实际操作人")
    private String extraOperator;

    @NotBlank(message = "客户要求不能为空")
    @ApiModelProperty("是否客户要求，Y:是；N：否")
    private String isRequired;

    @ApiModelProperty("扣款标识 A-结清，O-逾期")
    private DeductTagEnum deductTagEnum = DeductTagEnum.O;
}
