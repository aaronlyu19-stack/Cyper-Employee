package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 支付关单响应
 *
 * @author huanghao
 * @date 2026/03/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "支付关单响应")
public class RepayCancelResp {

    @ApiModelProperty("状态：SUCCESS/FAIL")
    private String status;

    @ApiModelProperty("描述信息")
    private String describe;
}
