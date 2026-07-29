package cn.caijiajia.hbloandeal.repay.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * 类的功能
 *
 * @author hh～～
 * @date 2022/3/4 上午11:18
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页")
public class H5MyPendingPageResp {

    @ApiModelProperty("头部区域信息")
    private HeadRegionInfo headRegionInfo;

    @ApiModelProperty("中部区域信息")
    private MiddleRegionInfo middleRegionInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HeadRegionInfo {

        @ApiModelProperty("全部待还剩余金额")
        private Integer totalLeftAmount;

        @ApiModelProperty("待还金额文本")
        private String pendingAmountStr;

        @ApiModelProperty("总待还订单数 ")
        private Integer countRepayOrder;

        @ApiModelProperty("还款规则提示")
        private String repayRuleTips;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MiddleRegionInfo {

        private List<PendingDetailCard> pendingDetailCards;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PendingDetailCard {

        @ApiModelProperty("业务类型")
        private String businessType;

        /**
         * 分期/订单/账单剩余应还金额
         */
        @ApiModelProperty("金额信息")
        private String leftAmountStr;

        /**
         * 分期/订单/账单剩余应还金额
         */
        @ApiModelProperty("金额")
        private Integer leftAmount;

        /**
         * 非账单制:展示借款成功日期,借款日xxxx.xx.xx
         */
        @ApiModelProperty("借款日信息")
        private String lendDate;

        /**
         * 借款产品+借款金额
         */
        @ApiModelProperty("借款情况")
        private String lendDesc;

        @ApiModelProperty("期次情况")
        private String pendingRepayDesc;

        @ApiModelProperty("订单编号")
        private String orderNo;

        @ApiModelProperty("待还业务编号")
        private String pendingNo;

        /**
         * 产品
         */
        @ApiModelProperty("还款日，用来排序")
        private Date tradeDate;


        @ApiModelProperty("特殊标签")
        private List<MyPendingPageResp.RepaySpecialTag> specialTags;

        @ApiModelProperty("分期详情")
        private List<MyPendingPageResp.PendingPlanDetail> pendingDetails;
    }
}
