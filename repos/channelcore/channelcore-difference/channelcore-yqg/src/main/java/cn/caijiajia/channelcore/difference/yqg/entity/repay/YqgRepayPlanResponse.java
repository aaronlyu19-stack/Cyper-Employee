package cn.caijiajia.channelcore.difference.yqg.entity.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 18:11
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgRepayPlanResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -4475080099615028005L;
    /**
     * 订单编号
     */
    @JSONField(name = "order_no")
    private String orderNo;

    /**
     * 还款详情
     */
    @JSONField(name = "detail_plans")
    private List<StagePlan> detailPlans;

    /**
     * 是否支持提前结清
     */
    @JSONField(name = "can_prepay")
    private Integer canPrepay;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlan{
        /**
         * 期数
         */
        @JSONField(name = "period_no")
        private Integer periodNo;

        /**
         * 最早还款日
         */
        @JSONField(name = "can_repay_time")
        private Long canRepayTime;

        /**
         * 最晚还款日
         */
        @JSONField(name = "due_time")
        private Long dueTime;

        /**
         * 应还金额
         */
        @JSONField(name = "amount",serializeUsing = MoneyParser.class)
        private Integer amount;

        /**
         * 应还本金
         */
        @JSONField(name = "principal",serializeUsing = MoneyParser.class)
        private Integer principal;

        /**
         * 应还利息
         */
        @JSONField(name = "interest",serializeUsing = MoneyParser.class)
        private Integer interest;

        /**
         * 应还服务费
         */
        @JSONField(name = "service_fee",serializeUsing = MoneyParser.class)
        private Integer serviceFee;

        /**
         * 应还罚息
         */
        @JSONField(name = "overdue_interest",serializeUsing = MoneyParser.class)
        private Integer overdueInterest;

        /**
         * 应还其他费用
         */
        @JSONField(name = "other_fee",serializeUsing = MoneyParser.class)
        private Integer otherFee;

        /**
         * 已还金额
         */
        @JSONField(name = "paid_amount",serializeUsing = MoneyParser.class)
        private Integer paidAmount;

        /**
         * 已还本金
         */
        @JSONField(name = "paid_principal",serializeUsing = MoneyParser.class)
        private Integer paidPrincipal;

        /**
         * 已还利息
         */
        @JSONField(name = "paid_interest",serializeUsing = MoneyParser.class)
        private Integer paidInterest;

        /**
         * 已还服务费
         */
        @JSONField(name = "paid_service_fee",serializeUsing = MoneyParser.class)
        private Integer paidServiceFee;

        /**
         * 已还罚息
         */
        @JSONField(name = "paid_overdue_interest",serializeUsing = MoneyParser.class)
        private Integer paidOverdueInterest;

        /**
         * 已还其他费用
         */
        @JSONField(name = "paid_other_fee",serializeUsing = MoneyParser.class)
        private Integer paidOtherFee;

        /**
         * 特殊情况
         */
        @JSONField(name = "tag")
        @Builder.Default
        private Integer tag = 0;

        /**
         * 减免金额
         */
        @JSONField(name = "reduce_fee",serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer reduceFee = 0;

        /**
         * 当期状态
         */
        @JSONField(name = "bill_status")
        private Integer billStatus;

        /**
         * 当期成功还款时间
         */
        @JSONField(name = "success_time")
        private Long successTime;

        /**
         * 当期还款金额组成
         */
        @JSONField(name = "remark")
        private String remark;
    }

}
