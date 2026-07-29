package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款查询响应接口
 * @author: Mr.Wang
 * @create: 2021-08-02 10:08
 **/
@Data
@ApiModel(description = "人工扣款查询响应")
public class ManualDeductInfoQueryResp {

    @ApiModelProperty("客户号")
    private String customerNo;

    @ApiModelProperty("姓名")
    private String userName;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("手机号")
    private String mobileNo;

    @ApiModelProperty("本金")
    private Integer leftPrincipal;

    @ApiModelProperty("手续费")
    private Integer leftFee;

    @ApiModelProperty("担保费")
    private Integer leftWarrantyFee;

    @ApiModelProperty("提前结清手续费")
    private Integer leftEarlySettleFee;

    @ApiModelProperty("违约金")
    private Integer leftLateFee;

    @ApiModelProperty("资产咨询顾问服务费")
    private Integer leftAmcFee;

    @ApiModelProperty("罚息")
    private Integer leftPentyFee;

    @ApiModelProperty("复利")
    private Integer leftCompFee;

    @ApiModelProperty("总金额")
    private Integer totalLeftAmount;

    @ApiModelProperty("查询标签，O-逾期查询，A-结清查询")
    private String deductTag;

    @ApiModelProperty("订单集合")
    private List<OrderInfo> orderInfoList;

    @Data
    public static class OrderInfo{

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("扣款卡号")
        private String defaultDebitCardNo;

        @ApiModelProperty("扣款卡Id")
        private String defaultDebitCardId;

        @ApiModelProperty("订单类型")
        private String businessType;

        @ApiModelProperty("资金方")
        private String bankName;

        @ApiModelProperty("渠道")
        private String channel;

        @ApiModelProperty("渠道编码")
        private String channelCode;

        @ApiModelProperty("逾期状态")
        private String orderOverDueSatge;

        @ApiModelProperty("本金")
        private Integer leftPrincipal;

        @ApiModelProperty("手续费")
        private Integer leftFee;

        @ApiModelProperty("担保费")
        private Integer leftWarrantyFee;

        @ApiModelProperty("提前结清手续费")
        private Integer leftEarlySettleFee;

        @ApiModelProperty("违约金")
        private Integer leftLateFee;

        @ApiModelProperty("资产咨询顾问服务费")
        private Integer leftAmcFee;

        @ApiModelProperty("罚息")
        private Integer leftPentyFee;

        @ApiModelProperty("复利")
        private Integer leftCompFee;

        @ApiModelProperty("总金额")
        private Integer totalLeftAmount;

        @ApiModelProperty("分期列表")
        private List<PlanInfo> planInfoList;

        @ApiModelProperty("存在扣款中分期")
        private String thirdPayingOrder;

        @ApiModelProperty("放款时间")
        private Date loanDate;

    }

    @Data
    public static class PlanInfo{

        @ApiModelProperty("期数")
        private Integer stageNo;

        @ApiModelProperty("分期计划号")
        private String stagePlanNo;

        @ApiModelProperty("到期日")
        private Date pmtDueDate;

        @ApiModelProperty("逾期状态")
        private String planOverDueStage;

        @ApiModelProperty("获取标")
        private String obtainTag;

        @ApiModelProperty("本金")
        private Integer leftPrincipal;

        @ApiModelProperty("手续费")
        private Integer leftFee;

        @ApiModelProperty("担保费")
        private Integer leftWarrantyFee;

        @ApiModelProperty("提前结清手续费")
        private Integer leftEarlySettleFee;

        @ApiModelProperty("违约金")
        private Integer leftLateFee;

        @ApiModelProperty("资产咨询顾问服务费")
        private Integer leftAmcFee;

        @ApiModelProperty("罚息")
        private Integer leftPentyFee;

        @ApiModelProperty("复利")
        private Integer leftCompFee;

        @ApiModelProperty("总金额")
        private Integer totalLeftAmount;

        @ApiModelProperty("分期逾期状态, O:逾期，U:未到期")
        private String isOverDue;

    }

}
