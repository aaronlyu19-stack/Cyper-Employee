package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @author : wangzhicheng
 * @create 2022/12/22 3:43 PM
 */
@Getter
@Setter
@ApiModel("人工扣款Ares试算响应")
public class ManualDeductionAresTrailResp {

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("订单最小扣款金额")
    private int minOrderAmount;

    @ApiModelProperty("订单最大扣款金额")
    private int maxOrderAmount;

    @ApiModelProperty("账单最小扣款金额")
    private int minBillAmount;

    @ApiModelProperty("账单最大扣款金额")
    private int maxBillAmount;

    @ApiModelProperty("订单提交结果")
    private List<OrderTrailDetail> orderDetails;

    @ApiModelProperty("账单提交结果")
    private List<BillTrailDetail> billDetails;


}
