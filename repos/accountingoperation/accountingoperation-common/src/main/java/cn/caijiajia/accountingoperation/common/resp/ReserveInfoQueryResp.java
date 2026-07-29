package cn.caijiajia.accountingoperation.common.resp;


import cn.caijiajia.accountingoperation.common.constants.ReserveStatusEnum;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.sunline.cls.param.enums.TradeType;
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
public class ReserveInfoQueryResp {

    @ApiModelProperty("预约信息")
    private List<ReserveInfo> reserveInfos;
    @ApiModelProperty("总条数")
    private long totalCount;
    @ApiModelProperty("总页数")
    private int totalPages;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ReserveInfo {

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
        @ApiModelProperty("是否调账")
        private String isAdjustAccount;
        @ApiModelProperty("应还金额")
        private Integer amount;
        @ApiModelProperty("实还金额")
        private Integer repayAmount;
        @ApiModelProperty("备注")
        private String remark;
        @ApiModelProperty("操作人")
        private String operator;
        @ApiModelProperty("调账工单号")
        private String adjustWorkOrderNo;
        @ApiModelProperty("线下还款工单号")
        private String offlineRepayWorkOrderNo;
        @ApiModelProperty("调账BPM工单号")
        private String adjustBpmNo;
        @ApiModelProperty("入账时间")
        private Date incomeTime;
        @ApiModelProperty("失败原因")
        private String failMsg;
        @ApiModelProperty("是否部分还款，Y-是")
        protected String parRepaymentFlag;
        @ApiModelProperty("预约处理状态")
        private ReserveStatusEnum reserveStatus;
        @ApiModelProperty("交易类型")
        private TradeType tradeTypeEnum;

    }
}
