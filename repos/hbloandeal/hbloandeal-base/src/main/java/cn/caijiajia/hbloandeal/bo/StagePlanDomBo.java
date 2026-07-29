package cn.caijiajia.hbloandeal.bo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

@ApiModel(description = "订单分期查询返回")
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class StagePlanDomBo {
        @ApiModelProperty("uid")
        private String uid;

        @ApiModelProperty("订单号")
        private String OrderNo;

        @ApiModelProperty("资金方")
        private String assetBank;

        @ApiModelProperty("总分期")
        private Integer totalStage;

        @ApiModelProperty("账户类型")
        private String accountType;

        @ApiModelProperty("是否降级")
        private boolean downGrading;

        @ApiModelProperty("资金产品编号")
        private String assetProductId;

        @ApiModelProperty("产品")
        private String product;

        @ApiModelProperty("首息日")
        private Date firstInterestDate;

        @ApiModelProperty("订单创建时间")
        private Date orderCreatedAt;

        @ApiModelProperty("订单本金")
        private Integer orderPrincipal;

        @ApiModelProperty("按订单号的分期集合")
        private List<StagePlanDom> stagePlanDomList;

        @ApiModelProperty("订单状态")
        private String orderStatus;


        @Setter
        @Getter
        @NoArgsConstructor
        public static class StagePlanDom {
                @ApiModelProperty("uid")
                private String uid;

                @ApiModelProperty("订单号")
                private String orderNo;

                @ApiModelProperty("分期号")
                private String planNo;

                @ApiModelProperty("资金方")
                private String assetBank;

                @ApiModelProperty("资金产品编号")
                private String assetProductId;

                @ApiModelProperty("总分期")
                private Integer totalStage;

                @ApiModelProperty("当前分期")
                private Integer currStage;

                @ApiModelProperty("还款日期")
                private Date repayDate;

                @ApiModelProperty("本金")
                private Integer principal;

                @ApiModelProperty("总金额,含已还")
                private Integer amount;

                @ApiModelProperty("总剩余还款金额")
                private Integer leftAmount;

                @ApiModelProperty("手续费(利息)")
                private Integer fee;

                @ApiModelProperty("滞纳金")
                private Integer lateFee;

                @ApiModelProperty("罚息")
                private Integer interest;

                @ApiModelProperty("分期状态")
                private String planStatus;

                @ApiModelProperty("账户类型")
                private String accountType;

                @ApiModelProperty("减利息数")
                private Integer reduceInterestAmount;

                @ApiModelProperty("是否降级")
                private boolean downGrading;

                @ApiModelProperty("首息日")
                private Date firstInterestDate;

                @ApiModelProperty("订单创建时间")
                private Date orderCreatedAt;

                @ApiModelProperty("订单本金")
                private Integer orderPrincipal;

                @ApiModelProperty("订单剩余应还金额")
                private Integer orderAmount;

                @ApiModelProperty("订单提前结清手续费")
                private Integer orderEarlySettleFee;

        }

}
