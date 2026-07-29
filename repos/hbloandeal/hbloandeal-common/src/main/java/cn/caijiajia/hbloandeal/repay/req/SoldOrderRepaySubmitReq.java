package cn.caijiajia.hbloandeal.repay.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 出让订单还款提交请求
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "出让订单还款提交请求")
public class SoldOrderRepaySubmitReq {

    @ApiModelProperty("分期订单号")
    private String stageOrderNo;

    @ApiModelProperty("还款金额（分），最小 100")
    private Integer repayAmount;

    @ApiModelProperty("银行卡 ID")
    private String cardId;

    @ApiModelProperty("资处公司 Code，为空时后端补查 Themis")
    private String soldToCode;

    @ApiModelProperty("最大可还金额（分），前端从前序页面带入，后端用于超额校验")
    private Integer maxRepayAmount;
}
