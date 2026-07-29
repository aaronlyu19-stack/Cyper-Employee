package cn.caijiajia.accountingoperation.common.resp.manualdeduction.enjoy;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 还享花人工扣款查询-返回对象
 * @author: xiajiyun
 * @createDate: 2021-12-06 5:23 下午
 */
@Data
public class EnjoyQueryOrderResp implements Serializable {
    private static final long serialVersionUID = 7892135126645079587L;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("还款日")
    private Date pmtDueDate;

    @ApiModelProperty("订单金额")
    private Integer leftAmount;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("逾期状态,O:逾期, N:当天到期，U:未到期")
    private String isOverDue;

    @ApiModelProperty("订单本金")
    private Integer orderLeftPrin;

    @ApiModelProperty("订单手续费")
    private Integer orderLeftInt;

    @ApiModelProperty("订单担保费")
    private Integer orderLeftGuaranteeFee;

    @ApiModelProperty("订单提前结清手续费")
    private Integer orderLeftPreFee;

    @ApiModelProperty("订单违约金")
    private Integer orderLeftLateFee;

    @ApiModelProperty("订单罚息")
    private Integer orderLeftPen;

    @ApiModelProperty("订单复利")
    private Integer orderLeftComp;

}
