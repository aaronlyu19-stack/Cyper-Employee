package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RefundStatus;
import cn.caijiajia.repayengine.common.enums.RefundType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "提前结清还款返现记录查询响应定义")
public class RefundBillVo {
    @ApiModelProperty("还款申请流水号[repayengine生成]")
    private String repayApplyNo;

    @ApiModelProperty("还款单流水号[repayengine生成]")
    private String repayentBillNo;

    @ApiModelProperty("返现单流水号[repayengine生成]")
    private String refundBillNo;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("订单编号")
    private String stageOrderNo;

    @ApiModelProperty("返现类型")
    private RefundType refundType;

    @ApiModelProperty("返现金额-以分为单位")
    private Integer refundAmount;

    @ApiModelProperty("实时返现开关-来自资金配置中心")
    private String refundSwitch;

    @ApiModelProperty("返现状态")
    private RefundStatus refundStatus;

    @ApiModelProperty("返现描述")
    private String refundDesc;

    @ApiModelProperty("订单结清时间")
    private Date payOffDatetime;

    @ApiModelProperty("返现发起时间")
    private Date refundSubmitDatetime;

    @ApiModelProperty("返现结束时间")
    private Date refundResultDatetime;

    @ApiModelProperty("资方")
    private String assetBank;

    @ApiModelProperty("资方Id")
    private String assetId;

    @ApiModelProperty("返现支付类型")
    private PayType payType;

    @ApiModelProperty("返现账户号")
    private String cardNo;

    @ApiModelProperty("返现出款流水号")
    private String incomeSerialNo;

    @ApiModelProperty("X-贯穿逾期返现金额")
    private Integer refundXamount;

    @ApiModelProperty("Y-贯穿逾期返现金额")
    private Integer refundYamount;

    @ApiModelProperty("返现扩展字段-json格式")
    private String extInfo;
}
