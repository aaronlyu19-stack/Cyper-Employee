package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * <pre>
 * 授信申请审核结果回调通知
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/6/14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmQueryCreditNotify implements Serializable {

    private static final long serialVersionUID = 8291977800719965080L;

    /**
     * 授信申请单号
     */
    private String transactionId;
    /**
     * 客户 ID
     */
    private Long customerId;
    /**
     * 会话 ID（授信申请时传输）
     */
    private String sessionId;
    /**
     * 1 授信中
     * 2 授信成功
     * 3 授信失败
     */
    private Integer creditStatus;
    /**
     * 原因码，失败返回失败原因编码
     */
    private String reasonCode;
    /**
     * 原因描述，失败返回失败原因描述
     */
    private String reasonMsg;
    /**
     * 授信额度（授信成功时返回，单位：分）
     */
    private Integer creditLimit;
    /**
     * 授信有效天数（授信成功时返 回）
     */
    private Integer creditValidDays;
    /**
     * 授信过期时间，yyyy-MM-dd HH:mm:ss（授信成功时返回）
     */
    private String creditExpireTime;
    /**
     * 定价信息（授信成功时返回，类型为 List，字段参考PriceInfo）
     */
    private List<PriceInfo> priceInfo;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PriceInfo implements Serializable {
        private static final long serialVersionUID = 2075830207070956543L;
        /**
         * 21-等额本金 22-等额本息
         */
        @Builder.Default
        private Integer repaymentMethod = 22;
        /**
         * 支持的期数，如支持 3 期、6 期、12 期则返回 3,6,12
         */
        private String supportPeriods;
        /**
         * 计息方式：1-按日计息
         */
        @Builder.Default
        private Integer interestCalculation = 1;
        /**
         * 利息日利率（万分比），保留 两位小数，
         * 如 5.00 表示万 5 日 利率；无对应费用项返回 0.00
         */
        @Builder.Default
        private String interestRate = "0.00";
        /**
         * 利息年利率（百分比），保留 两位小数，
         * 如 18.00 表示年利 率 18.00%；无对应费用项返回 0.00
         */
        @Builder.Default
        private String annualRate = "0.00";
        /**
         * 罚息日利率（万分比），保留 两位小数，
         * 如 5.00 表示万 5 罚 息日利率；无对应费用项返回 0.00
         */
        @Builder.Default
        private String penaltyInterestRate = "0.00";
        /**
         * 罚息年利率（百分比），保留 两位小数，
         * 如 18.00 表示年罚 息利率 18.00%；无对应费用项 返回 0.00
         */
        @Builder.Default
        private String penaltyAnnualRate = "0.00";
        /**
         * 逾期费率（万分比），保留两 位小数，
         * 如 5.00 表示万 5 逾期 日利率；无对应费用项返回0.00
         */
        @Builder.Default
        private String overdueFeeRate = "0.00";
        /**
         * 违约金利率（万分比），保留 两位小数，
         * 如 5.00 表示万 5 违 约金利率；无对应费用项返回 0.00
         */
        @Builder.Default
        private String violateFeeRate = "0.00";
        /**
         * 服务费率（万分比），保留两 位小数，
         * 如 5.00 表示万 5 服务 费率；无对应费用项返回 0.00
         */
        @Builder.Default
        private String serviceFeeRate = "0.00";
        /**
         * 分期手续费率（万分比），保 留两位小数，
         * 如 5.00 表示万 5 分期手续费率；无对应费用项 返回 0.00
         */
        @Builder.Default
        private String chargeRate = "0.00";
        /**
         * 账户管理费率（万分比），保 留两位小数，
         * 如 5.00 表示万 5 账户管理费；无对应费用项返 回 0.00
         */
        @Builder.Default
        private String mgntFeeRate = "0.00";
    }
}
