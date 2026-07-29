package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.ResignButtonInfo;
import cn.caijiajia.hbloandeal.repay.bo.AmcPopupInfoBo;
import cn.caijiajia.hbloandeal.repay.bo.PostLoanResourceInfo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author hh～～
 * @Description：我的待还页面 v3
 * @date 2024-01-23 10:00
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MyPagePendingRepayV3Resp {

    /**
     * 顶部跑马灯提示区信息
     */
    private HeadTips headTips;

    /**
     * 顶部卡片信息
     */
    private TopCardInfo topCardInfo;

    /**
     * 账单列表
     */
    private AmcPopupInfoBo amcPopupInfo;

    /**
     * 其他服务费Tab内容
     */
    private AmcBillInfo amcBillInfo;

    /**
     * 账单列表
     */
    private List<BillInfo> billInfoList;

    /**
     * 无待还时的兜底信息
     */
    private NotHavePendingInfo notHavePendingInfo;

    /**
     * 重新签约话术
     */
    private ResignButtonInfo resignButtonInfo;

    /**
     * 贷后资源位信息
     */
    private PostLoanResourceInfo postLoanResourceInfo;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BillInfo {

        /**
         * 账单标题
         */
        private String billTitle;

        /**
         * 账单类型
         */
        private String billType;

        /**
         * api渠道名称
         */
        private String apiChannelName;
        /**
         * api渠道订单图标
         */
        private String apiIcon;
        /**
         * api渠道描述
         */
        private String apiDesc;

        /**
         * 灵活还款标签
         */
        private String freeRepayTagDesc;

        /**
         * 是否为灵活还款
         */
        private Boolean isFreeRepay;

        /**
         * 最近一个还款日
         */
        private Date firstRepayDate;

        /**
         * 订单轻重资产类型
         */
        private String assertType;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 当前账期还款信息列表
         */
        private List<BillRepayInfo> billRepayInfoList;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class BillRepayInfo {

        /**
         * 账单标题
         */
        private String billTitle;

        /**
         * 账单类型
         */
        private String billType;

        /**
         * 资方bank名称
         */
        private String assetBankName;

        /**
         * 资方bank logo
         */
        private String assetBankLogo;

        /**
         * 资方说明
         */
        private String assetTips;

        /**
         * 产品类型
         */
        private String productType;

        /**
         * 业务类型
         */
        private String businessType;

        /**
         * 还享花账期
         */
        private String billCycle;

        /**
         * 订单号
         */
        private String orderNo;

        /**
         * 期次号
         */
        private Integer stageNo;

        /**
         * 分期号
         */
        private String pendingNo;

        /**
         * 渠道
         */
        private String channel;

        /**
         * 当前账期还款信息
         */
        private String currentBillRepayInfo;

        /**
         * 还款金额
         */
        private Integer repayAmt;

        /**
         * 还款金额展示字符串
         */
        private String repayAmtStr;

        /**
         * 是否是协商还款
         */
        private Boolean negotiateRepay;

        /**
         * 还款日展示字符串
         */
        private String repayDayStr;

        /**
         * 还款日
         */
        private Date repayDate;

        /**
         * 还款状态
         */
        private String repayStatus;

        /**
         * 还款日期标签  今日 明日还款
         */
        private String repayDateTag;

        /**
         * 逾期天数标签
         */
        private String exceedDaysTag;

        /**
         * 灵活还款标签
         */
        private String freeRepayTagDesc;

        /**
         * 是否为灵活还款
         */
        private Boolean isFreeRepay;

        /**
         * 轻重类型
         */
        private String assertType;

        /**
         * 当前账期是否支持还款
         */
        private Boolean supportRepay;

        /**
         * 还款按钮不可用说明
         */
        private String repayButtonUnSupportExplain;

        /**
         * 是否是不合作资方
         */
        private Boolean uncooperativeAsset = false;

        /**
         * 返现描述
         */
        private String rebateDesc;

        /**
         * 已还金额
         */
        private String hadRepayAmtStr;

        /**
         * 已还金额说明
         */
        private String hadRepayAmtExplain;

        /**
         * 分期状态
         */
        private String planStatus;

        /**
         * 是否需要支付
         */
        private Boolean supportPay = false;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TopCardInfo {

        /**
         * 总待还笔数
         */
        private Integer pendingRepayCnt;

        /**
         * 总待还笔数
         */
        private String pendingRepayCntStr;

        /**
         * 总待还金额
         */
        private Integer pendingRepayTotalAmt;

        /**
         * 总待还金额展示字符串
         */
        private String pendingRepayTotalAmtStr;

        /**
         * 批扣提示说明
         */
        private String deductTips;

        /**
         * 查询失败提示
         */
        private String queryFailTips;

        /**
         * 查询失败说明
         */
        private String queryFailExplain;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class HeadTips {

        /**
         * 公告内容
         */
        private String content;

        /**
         * 条目数量
         */
        private Integer totalNumber;

        /**
         * 埋点
         */
        private String trackName;

        /**
         * 跳转的链接
         */
        private String link;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotHavePendingInfo {
        @ApiModelProperty("无待还时的按钮信息")
        private NotHavePendingButtonBo notHavePendingButtonBo;

        @ApiModelProperty("无待还时的提示信息")
        private String notHavePendingMsg;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class NotHavePendingButtonBo {
        /**
         * 按钮描述
         */
        private String text;

        /**
         * 按钮跳转路径
         */
        private String url;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AmcBillInfo {

        /**
         * 账单列表
         */
        private List<BillInfo> billInfoList;

        /**
         * 顶部卡片信息
         */
        private TopCardInfo topCardInfo;

        /**
         * AMC其他服务费标签：待支付
         */
        private String amcTabTag;

    }
}
