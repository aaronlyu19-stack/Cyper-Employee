package cn.caijiajia.hbloandeal.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PendingRepaymentResp {

    private Integer leftAmount;

    private Date repayDate;

    private String orderNo;

    private String planNo;

    private String cusOrderNo;

    private Date createdAt;

    private Integer principal;

    private String orderStatus;

    private String businessType;

    private Integer exceedDays;

    private boolean thirdPayStatus;

    private Integer reduceInterestAmount;

    private String bank;

    private String channel;

    private boolean downGrading;        //降级

    @ApiModelProperty("首息日")
    private Date firstInterestDate;

    @ApiModelProperty("订单本金")
    private Integer orderPrincipal;

    @ApiModelProperty("本次总应还金额")
    private Integer totalPrincipal;

    @ApiModelProperty("分期是否置灰")
    private Boolean isGray;

    private String product;



}
