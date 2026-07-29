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
public class FqlRepayPlanResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 3373576227040608356L;
    /**
     * 借钱金额(本金)
     * 单位：元
     */
    private Double capitalAmount;

    /**
     * 合计已还(实还金额)
     * 单位：元
     */
    private Double paidAmount;

    /**
     * 已还期数
     */
    private Integer paidFqNum;

    /**
     * 合计待还
     * 单位：元
     */
    private Double repayAmount;

    /**
     * 合计应还(已还+待还)
     * 单位：元
     */
    private Double dueAmount;

    /**
     * 应还综合费用
     * 应还综合费用 = 服务费+担保费
     * 单位：元
     */
    private Double feeAmount;

    /**
     * 应还服务费
     * 利息，综合费用的一部分
     */
    private Double serviceFee;

    /**
     * 担保费
     * 综合费用的一部分，单位元
     */
    private Double guaranteeFee;

    /**
     * 分期乐订单id
     */
    private String fqlOrderId;

    /**
     * 合作方订单id
     */
    private String partnerOrderId;

    /**
     * 订单还款状态
     * 未生成账单可以返回0，有账单后必填
     */
    private Integer repayState;

    /**
     * 分期数
     */
    private Integer fqNum;


    /**
     * 年化利率(万基准整数)irr口径
     * 例：年化24%表示为：2400
     */
    private Integer ratioYear;

    /**
     * 下单时间
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String orderCreateTime;

    /**
     * 每月还款日
     */
    private Integer repayDay;

    /**
     * 是否可提前结清
     * 默认是0
     * 传1 表示当前时间订单不可提前结清，前端会把还款按钮隐藏掉
     */
    private Integer notAllowRepay;


    /**
     * 还款计划列表(账单列表)
     */
    private List<RepayDetail> repayDetailList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayDetail implements Serializable {

        private static final long serialVersionUID = 2809912648010037441L;
        /**
         * 合作方账单id
         * 无账单id的合作方可通过“订单id+当前期数”映射为“账单id”进行传入
         */
        private String partnerRepayId;

        private String repayId;

        /**
         * 分期乐订单id
         */
        private String fqlOrderId;

        /**
         * 合作方订单id
         */
        private String partnerOrderId;

        /**
         * 订单还款状态
         * 未生成账单可以返回0，有账单后必填
         */
        private Integer repayState;

        /**
         * 账单子状态
         */
        private Integer repaySubstate;

        /**
         * 分期编号（当前期数）
         */
        private Integer fqIndex;

        /**
         * 总分期数
         */
        private Integer fqNum;

        /**
         * 当期已还金额(实际还款额)
         * 单位：元
         */
        private Double paidAmount;

        /**
         * 当期实际还款日
         * 已还清必填
         * 格式：yyyy-mm-dd
         * 例：2020-05-09
         */
        private String realRepayDate;

        /**
         * 当期待还金额
         */
        private Double repayAmount;

        /**
         * 当期应还金额
         * 当期综合费用+当期应还本金+当期逾期罚金-当期减免金额
         */
        private Double dueAmount;

        /**
         * 当期月供
         */
        private Double monPay;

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
         * 当期开始逾期时间
         * 格式：yyyy-mm-dd
         */
        private String overdueDate;

        /**
         * 提前结清违约金
         * 单位：元，保留两位小数
         */
        private Double ldAmount;
    }

}
