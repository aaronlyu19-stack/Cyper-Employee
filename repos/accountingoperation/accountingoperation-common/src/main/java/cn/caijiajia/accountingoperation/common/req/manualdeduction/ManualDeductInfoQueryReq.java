package cn.caijiajia.accountingoperation.common.req.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;
import org.hibernate.validator.constraints.NotBlank;

import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款查询请求接口
 * @author: moruihai
 * @create: 2021-08-02 10:04
 **/

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@ApiModel(description = "人工扣款查询请求")
public class ManualDeductInfoQueryReq {

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("手机号")
    private String mobileNo;

    @ApiModelProperty("姓名")
    private String userName;

    @ApiModelProperty("逾期阶段")
    private String overDueStage;

    @ApiModelProperty("资金方")
    private List<String> bank;

    @ApiModelProperty("渠道")
    private List<String> channel;

    @NotBlank(message = "请选择查询标签")
    @ApiModelProperty("O-逾期查询，A-结清查询")
    private String deductTag;

}
