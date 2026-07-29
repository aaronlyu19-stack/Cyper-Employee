package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

/**
 * @author : wangzhicheng
 * @create 2022/12/22 3:34 PM
 */
@Getter
@Setter
@ApiModel("人工扣款Ares试算请求")
public class ManualDeductionAresTrailReq {

    @NotBlank(message = "uid不能为空")
    @ApiModelProperty("uid")
    private String uid;

    @NotBlank(message = "操作人不能为空")
    @ApiModelProperty("操作人")
    private String operator;

    @ApiModelProperty("扣款标识 A-结清，O-逾期")
    private DeductTagEnum deductTagEnum = DeductTagEnum.O;
}
