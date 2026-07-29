package cn.caijiajia.accountingoperation.common.req.repayreserve;

import cn.caijiajia.guardplus.common.page.PageQueryReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReserveInfoQueryReq extends PageQueryReq {

    @ApiModelProperty("用户姓名")
    private String userName;
    @ApiModelProperty("uid")
    private String uid;
    @ApiModelProperty("用户手机号")
    private String phoneNum;
    @ApiModelProperty("渠道")
    private String channel;
    @ApiModelProperty("开始时间")
    private Date startTime;
    @ApiModelProperty("结束时间")
    private Date endTime;
    @ApiModelProperty("订单号")
    private String orderNo;
    @ApiModelProperty("操作人")
    private String operator;
    @ApiModelProperty("类型 0代表当前预约成功的 1代表历史数据")
    private int type;
    @ApiModelProperty("预约状态")
    private List<String> reserveState;

    @ApiModelProperty("预约单号")
    private String reserveNo;

    @ApiModelProperty("线下还款工单号")
    private String offlineRepayWorkNo;

    @ApiModelProperty("调账工单号")
    private String accountAdjustWorkNo;
}
