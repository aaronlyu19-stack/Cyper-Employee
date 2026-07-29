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
public class FqlRepayPlanV2Response extends RestFulResponseBody {

    private static final long serialVersionUID = 7937172480174947823L;
    /**
     * 业务码
     * 0-成功，其他调用失败
     */
    private String code = "0";
    /**
     * 业务信息
     */
    private String msg = "success";
    /**
     * 分期乐订单id
     */
    private String fqlOrderId;
    /**
     * 合作方订单id
     */
    private String partnerOrderId;
    /**
     * 借钱金额(本金)
     * 单位：元
     */
    private Double capitalAmount;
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
     * 已还期数
     */
    private Integer paidFqNum;
    /**
     * 合计应还(已还+待还)
     * 单位：元
     */
    private Double dueAmount;
    /**
     * 合计已还(实还金额)
     * 单位：元
     */
    private Double paidAmount;
    /**
     * 合计待还
     * 单位：元
     */
    private Double repayAmount;
    /**
     * 订单还款状态
     * 未生成账单可以返回0，有账单后必填
     */
    private Integer repayState;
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
        /**
         * 分期编号（当前期数）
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
         * 当期月供
         */
        private Double monPay;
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
         * 逾期天数
         */
        private Integer overdueDays;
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
         * 当期实际还款日
         * 已还清必填
         * 格式：yyyy-mm-dd
         * 例：2020-05-09
         */
        private String realRepayDate;
        /**
         * 当期应还明细
         */
        private FeeDetail dueFeeDetail;
        /**
         * 当期已还明细
         */
        private FeeDetail paidFeeDetail;

    }


}
