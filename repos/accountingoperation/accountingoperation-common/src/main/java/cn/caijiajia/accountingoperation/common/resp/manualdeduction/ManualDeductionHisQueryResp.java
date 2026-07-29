package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: Mr.Wang
 * @create: 2021-08-02 11:25
 **/

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = "人工扣款历史查询响应")
public class ManualDeductionHisQueryResp {

    @ApiModelProperty("当前页")
    private int currentPage;

    @ApiModelProperty("总条数")
    private long totalCount;

    @ApiModelProperty("总页数")
    private int totalPageSize;

    private List<ManualDeductionQueryBo> manualDeductionQueryBoList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class ManualDeductionQueryBo {

        @ApiModelProperty("客户号")
        private String customerNo;

        @ApiModelProperty("姓名")
        private String userName;

        @ApiModelProperty("手机号")
        private String mobileNo;

        @ApiModelProperty("扣款发起金额")
        private Integer deductAmount;

        @ApiModelProperty("扣款成功金额")
        private Integer deductSucessAmt;

        @ApiModelProperty("扣款方式")
        private String deductType;

        @ApiModelProperty("经办Id")
        private String createdBy;

        @ApiModelProperty("实际发起人ID")
        private String extraOperator;

        @ApiModelProperty("扣款订单信息")
        private List<OrderInfo> orderInfoList;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class OrderInfo {

        @ApiModelProperty("扣款时间")
        private Date createdAt;

        @ApiModelProperty("入账时间")
        private Date incomeDate;

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("资金方")
        private String bankName;

        @ApiModelProperty("扣款卡号")
        private String deductCardNo;

        @ApiModelProperty("所属银行")
        private String deductCardBank;

        @ApiModelProperty("扣款发起金额")
        private Integer deductAmount;

        @ApiModelProperty("扣款成功金额")
        private Integer deductSuccessAmt;

        @ApiModelProperty("交易流水号")
        private String bizSerial;

        @ApiModelProperty("通道")
        private String deductChannel;

        @ApiModelProperty("状态")
        private String status;

        @ApiModelProperty("失败原因")
        private String statusDesc;

    }

}
