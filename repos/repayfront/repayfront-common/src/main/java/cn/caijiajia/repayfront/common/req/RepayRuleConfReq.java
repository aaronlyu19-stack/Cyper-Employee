package cn.caijiajia.repayfront.common.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/09/20 14:23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "还款规则请求")
public class RepayRuleConfReq {

    @NotBlank(message = "用户标识不能为空")
    @ApiModelProperty("用户标识")
    private String uid;

    @NotBlank(message = "资金方不能为空")
    @ApiModelProperty("资金方")
    private String assetBank;

    @NotBlank(message = "资金包不能为空")
    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("订单产品")
    private String productCd;

    @ApiModelProperty("流水号，用于埋点日志")
    private String bizSerial;

    @ApiModelProperty("场景码，用于埋点日志")
    private String sceneCode;

}
