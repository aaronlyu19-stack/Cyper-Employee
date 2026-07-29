package cn.caijiajia.hbloandeal.common.resp;

import cn.caijiajia.hbloandeal.common.bo.UnionLoanInsureDetail;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleInfo;
import cn.caijiajia.hbloandeal.repay.bo.AlertInfo;
import cn.caijiajia.hbloandeal.repay.enums.OrderDetailStatus;
import cn.caijiajia.tradecommon.tradebase.bo.ButtonInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * @ClassName LendRepayDetailBo
 * @Description 借还详情
 * @Author wangzhenbin
 * @Date 2019/7/2 2:28 PM
 * @Version 1.0
 **/
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "借还详情返回参数")
public class LendRepayDetailResp {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("订单Id")
    private String orderId;

    @ApiModelProperty("订单状态展示")
    private String orderStatusDesc;

    @ApiModelProperty("订单状态")
    private String orderStatus;

    @ApiModelProperty("是否协商还款订单")
    private Boolean isNegotiate;

    @ApiModelProperty("订单总期数")
    private Integer stageTotal;

    @ApiModelProperty("已还期数")
    private Integer repaidStage;

    @ApiModelProperty("订单编号、放款机构、受让机构...富文本数据")
    private List<OrderExtItem> orderExtList;

    @ApiModelProperty("最上块底部展示：借款金额、借款时间、逾期金额... key为标题 value为值")
    private List<OrderBaseItem> orderInfoList;

    @ApiModelProperty("提示性话术 如失败话术，降级话术展示块")
    private String promptContent;

    @ApiModelProperty("失败的情况，是否可以重新借款")
    private boolean reLend;

    @ApiModelProperty("重新借款的跳转Url")
    private String reLendUrl;

    @ApiModelProperty("立即还款按钮展示")
    private boolean canShowRepayButton;

    @ApiModelProperty("借款扩展相关：保险、付费会员信息 ")
    private List<LoanExtendInfo> loanExtendInfo;

    @ApiModelProperty("分期列表")
    private List<StagePlan> stagePlans;

    @ApiModelProperty("可用的付款方式")
    private List<String> availableThirdPay;

    @ApiModelProperty("借款卡信息")
    private LendCardContent lendCardContent;

    @ApiModelProperty("还款方式")
    private String selectWay;

    @ApiModelProperty("是否降级")
    private boolean downgrading;

    @ApiModelProperty("放款银行")
    private String bank;

    @ApiModelProperty("放款机构")
    private String assetId;

    @ApiModelProperty("底部跳转的内容块")
    private OtherContentBody otherContent;

    /** 结清减免，返现信息*/
    private EarlySettleInfo earlySettleInfo;

    @ApiModelProperty("联合贷保险信息信息")
    private UnionLoanInsureDetail unionLoanInsureDetail;

    @ApiModelProperty("联合贷保险信息描述")
    private String unionLoanInsureDesc;

    @ApiModelProperty("结清证明信息")
    private SettleCertificateInfo settleCertificateInfo;

    @ApiModelProperty("受让方")
    private String soldTo;

    @ApiModelProperty("合同链接")
    private OrderExtItem contactDetailLink;

    @ApiModelProperty("订单借款时间")
    private Date orderCreatedAt;

    /**
     * 灵活还款
     */
    @ApiModelProperty("灵活还款标签")
    private Boolean freeRepayTag;

    /**
     * productCd
     */
    @ApiModelProperty("productCd")
    private String productCd;



    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderExtItem {
        @ApiModelProperty("文案")
        private String context;
        @ApiModelProperty("链接")
        private String url;
        @ApiModelProperty
        private String desc;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OrderBaseItem {
        @ApiModelProperty("标题")
        private String title;
        @ApiModelProperty("文案")
        private String content;
        @ApiModelProperty("弹框内容")
        private AlertInfo alertInfo;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoanExtendInfo {

        @ApiModelProperty("文字描述")
        private String description;

        @ApiModelProperty("保险名字")
        private String insureName;

        @ApiModelProperty("支付状态")
        private String payStatus;

        @ApiModelProperty("IOS使用")
        private String desc;

        @ApiModelProperty("详情信息")
        private Detail detail;

        @Setter
        @Getter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class Detail {
            @ApiModelProperty("标题")
            private String title;
            @ApiModelProperty("信息列表")
            private String infoList;
        }

        public String getDesc() {
            if (this.desc == null) {
                return this.description;
            }
            return this.desc;
        }
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StagePlan {

        @ApiModelProperty("分期号")
        private String stagePlanNo;

        @ApiModelProperty("客户端用于计算金额")
        private Double repayAmount;

        @ApiModelProperty("客户端用于展示金额")
        private String repayAmountStr;

        @ApiModelProperty("客户端展示其他富文本内容，包括但不限于 违约金")
        private String statusExtContent;

        @ApiModelProperty("期数，第X期")
        private String stageStr;

        @ApiModelProperty("当前分期")
        private Integer stage;

        @ApiModelProperty("还款日")
        private String repaymentDate;

        @ApiModelProperty("文字型标签")
        private String tag;

        @ApiModelProperty("不可选类型，两种置灰，一种被锁，一种已还")
        private String cantSelectType;

        @ApiModelProperty("是否展示详情")
        private boolean canShowDetail = true;

        @ApiModelProperty("点击详情")
        private StagePlanDetailResp planDetail;

        @ApiModelProperty("点击详情")
        private OrderDetailStatus planRepayStatus;



        @Setter
        @Getter
        @Builder
        @AllArgsConstructor
        @NoArgsConstructor
        public static class StagePlanDetailResp {

            @ApiModelProperty("还款金额")
            private String amount;

            @ApiModelProperty("还款底部提示字段")
            private String bottomText;

            @ApiModelProperty("还款头部提示字段")
            private String topText;

            @ApiModelProperty("还款详情")
            private List<LendInfoResp> amountDetail;

            @Setter
            @Getter
            @Builder
            @AllArgsConstructor
            @NoArgsConstructor
            public static class LendInfoResp {

                @ApiModelProperty("客户端展示的标题文字")
                private String key;

                @ApiModelProperty("客户端标题对应的value")
                private String value;

                @ApiModelProperty("图片地址")
                private String imageIcon;
            }
        }
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendCardContent {

        @ApiModelProperty("借款卡类型")
        private String cardTypeTitle;

        @ApiModelProperty("借款卡银行Url")
        private String bankPicUrl;

        @ApiModelProperty("借款卡银行名称+短号")
        private String cardDesc;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OtherContentBody {

        @ApiModelProperty("标题")
        private String title;

        @ApiModelProperty("描述")
        private String describe;

        @ApiModelProperty("按钮信息")
        private ButtonInfo buttonInfo;
    }

    @Setter
    @Getter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SettleCertificateInfo {

        @ApiModelProperty("结清标题")
        private String settleCertificateTitle;

        @ApiModelProperty("结清跳转路径")
        private String settleCertificateUrl;
    }
}
