package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.ButtonBo;
import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.common.resp.LendRepayDetailResp;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * @program: hbloandeal
 * @description: 我的待还页
 * @author: chenxinxin
 * @create: 2020-07-21 14:53
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "我的待还页")
public class MyPendingPageResp {

    @ApiModelProperty("用户状态")
    private String userStatus;

    @ApiModelProperty("全部待还剩余金额")
    private Integer totalLeftAmount;

    @ApiModelProperty("按钮信息")
    private ButtonBo buttonBo;

    @ApiModelProperty("待还概览")
    private PendingViewArea pendingViewArea;

    @ApiModelProperty("待还明细")
    private PendingDetailArea pendingDetailArea;

    @ApiModelProperty("提示区域")
    private HeadTip headTip;

    @ApiModelProperty("提示信息")
    private String pendingMsg;

    @ApiModelProperty("重新签约话术")
    private ResignButtonInfo resignButtonInfo;

    @ApiModelProperty("还款按钮不展示")
    private boolean submitDisable;

    @ApiModelProperty("资方订单加载失败弹窗")
    private ConfirmInfo confirmInfo;

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ConfirmInfo {
        @ApiModelProperty("弹窗提示文案")
        private String message;

        @ApiModelProperty("弹窗标题")
        private String title;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "待还概览区域")
    public static class PendingViewArea {

        @ApiModelProperty("头部话术")
        private String headDesc;

        @ApiModelProperty("待还金额")
        private Integer pendingAmount;

        @ApiModelProperty("总待还金额")
        private Integer totalAmount;

        @ApiModelProperty("待还金额文本")
        private String pendingAmountStr;

        @ApiModelProperty("待还记录数")
        private Integer totalNumber;

        @ApiModelProperty("其他待还按钮列表")
        private List<PendingChangeButton> pendingChangeButtons;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        @ApiModel(description = "其他待还按钮")
        public static class PendingChangeButton {

            @ApiModelProperty("按钮话术")
            private String desc;

            @ApiModelProperty("按钮标识")
            private String repaymentType;
        }
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @ApiModel(description = "待还详情区域")
    public static class PendingDetailArea {

        @ApiModelProperty("未加载订单信息")
        private Set<String> unloadOrders;

        @ApiModelProperty("未加载分期信息")
        private Set<String> unloadPlans;

        @ApiModelProperty("我的账单-页面标题：30日内待还/总待还")
        private String repaymentName;

        @ApiModelProperty("我的账单-页面类型：SEVEN_DAY/THIRTY_DAY/TOTAL")
        private String repaymentType;

        @ApiModelProperty("我的账单-待还款详情列表")
        private List<PendingDetailCard> pendingDetailCards;

        @ApiModelProperty("账单只查看标记")
        private Boolean pendingReadOnly;

        @ApiModelProperty("是否还有下一页")
        private Boolean hasMore;

        @ApiModelProperty("待还总笔数")
        private Integer pendingTotalNum;

        @Data
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        @ApiModel(description = "待还卡片")
        public static class PendingDetailCard {

            @ApiModelProperty("业务类型")
            private String businessType;

            @ApiModelProperty("待还业务编号")
            private String pendingNo;

            @ApiModelProperty("待还类型")
            private String pendingRepaymentType;

            @ApiModelProperty("用户订单编号")
            private String cusOrderNo;

            @ApiModelProperty("订单编号")
            private String orderNo;

            @ApiModelProperty("期次号")
            private Integer stageNo;

            @ApiModelProperty("账期号")
            private String billCycle;

            @ApiModelProperty("是否再米")
            private Boolean zaimiFlag;

            /**
             * 借款产品+借款金额
             */
            @ApiModelProperty("借款情况")
            private String lendDesc;
            /**
             * 点击借款订单条
             * 分期制的订单跳转至借款详情页
             * 还享花账期制的订单跳转至还享花账单页
             */
            @ApiModelProperty("借款详情Link")
            private String lendDetailLink;

            /**
             * 非账单制【剩余期数】+【订单总期数】
             * DCP:展示当月账单 -> xxxx年x月账单
             */
            @ApiModelProperty("期数信息")
            private String stageDesc;

