package cn.caijiajia.channelcore.difference.yqg.entity.Lend;

import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.List;

/**
 * 权益信息响应实体
 */
@Getter
@Setter
public class YqgRightInfoResponse {
    /**
     * 权益名称
     */
    @JSONField(name = "order_no")
    private String orderNo;

    /**
     * 权益名称
     */
    @JSONField(name = "right_no")
    private String rightNo;

    /**
     * 权益名称
     */
    @JSONField(name = "name")
    private String name;

    /**
     * 权益状态
     * 2: 生效中(先付后享型权益：权益扣款成功，用户可行权；先享后付型权益：放款成功，用户可行权)
     * 3: 已失效(已过有效期不可行权)
     * 4: 开通中(先付后享型权益：提交借款等待权益扣款完成；先享后付型权益：提交借款等待放款结果)
     * 5: 开通失败(放款失败、持续扣款失败，终态)
     * 6: 退款中
     * 7: 已退款
     * 8: 权益号不存在
     */
    @JSONField(name = "status")
    private Integer status;

    /**
     * 权益金额
     * status 为 (2,3,4,5,6,7) 时不能为空
     */
    @JSONField(name = "amount", serializeUsing = MoneyParser.class)
    private Integer amount;

    /**
     * 权益分期数
     * 生效中及后续状态不能为空
     */
    @JSONField(name = "term")
    private Integer term;

    /**
     * 权益生效时间(时间戳)
     * 生效中及后续状态不能为空
     */
    @JSONField(name = "start_time")
    private Long startTime;

    /**
     * 权益失效时间(时间戳)
     * 生效中及后续状态不能为空
     */
    @JSONField(name = "expire_time")
    private Long expireTime;

    /**
     * 权益分期详情
     * 生效中及后续状态不能为空
     */
    @JSONField(name = "terms")
    private List<Term> terms;

    /**
     * 行权h5链接
     * 用户进入该链接可以执行行权操作（生效中状态不能为空）
     */
    @JSONField(name = "url")
    private String url;

    /**
     * 权益分期详情内部类
     */
    @Getter
    @Setter
    public static class Term {
        /**
         * 期数
         */
        @JSONField(name = "term")
        private Integer term;

        /**
         * 当期状态
         * 1:待付款
         * 2:付款完成
         * 3:已逾期
         * 4:已退款
         * 5:已取消
         */
        @JSONField(name = "term_status")
        private Integer termStatus;

        /**
         * 本期应付金额
         */
        @JSONField(name = "amount", serializeUsing = MoneyParser.class)
        private Integer amount;

        /**
         * 已付金额
         * term_status=2或4时不能为空
         */
        @JSONField(name = "paid_amount", serializeUsing = MoneyParser.class)
        private Integer paidAmount;

        /**
         * 付款完成时间(时间戳)
         * term_status=2或4时不能为空
         */
        @JSONField(name = "payment_time")
        private Long paymentTime;

        /**
         * 退款金额
         * term_status=4时不能为空
         */
        @JSONField(name = "refund_amount", serializeUsing = MoneyParser.class)
        private Integer refundAmount;

        /**
         * 退款时间(时间戳)
         * term_status=4时不能为空
         */
        @JSONField(name = "refund_time")
        private Long refundTime;

        /**
         * 可付款时间(时间戳)
         * 当日可付款
         */
        @JSONField(name = "can_pay_time")
        private Long canPayTime;

        /**
         * 账单日(时间戳)
         * 截止付款时间（当日0时0分0秒）
         */
        @JSONField(name = "billing_time")
        private Long billingTime;
    }
}