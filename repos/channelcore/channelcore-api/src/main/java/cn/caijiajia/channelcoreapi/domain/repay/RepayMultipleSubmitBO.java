package cn.caijiajia.channelcoreapi.domain.repay;

import java.time.LocalDateTime;
import java.util.List;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.repay.RepayStatusEnum;
import cn.caijiajia.channelcoreapi.constants.repay.RepaySubmitBusinessType;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 还款提交业务对象
 *
 * @author: wuqingwu
 * @create: 2025/02/13 09:58
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RepayMultipleSubmitBO extends BaseBO {
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 内部用户id
     */
    private String uid;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 渠道还款流水号，用于唯一标识每一笔还款记录。
     */
    private String channelRepaySerial;
    /**
     * 内部还款流水号，用于唯一标识每一笔还款记录。
     */
    private String repaySerial;
    /**
     * 还款来源
     *
     * @see RepayWayEnum
     */
    private RepayWayEnum repayWay;
    /**
     * 银行卡号，用于还款的银行卡号码。
     */
    private String bankCardNo;
    /**
     * 渠道扩展参数，可选字段，用于存储渠道相关的额外扩展信息。
     */
    private RepayExtendInfo extendInfo;
    /**
     * 请求来源。
     */
    private String requestSource;
    /**
     * 还款状态
     */
    private RepayStatusEnum repayStatus;
    /**
     * 是否提前结清
     */
    private Indicator earlySettle;
    /**
     * 是不是查询loan分期计划
     */
    private Indicator queryStageOrder = Indicator.Y;
    /**
     * productCD
     */
    private String productCode;
    /**
     * 还款多笔订单
     */
    private List<RepayMultipleOrderBO> repayMultipleOrder;
    /**
     * 渠道还款结果状态（SUCCESS|FAILED）
     */
    private String channelRepayResult;

    /**
     * 是否恢复额度
     */
    private Boolean recoverLimit;
    
    /**
     * 还款账务业务模式。
     * 如果是REPAT_PLAN_PULLED模式，渠道将还款终态通知我方进行入账+恢复额度
     */
    private RepaySubmitBusinessType repaySubmitBusinessType = RepaySubmitBusinessType.REPAT_PLAN_RETURNED;    
    
    /**
     * 多笔订单还款
     */
    @Getter
    @Setter
    @Accessors(chain = true)
    public static class RepayMultipleOrderBO {
        /**
         * 渠道扩展参数，可选字段，用于存储渠道相关的额外扩展信息。
         */
        private RepayExtendInfo extendInfo;
        /**
         * 渠道订单号，关联具体的贷款订单。
         */
        private String channelLoanId;
        /**
         * 还款期数，多期之间用逗号隔开。
         * 蚂蚁贷超-江苏银行分期为空, 因为是按订单灵活还款
         */
        private List<RepayOrderStagePlanBO> stages;
        /**
         * 内部订单号，关联具体的贷款订单。
         */
        private String orderNo;
        /**
         * 放款资方
         */
        private String assetBank;
        /**
         * 资产包
         */
        private String assetId;
        /**
         * 还款金额
         */
        private Integer repayAmount;
        /**
         * 入账金额,还款成功后有值
         */
        private Integer incomeAmount;
        /**
         * 已还本金，单位为分
         */
        private Integer paidPrincipal;
        /**
         * 已还利息，单位为分
         */
        private Integer paidInterest;
        /**
         * 已还担保费，单位为分
         */
        private Integer paidGuaranteeFee;
        /**
         * 已还罚息，单位为分
         */
        private Integer paidPen;
        /**
         * 已还提前结清手续费，单位为分
         */
        private Integer paidPreFee;
        /**
         * 还款销账时间
         */
        private LocalDateTime writeoffDt;
    }
    
    @Getter
    @Setter
    @Accessors(chain = true)
    public static class RepayOrderStagePlanBO {
        /**
         * 期数
         */
        private Integer stageNo;
        /**
         * 已还本金，单位为分
         */
        private Integer paidPrincipal;
        /**
         * 已还利息，单位为分
         */
        private Integer paidInterest;
        /**
         * 已还担保费，单位为分
         */
        private Integer paidGuaranteeFee;
        /**
         * 已还罚息，单位为分
         */
        private Integer paidPen;
        /**
         * 已还提前结清手续费，单位为分
         */
        private Integer paidPreFee;
    }
}
