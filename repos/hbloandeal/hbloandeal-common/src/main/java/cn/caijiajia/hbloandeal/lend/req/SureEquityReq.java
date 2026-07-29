package cn.caijiajia.hbloandeal.lend.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 权益确认提交req
 *
 * @author: 黄昊
 * @date: 2025/6/7 11:14 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SureEquityReq {

    @ApiModelProperty(name = "借款流水号")
    @NotBlank(message = "借款流水号不能为空")
    private String loanLifeToken;

    @ApiModelProperty(name = "权益产品编码")
    private String equityProductCd;

    @ApiModelProperty(name = "是否勾选权益")
    private Boolean hasSelectedEquity;

    @ApiModelProperty(name = "获取权益产品时返回的token")
    private String equityToken;

    @ApiModelProperty(name = "权益购买场景")
    private String scene;

    @ApiModelProperty(name = "权益购买步骤")
    private String equitySelectStep;
}