            /**
             * 非账单制:展示借款成功日期,借款日xxxx.xx.xx
             * DCP账单:展示账单周期，2020.06.01-2020.06.30
             */
            @ApiModelProperty("借款日信息")
            private String lendDate;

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
             * 已还{分期/订单/账单实还金额}
             */
            @ApiModelProperty("部分还款说明")
            private String partialRepayTips;

            @ApiModelProperty("是否置灰")
            private boolean gray;

            @ApiModelProperty("置灰说明")
            private String grayTips;

            @ApiModelProperty("特殊标签")
            private List<RepaySpecialTag> specialTags;

            @ApiModelProperty("分期详情")
            private List<PendingPlanDetail> pendingDetails;

            @ApiModelProperty("分期还款金额提示")
            private String stageAmountTipConfig;

            @ApiModelProperty("总期数")
            private Integer totalStage;

            @ApiModelProperty("资金方")
            private String fundParty;

            /**
             * 随借随还标签仅在全部待还展示
             */
            @ApiModelProperty("随借随还标签")
            private Boolean anyRepayTag;

            /**
             * 灵活还款
             */
            @ApiModelProperty("灵活还款标签")
            private Boolean freeRepayTag;

            /**
             * 灵活还款弹窗文案
             */
            @ApiModelProperty("灵活还款弹窗文案")
            private String freeRepayConfirmDesc;

            /**
             * 分期或订单是否还款失败
             */
            @ApiModelProperty("分期或订单是否还款失败")
            private Boolean failedFlag;

            /**
             * 产品
             */
            @ApiModelProperty("产品")
            private String productType;

            /**
             * 产品
             */
            @ApiModelProperty("还款日，用来排序")
            private Date tradeDate;

            /**
             * @see cn.caijiajia.lendengine.common.constant.AssetTypeEnum
             */
            @ApiModelProperty("订单资产类型")
            private String assertType;

            @ApiModelProperty("api订单渠道名称")
            private String apiChannelName;

            @ApiModelProperty("api渠道图标")
            private String apiIcon;

            @ApiModelProperty("api渠道对客描述")
            private String apiDesc;

            @ApiModelProperty("协商还款标识")
            private Boolean isNegotiate;

        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "特殊标签")
    public static class RepaySpecialTag {

        @ApiModelProperty("标签文本")
        private String desc;

        /**
         * left / right
         * left 标签放在左边
         * right 标签放在右边
         * up 标签放上边， 还款日期
         * 订单状态相关的，标示在卡片右侧，包括：今日还款、已逾期x天、已转让
         * 与还款操作相关的，标示在卡片左侧，包括：还款处理中、还款失败、随借随还-已减免利息
         */
        @ApiModelProperty("标签类型")
        private String type;

        @ApiModelProperty("icon提示文案")
        private String detail;

        @ApiModelProperty("标签状态")
        private String status;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "分期详情")
    public static class PendingPlanDetail {

        @ApiModelProperty("标签文本")
        private String desc;

        @ApiModelProperty("标记")
        private RepaySpecialTag tag;

        @ApiModelProperty("订单编号")
        private String orderNo;

        @ApiModelProperty("待还业务编号")
        private String pendingNo;

        @ApiModelProperty("还享花期次")
        private String billCycle;

        @ApiModelProperty("待还期次日期")
        private String pendingRepayDate;

        @ApiModelProperty("还款日，用来排序")
        private Date tradeDate;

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


        @ApiModelProperty("是否置灰")
        private boolean gray;

        @ApiModelProperty("置灰说明")
        private String grayTips;

        @ApiModelProperty("期次号")
        private Integer stageNo;

        @ApiModelProperty("还款详情")
        private List<LendRepayDetailResp.StagePlan.StagePlanDetailResp.LendInfoResp> amountDetail;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel(description = "头部对象")
    public static class HeadTip {

        @ApiModelProperty("公告内容")
        private String content;

        @ApiModelProperty("条目数量")
        private Integer totalNumber;

        @ApiModelProperty("埋点")
        private String trackName;

        @ApiModelProperty("跳转的链接")
        private String link;
    }


}

