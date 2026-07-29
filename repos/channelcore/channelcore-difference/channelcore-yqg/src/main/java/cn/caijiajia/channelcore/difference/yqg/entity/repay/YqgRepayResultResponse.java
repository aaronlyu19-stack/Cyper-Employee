package cn.caijiajia.channelcore.difference.yqg.entity.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/5/25 14:32
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YqgRepayResultResponse extends RestFulResponseBody {

    private static final long serialVersionUID = 774022268092886996L;
    /**
     * 订单编号
     */
    @JSONField(name = "order_no")
    private String orderNo;

    /**
     * 还款编号
     */
    @JSONField(name = "repay_no")
    private String repayNo;

    /**
     * 还款状态
     */
    @JSONField(name = "status")
    private Integer status;

    /**
     * 机构还款编号
     */
    @JSONField(name = "agency_repay_no")
    private String agencyRepayNo;

    /**
     * 还款方式
     */
    @JSONField(name = "type")
    private Integer type;

    /**
     * 还款金额
     */
    @JSONField(name = "amount", serializeUsing = MoneyParser.class)
    private Integer amount;

    /**
     * 本金
     */
    @JSONField(name = "principal", serializeUsing = MoneyParser.class)
    private Integer principal;

    /**
     * 利息
     */
    @JSONField(name = "interest", serializeUsing = MoneyParser.class)
    private Integer interest;

    /**
     * 服务费
     */
    @JSONField(name = "service_fee", serializeUsing = MoneyParser.class)
    private Integer serviceFee;

    /**
     * 罚息
     */
    @JSONField(name = "overdue_interest", serializeUsing = MoneyParser.class)
    private Integer overdueInterest;

    /**
     * 其他费用
     */
    @JSONField(name = "other_fee", serializeUsing = MoneyParser.class)
    private Integer otherFee;

    /**
     * 特殊情况
     */
    @JSONField(name = "tag")
    @Builder.Default
    private Integer tag = 0;

    /**
     * 减免金额
     */
    @JSONField(name = "reduce_fee", serializeUsing = MoneyParser.class)
    private Integer reduceFee;

    /**
     * 银行卡号
     */
    @JSONField(name = "bank_card")
    private String bankCard;

    /**
     * 还款成功时间
     */
    @JSONField(name = "success_time")
    private Long successTime;

    /**
     * 还款明细
     */
    @JSONField(name = "repay_details")
    private List<RepayDetail> repayDetails;

    /**
     * 备注
     */
    @JSONField(name = "remark")
    private String remark;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayDetail implements Serializable {
        private static final long serialVersionUID = -4367775162621978824L;
        /**
         * 待还金额
         */
        @JSONField(name = "period_no")
        private Integer periodNo;

        /**
         * 待还金额
         */
        @JSONField(name = "type")
        private Integer type;

        /**
         * 应还金额
         */
        @JSONField(name = "amount", serializeUsing = MoneyParser.class)
        private Integer amount;

        /**
         * 应还本金
         */
        @JSONField(name = "principal", serializeUsing = MoneyParser.class)
        private Integer principal;

        /**
         * 应还利息
         */
        @JSONField(name = "interest", serializeUsing = MoneyParser.class)
        private Integer interest;

        /**
         * 应还服务费
         */
        @JSONField(name = "service_fee", serializeUsing = MoneyParser.class)
        private Integer serviceFee;

        /**
         * 应还罚息
         */
        @JSONField(name = "overdue_interest", serializeUsing = MoneyParser.class)
        private Integer overdueInterest;

        /**
         * 应还其他费用
         */
        @JSONField(name = "other_fee", serializeUsing = MoneyParser.class)
        private Integer otherFee;

        /**
         * 特殊情况
         */
        @JSONField(name = "tag")
        private Integer tag;

        /**
         * 减免金额
         */
        @JSONField(name = "reduce_fee", serializeUsing = MoneyParser.class)
        private Integer reduceFee;

        /**
         * 当期还款金额组成
         */
        @JSONField(name = "remark")
        private String remark;
    }


}
