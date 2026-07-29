package cn.caijiajia.channelcore.difference.fql.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 查询月账单V2响应
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlMonthRepayAmountV2Response extends RestFulResponseBody {

    private static final long serialVersionUID = 5352095984351887868L;
    /**
     * 业务码
     * 0-成功，其他调用失败
     */
    private String code;
    /**
     * 业务信息
     */
    private String msg;
    /**
     * 年
     */
    private Integer year;
    /**
     * 月
     */
    private Integer month;
    /**
     * 本月应还金额
     * 单位：元，保留两位小数
     */
    private Double dueAmount;
    /**
     * 本月已还金额
     * 单位：元，保留两位小数
     */
    private Double paidAmount;
    /**
     * 本月待还金额
     * 本月待还金额=本月应还金额-本月已还金额
     * 单位：元，保留两位小数
     */
    private Double repayAmount;
    /**
     * 账单明细列表
     * 有账单信息必填
     */
    private List<Item> repayDetailList;

    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class Item implements Serializable {

        private static final long serialVersionUID = -7452104757466928306L;
        /**
         * 分期编号
         */
        private Integer fqIndex;
        /**
         * 总分期数
         */
        private Integer fqNum;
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
        private String partnerRepayId;
        /**
         * 当期月供
         * 单位：元
         */
        private Double monPay;
        /**
         * 账单状态
         */
        private Integer repayState;
        /**
         * 账单子状态
         */
        private Integer repaySubstate;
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
         * 当期应还明细
         */
        private FeeDetail dueFeeDetail;
        /**
         * 当期已还明细
         */
        private FeeDetail paidFeeDetail;
        /**
         * 当期待还明细
         */
        private FeeDetail repayFeeDetail;
        /**
         * 用户当前时间是否可以还这期账单
         * 未还清状态该字段必填 (只有返回1前端才会展示还款按钮)
         * 状态值：
         * 0-用户不可以主动还款(只能代扣)
         * 1-当前可以主动还款
         * 2-当前时间不允许主动还款
         */
        private Integer allowRepayState;
    }


}
