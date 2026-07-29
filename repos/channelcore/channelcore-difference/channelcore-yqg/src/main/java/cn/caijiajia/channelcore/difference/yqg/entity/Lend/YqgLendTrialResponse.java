package cn.caijiajia.channelcore.difference.yqg.entity.Lend;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import java.math.BigDecimal;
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
public class YqgLendTrialResponse extends RestFulResponseBody {

    private static final long serialVersionUID = -6501041754244745748L;

    /**
     * 试算状态
     * 1:支持入参中的loan_pricing_type类型的借款
     * 2:不支持入参中的loan_pricing_type类型的借款
     */
    @JSONField(name = "loan_trial_status")
    private Integer status;

    /**
     * 到账金额
     */
    @JSONField(name = "actual_amount", serializeUsing = MoneyParser.class)
    private Integer actualAmount;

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
     * 应还其他费用
     */
    @JSONField(name = "other_fee", serializeUsing = MoneyParser.class)
    @Builder.Default
    private Integer otherFee = 0;

    /**
     * 备注
     */
    @JSONField(name = "remark")
    private String remark;

    /**
     * 额外信息
     */
    @JSONField(name = "extra_info")
    private String extraInfo;

    /**
     * 是否支持提前结清
     */
    @JSONField(name = "can_prepay")
    private Integer canPrepay;

    /**
     * 还款详情
     */
    @JSONField(name = "detail_plans")
    private List<StagePlan> detailPlans;

    /**
     * 年化利率
     * 如：0.1表示年化利率10%
     * loan_trial_status = 1时不为空
     */
    @JSONField(name = "rate_per_year")
    private BigDecimal rate;

    /**
     * 权益信息
     * loan_trial_status = 1时不为空
     * 且入参loan_pricing_type=2时，不为空
     */
    @JSONField(name = "right_info")
    private RightInfo rightInfo;


    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlan {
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
         * 应还其他费用
         */
        @JSONField(name = "other_fee", serializeUsing = MoneyParser.class)
        @Builder.Default
        private Integer otherFee = 0;

        /**
         * 当期还款金额组成
         */
        @JSONField(name = "remark")
        private String remark;
    }

    /**
     * 权益信息内部类
     */
    @Getter
    @Setter
    public static class RightInfo {
        /**
         * 权益详情h5链接
         * 用户可以查看权益详细信息
         */
        private String url;

        /**
         * 权益价格
         */
        @JSONField(name = "amount", serializeUsing = MoneyParser.class)
        private Integer amount;

        /**
         * 权益类型
         * 1: 先付后享
         * 2: 先享后付
         */
        private Integer type;

        /**
         * 权益供应商电话
         */
        @JSONField(name = "fund_phone_number")
        private String phone;

        /**
         * 权益供应商编码
         * 1-烈熊 2-及未 3-福禄 4-纬雅 5-荔枝
         * 6-京东 7-星链 8-万恒 9-橡树 10-菁卡 11-熙巨
         */
        @JSONField(name = "fund_code")
        private Integer fundCode;
    }
}
