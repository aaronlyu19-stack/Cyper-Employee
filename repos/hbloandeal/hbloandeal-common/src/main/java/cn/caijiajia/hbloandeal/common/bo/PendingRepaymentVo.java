package cn.caijiajia.hbloandeal.common.bo;

import lombok.*;

import java.util.List;

/**
 * Created by zhangzhiwei on 17/8/15.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PendingRepaymentVo {

    private List<PendingRepayment> pendingRepayment;

    private String userStatus;

    private String buttonName;

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingRepayment{

        private List<RepaymentGroups> repaymentGroups;

        private String repaymentName;

        private String repaymentType;

    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentGroups{

        private String groupName;

        private String repaymentAmount;

        /**还款中金额描述*/
        private String repayingAmountDesc;

        private List<RepaymentItems> repaymentItems;
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentItems{

        private Integer amount;

        private String amountStr;

        private String createdAt;

        private String cusOrderNo;

        private String orderId;

        /**借款详情*/
        private String orderInfo;

        private String orderNo;

        /**提醒*/
        private String remindInfo;

        private String businessType;

        private boolean gray;

        private String detailUrl;

        /** 资金方 */
        private String fundParty;
        /** 渠道*/
        private String channel;

        private String promptContent;

        private String productType;

        private ColorVO deductType;
    }
}
