package cn.caijiajia.accountingoperation.common.resp.accountadjust.customer;

import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @description: 客户订单-查询Resp
 * @author: xiajiyun
 * @createDate: 2022-11-07 5:00 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class QueryCustomerOrderInfoResp {

    @ApiModelProperty("用户最高可调减金额")
    private Integer uidMaxAdjustAmount;

    @ApiModelProperty("订单最高可调减金额汇总")
    private Integer orderMaxAdjustAmount;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("约定期内（天）未还款自动调增")
    private Integer expireDayAutoAdjust;

    @ApiModelProperty("推荐金额比例")
    private Integer riskAmountRate;

    @ApiModelProperty("调整范围对应的金额")
    private Integer riskExceedAmount;

    @ApiModelProperty("订单信息")
    private List<OrderInfoResp> orderInfoList;

    @ApiModelProperty("是否包含逾期订单")
    private Boolean containExceedPlan;

    /**
     * 订单信息
     */
    @Data
    public static class OrderInfoResp {

        @ApiModelProperty("订单号")
        private String orderNo;
        @ApiModelProperty("资金方-中文")
        private String bankName;
        @ApiModelProperty("资金包")
        private String assetId;

        @ApiModelProperty("订单逾期状态")
        private String orderOverDueStatus;

        @ApiModelProperty("订单借款时间")
        private Date applyTime;
        @ApiModelProperty("订单产品类型：ORDER-订单制，STMT-账单制")
        private String orderType;
        @ApiModelProperty("总息费")
        private Integer feeTotal;

        @ApiModelProperty("订单最高可减免")
        private Integer maxAdjustAmount;
        @ApiModelProperty("订单减免金额")
        private Integer adjustAmount;
        @ApiModelProperty("订单剩余应还总利息")
        private Integer totalLeftFee;
        @ApiModelProperty("订单剩余应还总担保费")
        private Integer totalLeftWarrantyFee;

        @ApiModelProperty("订单剩余应还总提前结清手续费")
        private Integer totalLeftPrepaymentFee;
        @ApiModelProperty("订单剩余应还总违约金")
        private Integer totalLeftLateFee;
        @ApiModelProperty("订单剩余应还总罚息")
        private Integer totalLeftInterest;
        @ApiModelProperty("订单剩余应还总资产管理咨询费")
        private Integer totalLeftAmcFee;

        @ApiModelProperty("订单剩余应还总本金")
        private Integer totalLeftPrincipal;
        @ApiModelProperty("分期列表")
        private List<StagePlanInfoResp> stagePlanInfoList;
    }

    /**
     * 分期列表
     */
    @Data
    public static class StagePlanInfoResp {

        @ApiModelProperty("期数")
        private String stageNo;
        @ApiModelProperty("分期计划号")
        private String stagePlanNo;
        @ApiModelProperty("分期逾期状态")
        private String exceedStatus;

        @ApiModelProperty("获取标")
        private String obtainedLabel;
        @ApiModelProperty("分期成分明细列表（剩余应还）")
        private List<PreAdjustComponentInfo> preAdjustComponentInfos;
        @ApiModelProperty("调整前剩余应还金额")
        private Integer leftAmount;

        @ApiModelProperty("调账成分明细（调整金额）")
        private List<AdjustComponentInfo> adjustComponentInfos;

        @ApiModelProperty("调账后成分明细（调整后应还）")
        private List<PostAdjustComponentInfo> postAdjustComponentInfos;
    }


    /**
     * 分期成分明细（剩余应还）
     */
    @Data
    public static class PreAdjustComponentInfo {

        @ApiModelProperty("成分")
        private ComponentsEnum components;
        @ApiModelProperty("调整前剩余应还金额")
        private Integer leftAmount;
        @ApiModelProperty("该成份已调减金额")
        private Integer downAmount;
    }

    /**
     * 调账成分明细（调整金额）
     */
    @Data
    public static class AdjustComponentInfo {

        @ApiModelProperty("成分")
        private ComponentsEnum components;
        @ApiModelProperty("调整前剩余应还金额")
        private Integer amount;
        @ApiModelProperty("调账方向，DOWN:调减；UP：调增")
        private String direction;
    }

    /**
     * 调账后成分明细（调整后应还）
     */
    @Data
    public static class PostAdjustComponentInfo {

        @ApiModelProperty("成分")
        private ComponentsEnum components;
        @ApiModelProperty("调整后金额")
        private Integer amount;
    }


}
