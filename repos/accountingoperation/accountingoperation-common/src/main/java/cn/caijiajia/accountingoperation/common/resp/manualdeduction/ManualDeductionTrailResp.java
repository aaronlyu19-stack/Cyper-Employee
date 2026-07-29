package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description:人工扣款试算响应
 * @author: moruihai
 * @create: 2021-08-02 11:12
 **/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel(description = "人工扣款试算响应")
public class ManualDeductionTrailResp {

    @ApiModelProperty("订单集合")
    private List<OrderInfo> orderInfoList;

    @ApiModelProperty("扣款金额")
    private Integer deductAmount;

    /**
     * 最小扣款金额
     * 单位：分
     * 根据操作人所属部门配置动态获取，默认 1000 分（10 元）
     */
    @ApiModelProperty("最小扣款金额-单位分")
    private Integer minDeductAmount;

    @ApiModelProperty("应还欠款金额")
    private Integer leftTotalAmount;

    @ApiModelProperty("应还本金")
    private Integer leftPrincipal;

    @ApiModelProperty("应还手续费")
    private Integer leftFee;

    @ApiModelProperty("应还担保费")
    private Integer leftWarrantyFee;

    @ApiModelProperty("应还提前结清手续费")
    private Integer leftEarlySettleFee;

    @ApiModelProperty("应还违约金")
    private Integer leftLateFee;

    @ApiModelProperty("应还罚息")
    private Integer leftPentyFee;

    @ApiModelProperty("应还复利")
    private Integer leftCompFee;

    @ApiModelProperty("应还资产管理咨询费")
    private Integer leftAmcFee;

    @ApiModelProperty("卡列表")
    private List<CardVo> cardVoList;

    @ApiModelProperty("操作人员所属组，customer：客服，collection：催收，other: 其他")
    private String operatorGroup;

    @ApiModelProperty("是否可以部分还款，Y:可以，N:不可以")
    private String canPartDeduct;

    @ApiModelProperty("扣款卡号是否可以为空，Y:可以，N:不可以")
    private String cardNumberBeEmpty;

    @ApiModelProperty("结果是否成功")
    @Builder.Default
    private boolean result = true;

    @ApiModelProperty("错误信息")
    private String msg;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class OrderInfo {

        @ApiModelProperty("试算日期")
        private Date trailDate;

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("扣款卡号")
        private String defaultDebitCardNo;

        @ApiModelProperty("扣款卡Id")
        private String defaultDebitCardId;

        @ApiModelProperty("订单类型")
        private String businessType;

        @ApiModelProperty("渠道")
        private String channel;

        @ApiModelProperty("资金方")
        private String bankName;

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

        @ApiModelProperty("罚息")
        private Integer leftPentyFee;

        @ApiModelProperty("复利")
        private Integer leftCompFee;

        @ApiModelProperty("资产管理咨询费")
        private Integer leftAmcFee;

        @ApiModelProperty("合计")
        private Integer totalLeftAmount;

        @ApiModelProperty("分期列表")
        private List<PlanInfo> planInfoList;

        @ApiModelProperty("逾期状态")
        private String orderOverDueStage;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class PlanInfo {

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

        @ApiModelProperty("罚息")
        private Integer leftPentyFee;

        @ApiModelProperty("复利")
        private Integer leftCompFee;

        @ApiModelProperty("资产管理咨询费")
        private Integer leftAmcFee;

        @ApiModelProperty("合计")
        private Integer totalLeftAmount;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ToString
    public static class CardVo {

        @ApiModelProperty("卡号")
        private String cardNo;

        @ApiModelProperty("卡Id")
        private String cardId;

        @ApiModelProperty("是否默认卡")
        private Boolean defaultDebitCard;
    }
}
