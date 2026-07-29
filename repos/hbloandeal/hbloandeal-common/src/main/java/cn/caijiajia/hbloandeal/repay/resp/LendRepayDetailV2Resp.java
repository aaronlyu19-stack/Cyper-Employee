package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.repay.bo.AlertInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author hh～～
 * @Description：借款详情v2返回
 * @date 2024-01-23 19:13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendRepayDetailV2Resp {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 对客订单编号
     */
    private String cusOrderNo;

    /**
     * 订单状态
     */
    private String orderStatus;

    /**
     * 订单状态描述
     */
    private String orderStatusDesc;

    /**
     * 总期数
     */
    private Integer totalStage;

    /**
     * 资方bank
     */
    private String bank;

    /**
     * 资金包id
     */
    private String assetId;

    /**
     * 产品id
     */
    private String productCd;

    /**
     * 是否是协商还款的订单
     */
    private Boolean negotiateOrder;

    /**
     * 顶部借款信息展示字符串
     */
    private String topLendInfoStr;

    /**
     * 借款卡信息
     */
    private LendCardItem lendCardItem;

    /**
     * 主卡片待还信息
     */
    private MainCardPendingRepayInfo mainCardPendingRepayInfoItem;

    /**
     * 已使用优惠券栏位信息
     */
    private UsedCouponItem usedCouponItem;

    /**
     * 还款提醒
     */
    private RepayRemindItem repayRemindItem;

    /**
     * 还款计划
     */
    private List<RepayPlanInfo> repayPlanInfoItem;

    /**
     * 还款记录
     */
    private List<RepayLog> repayLogItem;

    /**
     * 底部按钮
     */
    private ButtomButton buttomButton;

    /**
     * 中部还款按钮引导信息
     */
    private MiddleRepayButtonInfoItem middleRepayButtonInfoItem;


    /**
     * 出让订单信息
     */
    private SoldOrderInfo soldOrderInfo;

    /**
     * 顶部跑马灯提示（通用结构）
     */
    private TopTips topTips;

    /**
     * 是否是不合作资方
     */
    private Boolean uncooperativeAsset = false;

    /**
     * 不合作资方弹窗提示信息
     */
    private String uncooperativeAssetTips;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MiddleRepayButtonInfoItem {

        /**
         * 栏位引导信息
         */
        private String itemGuideTips;

        /**
         * 栏位引导iconurl
         */
        private String itemGuideIconUrl;

        /**
         * 按钮名称
         */
        private String buttonName;

        /**
         * 点击去还款的分期号
         */
        private List<String> pendingRepayPlanNoList;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ButtomButton {

        /**
         * 按钮名称
         */
        private String buttonName;

        /**
         * 按钮类型
         */
        private String buttonType;

        /**
         * 是否吸底展示（默认 true）
         */
        private Boolean sticky;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayLog {

        /**
         * 还款状态
         */
        private String repayStatus;

        /**
         * 还款状态描述
         */
        private String repayStatusDesc;

        /**
         * 还款状态点击弹窗
         */
        private AlertInfo alertInfo;

        /**
         * 还款方式标题
         */
        private String repayMethodTitle;

        /**
         * 还款时间
         */
        private String repayTime;

        /**
         * 还款金额
         */
        private String repayAmtStr;

        /**
         * 返现金额tag
         */
        private String rebateAmtTag;

        /**
         * 还款金额详情信息
         */
        private RepayAmtDetails repayAmtDetails;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayAmtDetails {

        /**
         * 还款金额类目信息
         */
        private List<ItemContent> repayAmtItemList;

        /**
         * 返现金额详情
         */
        private RebateAmtDetails rebateAmtDetails;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemContent {

        /**
         * 类目名称
         */
        private String itemName;

        /**
         * 类目展示数据
         */
        private String itemValue;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RebateAmtDetails {

        /**
         * 返现金额描述信息
         */
        private String rebateAmtDesc;

        /**
         * 返现金额
         */
        private String rebateAmtStr;

        /**
         * 返现卡
         */
        private String rebateAmtCard;

        /**
         * 返现卡logo url
         */
        private String cardLogoUrl;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayPlanInfo {
        /**
         * 分期号
         */
        private String stagePlanNo;

        /**
         * 当前期数
         */
        private Integer stageNo;

        /**
         * 期数，第X期
         */
        private String stageStr;

        /**
         * 客户端用于计算金额
         */
        private Integer repayAmt;

        /**
         * 还款金额展示字符串
         */
        private String repayAmtStr;

        /**
         * 已付展示字符串
         */
        private String paidAmtStr;

        /**
         * 返现金额描述
         */
        private String rebateAmtDesc;

        /**
         * 还款日
         */
        private String repayDate;

        /**
         * 费用明细
         */
        private String feeDetailsDesc;

        /**
         * 当前分期还款状态
         */
        private String planRepayStatus;

        /**
         * 是否是当期
         */
        private Boolean currentStage;

        /**
         * 还款日tag
         */
        private String repayDateTag;

        /**
         * 优惠tag
         */
        private String discountTag;

        /**
         * 其他服务费说明
         */
        private String feeExplanation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayRemindItem {

        /**
         * 还款提醒提示
         */
        private String repayRemindMainTips;

        /**
         * 订单出让提示信息
         */
        private String orderSoldTips;

        /**
         * 逾期影响说明页面跳转链接
         */
        private String overdueInfluenceUrl;

        /**
         * 还款提醒添加提示信息
         */
        private String repayRemindAddTips;

        /**
         * 还款提醒添加icon
         */
        private String repayRemindIconUrl;

        /**
         * 轻资产放款资方联系方式
         */
        private String fundContactPhone;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UsedCouponItem {

        /**
         * 已使用优惠券描述
         */
        private String usedCouponDesc;

        /**
         * 已使用优惠券ids
         */
        private List<String> couponIds;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MainCardPendingRepayInfo {

        /**
         * 主标题
         */
        private String mainTitle;

        /**
         * 订单状态描述
         */
        private String orderStatusDesc;

        /**
         * 剩余总待还金额
         */
        private String totalPendingRepayAmt;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LendCardItem {

        /**
         * 卡类型
         */
        private String cardTypeDesc;

        /**
         * 银行卡logo url
         */
        private String bankLogoUrl;

        /**
         * 借款卡银行名称+短号
         */
        private String cardDesc;

    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopTips {

        /**
         * 提示文案
         */
        private String title;

        /**
         * 按钮文案，点击跳转合作机构详情页
         */
        private String buttonText;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SoldOrderInfo {

        /**
         * 受让方机构名称
         */
        private String soldTo;

        /**
         * 受让方机构 Code
         */
        private String soldToCode;

        /**
         * 出让时间
         */
        private String soldTime;

        /**
         * 联系电话（可为空）
         */
        private String contactPhone;

        /**
         * 是否支持线上还款
         */
        private Boolean supportOnlineRepay;

        /**
         * 信息符展示内容
         */
        private String soldDesc;

        /**
         * 最大可还金额（分）= 订单待还总金额 - 累计还款成功金额
         */
        private Integer maxRepayAmount;
    }

}
