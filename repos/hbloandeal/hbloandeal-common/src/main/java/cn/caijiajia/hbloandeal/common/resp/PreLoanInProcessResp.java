package cn.caijiajia.hbloandeal.common.resp;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @Description 查询是否存在进行中预借款流水的返回参数
 * @Author chenjingxuan
 * @Date 2025/01/10 2:28 PM
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "查询是否存在进行中预借款流水的返回参数")
public class PreLoanInProcessResp {

    @ApiModelProperty(value = "是否存在进行中预借款流水")
    private Boolean preLoanInProcessExist;

}
