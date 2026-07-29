package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @author shehong
 * @date 2019/7/18
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "我的账单：30待还/总待还请求参数")
public class PendingRepayInfoResp {

    @ApiModelProperty("我的账单-还款详情")
    private List<PendingRepayment> pendingRepayment;

    @ApiModelProperty("用户状态")
    private String userStatus;

    @ApiModelProperty("按钮名称")
    private String buttonName;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingRepayment{

        @ApiModelProperty("我的账单-待还款详情列表")
        private List<RepaymentGroups> repaymentGroups;

        @ApiModelProperty("我的账单-页面标题：30日内待还/总待还")
        private String repaymentName;

        @ApiModelProperty("我的账单-页面类型：THIRTY_DAY/TOTAL")
        private String repaymentType;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentGroups{

        @ApiModelProperty("tab标题：借现金/还信用卡..")
        private String groupName;

        @ApiModelProperty("tab对应业务总待还金额")
        private String repaymentAmount;

        @ApiModelProperty("还款中金额描述")
        private String repayingAmountDesc;

        @ApiModelProperty("待还款订单列表")
        private List<RepaymentItems> repaymentItems;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentItems{

        @ApiModelProperty("每期的待还金额")
        private Integer amount;

        @ApiModelProperty("每期的待还金额描述")
        private String amountStr;

        @ApiModelProperty("创建时间")
        private String createdAt;

        @ApiModelProperty("用户订单编号")
        private String cusOrderNo;

        @ApiModelProperty("订单ID")
        private String orderId;

        @ApiModelProperty("借款详情")
        private String orderInfo;

        @ApiModelProperty("订单编号")
        private String orderNo;

        @ApiModelProperty("提醒")
        private String remindInfo;

        @ApiModelProperty("业务类型")
        private String businessType;

        @ApiModelProperty("是否置灰")
        private boolean gray;

        @ApiModelProperty("详细URL")
        private String detailUrl;

        @ApiModelProperty("资金方")
        private String fundParty;

        @ApiModelProperty("渠道")
        private String channel;

        @ApiModelProperty("提示文案")
        private String promptContent;

        @ApiModelProperty("项目类型")
        private String productType;

        @ApiModelProperty("颜色")
        private ColorVO deductType;

        @ApiModelProperty("账期号")
        private String billCycle;

        private Boolean zaimiNewFlag;
    }


    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ColorVO {

        @ApiModelProperty("颜色")
        private String color;

        @ApiModelProperty("色值")
        private Object value;
    }
}
