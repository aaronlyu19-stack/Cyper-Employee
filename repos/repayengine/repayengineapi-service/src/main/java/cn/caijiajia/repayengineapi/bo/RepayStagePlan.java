package cn.caijiajia.repayengineapi.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 还款分期信息
 *
 * @author: wuqingwu
 * @create: 2025/06/11 15:42
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayStagePlan {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    private String stageOrderNo;
    @ApiModelProperty("本次还款本金")
    private Integer repayPrincipal;
    @ApiModelProperty("本次还款利息")
    private Integer repayInterest;
    @ApiModelProperty("本次还款担保费")
    private Integer repayGuaranteeFee;
    @ApiModelProperty("本次还款罚息")
    private Integer repayPen;
    @ApiModelProperty("本次还款提前结清手续费")
    private Integer repayPreFee;

    private String productCd;
}
