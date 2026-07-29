package cn.caijiajia.accountingoperation.common.dto;

import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.sunline.cls.param.enums.TradeType;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;

/**
 * 预约还款明细
 *
 * @author: wuqingwu
 * @create: 2025/09/19 18:26
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReserveInfoDto {

    @ApiModelProperty("预约号")
    private String reserveNo;
    @ApiModelProperty("用户姓名")
    private String userName;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("用户手机号")
    private String phoneNum;
    @ApiModelProperty("渠道")
    private String channel;
    @ApiModelProperty("预约日期")
    private Date reserveDate;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("预约状态")
    private String status;
    @ApiModelProperty("线下还款工单号")
    private String offlineRepayWorkOrderNo;
    @ApiModelProperty("应还金额")
    private Integer amount;
    @ApiModelProperty("实还金额")
    private Integer repayAmount;
    @ApiModelProperty("交易类型")
    private String tradeType;
    @ApiModelProperty("入账时间")
    private Date incomeTime;
    @ApiModelProperty("失败原因")
    private String failMsg;
    @ApiModelProperty("备注")
    private String remark;
    @ApiModelProperty("操作人")
    private String operator;
    @ApiModelProperty("外部操作人")
    private String extraOperator;
    @ApiModelProperty("是否部分还款，Y-是")
    protected String parRepaymentFlag;
}
