package cn.caijiajia.channelcoreapi.api.handler.bean.repay;

import java.time.LocalDateTime;
import java.util.List;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseReq;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.repay.RepaySubmitBusinessType;
import cn.caijiajia.channelcoreapi.constants.repay.RepayWayEnum;
import cn.caijiajia.channelcoreapi.domain.repay.RepayExtendInfo;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * 多笔借据还款
 * 
 * @author shaowei.duan
 * @date 2025-06-23
 */
@Getter
@Setter
@Accessors(chain = true)
public class RepayMultipleOrderSubmitReq extends BaseReq{
    private static final long serialVersionUID = 6189068280032546316L;
    /**
     * 还款流水号，用于唯一标识每一笔还款记录。
     */
    @NotBlank(message = "还款流水号不能为空")
    private String channelRepaySerial;
    /**
     * 渠道用户ID
     */
    private String cuid;
    /**
     * 还款金额
     */
    private Integer repayAmount;
    /**
     * 还款来源
     *
     * @see RepayWayEnum
     * <strong>还款提交时，还款来源不能为空；验码时可以为空</strong>
     */
    private RepayWayEnum repayWay;
    /**
     * 姓名，还款用户的姓名。
     */
    private String userName;
    /**
     * 手机号，还款用户的联系手机号码。
     */
    private String mobile;
    /**
     * 银行卡号，用于还款的银行卡号码。
     * <strong>还款提交时，银行卡号不能为空；验码时可以为空</strong>
     */
    private String bankCardNo;
    /**
     * 身份证号，还款用户的身份证号码。
     */
    private String identificationNo;
    /**
     * 银行编号，可选字段，对应还款银行卡所属银行的编号。
     */
    private String bankNo;
    /**
     * 银行名称，可选字段，对应还款银行卡所属银行的名称。
     */
    private String bankName;
    /**
     * 验证码，可选字段，二次绑卡时需要传递该验证码。
     */
    private String verifyCode;
    /**
     * 渠道扩展参数，可选字段，用于存储渠道相关的额外扩展信息。
     */
    private RepayExtendInfo extendInfo;
    /**
     * 是否提前结清
     */
    private Indicator earlySettle;
    /**
     * 是不是查询客户中心补充数据
     */
    private Indicator queryCustomer;
    /**
     * 是不是查询loan分期计划
     */
    private Indicator queryStageOrder = Indicator.Y;
    /**
     * 是不是查询卡信息补充数据
     */
    private Indicator queryCard;
    /**
     * productCD
     */
    private String productCode;
    /**
     * 还款多笔订单
     */
    @NotEmpty(message = "还款订单不能为空")
    private List<RepayMultipleOrder> repayMultipleOrder;
    /**
     * 渠道还款结果状态（SUCCESS|FAILED）
     */
    private String channelRepayResult;
    /**
     * 还款账务业务模式。
     * 如果是REPAT_PLAN_PULLED模式，渠道将还款终态通知我方进行入账+恢复额度
     */
    private RepaySubmitBusinessType repaySubmitBusinessType = RepaySubmitBusinessType.REPAT_PLAN_RETURNED;

    /**
     * 是否恢复额度，RE默认true,false为不恢复额度
     */
    private Boolean recoverLimit;
    /**
     * 多笔订单还款
     */
    @Getter
    @Setter
    @Accessors(chain = true)
    public static class RepayMultipleOrder {
        /**
         * 渠道订单号，关联具体的贷款订单。
         */
        @NotBlank(message = "还款订单号不能为空")
        private String channelLoanId;
        /**
         * 还款期数，多期之间用逗号隔开。
         * 蚂蚁贷超-江苏银行分期为空, 因为是按订单灵活还款
         */
        private List<RepayOrderStagePlan> stages;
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
    public static class RepayOrderStagePlan {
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
