package cn.caijiajia.accountingoperation.common.req.accountadjust.customer;

import cn.caijiajia.accountingoperation.common.constants.ConfirmScenceEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.AdjustExceedEnum;
import cn.caijiajia.accountingoperation.common.constants.adjust.RequestTypeEnum;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @description: 客户维度调账-发起工单Req
 * @author: xiajiyun
 * @createDate: 2022-11-10 5:40 下午
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StartWorkOrderReq {

    @ApiModelProperty("请求类型")
    public RequestTypeEnum requestType;
    @ApiModelProperty("经办人id")
    public Long handledId;

    @ApiModelProperty("可减免客户数量")
    private Integer canAdjustNum;
    @ApiModelProperty("已减免客户数量")
    private Integer paidAdjustNum;
    @ApiModelProperty("剩余减免客户数量")
    private Integer unpaidAdjustNum;

    @ApiModelProperty("额度使用率")
    private Integer adjustAmountRate;
    @ApiModelProperty("可减免额度")
    private Integer canAdjustAmount;
    @ApiModelProperty("使用中额度")
    private Integer usedAdjustAmount;

    @ApiModelProperty("已使用额度")
    private Integer paidAdjustAmount;
    @ApiModelProperty("剩余可用额度")
    private Integer availableAdjustAmount;

    @ApiModelProperty("订单最高可调减金额汇总")
    private Integer orderMaxAdjustAmount;
    @ApiModelProperty("客户最高可减免")
    private Integer uidMaxAdjustAmount;
//    @ApiModelProperty("客户最高可减免-贷后输出")
//    private Integer riskMaxAdjustAmount;

    @ApiModelProperty("推荐金额比例-贷后输出")
    private Integer riskAmountRate;
    @ApiModelProperty("调整范围")
    private AdjustExceedEnum adjustExceed;
    @ApiModelProperty("贷后输出对应调整范围的金额")
    private Integer riskExceedAmount;

    @ApiModelProperty("调账方向")
    public DirectionEnum adjustDirection;

    @ApiModelProperty("调整分类")
    public String adjustType;
    @ApiModelProperty("调账原因")
    private String adjustReason;
    @ApiModelProperty("本次调账金额")
    private Integer adjustTotalAmount;

    @ApiModelProperty("减免说明")
    private String description;
    @ApiModelProperty("附件上传文件路径")
    private List<String> annexPaths;
    @ApiModelProperty("附件来源")
    private String annexSource;

    @ApiModelProperty("约定期内（天）未还款自动调增")
    private Integer expireDayAutoAdjust;

    @ApiModelProperty("调整的订单列表")
    @Valid
    private List<AccountAdjustTrial> orderInfoList;

    @ApiModelProperty("业务流水号,RD会传")
    private String bizSerial;

    @ApiModelProperty("发单人")
    private String operator;

    @ApiModelProperty("实际操作人")
    private String realOperator;

    @Data
    public static class AccountAdjustTrial {

        @ApiModelProperty("订单号")
        private String orderNo;

        @ApiModelProperty("订单总息费")
        @NotNull(message = "订单总息费不能为空")
        private Integer feeTotal;

        @ApiModelProperty("订单最高可减免金额")
        private Integer maxAdjustAmount;

        @ApiModelProperty("订单减免金额")
        private Integer adjustAmount;

        @ApiModelProperty("订单剩余应还利息")
        @NotNull(message = "订单剩余应还利息不能为空")
        private Integer totalLeftFee;

        @ApiModelProperty("订单剩余应还罚息")
        @NotNull(message = "订单剩余应还罚息不能为空")
        private Integer totalLeftInterest;

        @ApiModelProperty("订单剩余应还违约金")
        @NotNull(message = "订单剩余应还违约金不能为空")
        private Integer totalLeftLateFee;

        @ApiModelProperty("订单剩余应还担保费")
        @NotNull(message = "订单剩余应还担保费不能为空")
        private Integer totalLeftWarrantyFee;

        @ApiModelProperty("订单剩余应还提前结清手续费")
        @NotNull(message = "订单剩余应还提前结清手续费不能为空")
        private Integer totalLeftEarlySettle;

        @ApiModelProperty("订单剩余应还资产管理咨询费")
        @NotNull(message = "订单剩余应还资产管理咨询费不能为空")
        private Integer totalLeftAmcFee;

        @ApiModelProperty("调整的分期信息")
        private List<PlanInfos> stagePlanInfoList;

        @ApiModelProperty("是否赋强公证")
        private ConfirmScenceEnum confirmScence;


        /**
         * 调整的分期信息
         */
        @Data
        public static class PlanInfos {

            @ApiModelProperty("分期号")
            private String stagePlanNo;

            @ApiModelProperty("分期逾期状态")
            private String exceedStatus;

            @ApiModelProperty("获取标")
            private String obtainedLabel;

            @ApiModelProperty("调整成分列表")
            private List<AdjustComponentInfo> adjustComponentInfos;
        }

        /**
         * 成分明细
         */
        @Data
        public static class AdjustComponentInfo {

            @ApiModelProperty("成分")
            private ComponentsEnum components;
            @ApiModelProperty("调整金额")
            private Integer amount;
            @ApiModelProperty("调整前剩余应还金额")
            private Integer leftAmount;
        }
    }
}
