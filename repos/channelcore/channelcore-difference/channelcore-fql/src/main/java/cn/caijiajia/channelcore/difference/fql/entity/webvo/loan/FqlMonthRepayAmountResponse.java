package cn.caijiajia.channelcore.difference.fql.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 10:13
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlMonthRepayAmountResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 8417346456270140132L;
    /**
     * 订单还款状态
     */
    private Integer repayState;

    /**
     * 合计待还
     * 单位：元
     */
    private Double repayAmount;

    /**
     * 本月已还金额
     */
    private Double paidAmount;

    /**
     * 本月待还金额
     */
    private Double dueAmount;

    /**
     * 还款日
     * 格式：yyyy-mm-dd
     * 例：2020-05-09
     */
    private String repayDate;

    /**
     * 当期开始逾期时间
     * 格式：yyyy-mm-dd
     */
    private String overdueDate;


    /**
     * 逾期天数
     * 已逾期状态必填
     */
    private Integer overdueDays;


    /**
     * 账单明细列表
     * 有账单信息必填
     */
    private List<Item> repayDetailList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item implements Serializable {
        private static final long serialVersionUID = -8081799427868372070L;
        /**
         * 分期编号
         */
        private Integer fqIndex;

        /**
         * 分期乐订单id
         */
        private String fqlOrderId;

        /**
         * 合作方订单id
         */
        private String partnerOrderId;

        /**
         * 账单id
         * 无账单id的合作方可通过“订单id+当前期数”映射为“账单id”进行传入
         */
        private String repayId;

        /**
         * 订单还款状态
         */
        private Integer repayState;

        /**
         * 总分期数
         */
        private Integer fqNum;

        /**
         * 年化利率(万基准整数)irr口径
         * 例：年化24%表示为：2400
         */
        private Integer yearRate;

        /**
         * 当期还款日
         * 格式：yyyy-mm-dd
         */
        private String repayDate;

        /**
         * 当期实际还款日
         * 已还清必填
         * 格式：yyyy-mm-dd
         * 例：2020-05-09
         */
        private String realRepayDate;

        /**
         * 当期开始逾期时间
         * 格式：yyyy-mm-dd
         */
        private String overdueDate;

        /**
         * 逾期天数
         * 已逾期状态必填
         */
        private Integer overdueDays;

        /**
         * 当期月供
         */
        private Double monPay;

        /**
         * 当期应还金额
         */
        private Double dueAmount;

        /**
         * 当期待还金额
         */
        private Double repayAmount;

        /**
         * 当期应还本金
         */
        private Double capitalAmount;


        /**
         * 当期综合费用
         * 当期综合费用 = 服务费+担保费
         * 单位：元
         */
        private Double feeAmount;

        /**
         * 服务费
         * 利息，综合费用的一部分
         * 单位：元
         */
        private Double serviceFee;

        /**
         * 担保费
         * 综合费用的一部分
         * 单位：元
         */
        private Double guaranteeFee;

        /**
         * 当期逾期罚金
         * 逾期必填
         * 单位：元
         */
        private Double penaltyAmount;

        /**
         * 当期减免金额
         */
        private Double reduceAmount;

        /**
         * 当期已还金额(实际还款额)
         * 单位：元
         */
        private Double paidAmount;

        /**
         * 用户当前时间是否可以还这期账单
         * 未还清状态该字段必填 (只有返回1前端才会展示还款按钮)
         * 状态值：
         * 0-用户不可以主动还款(只能代扣)
         * 1-当前可以主动还款
         * 2-当前时间不允许主动还款
         */
        private Integer allowRepayState;

        /**
         * 提前结清违约金
         * 单位：元，保留两位小数
         */
        private Double ldAmount;
    }

}
