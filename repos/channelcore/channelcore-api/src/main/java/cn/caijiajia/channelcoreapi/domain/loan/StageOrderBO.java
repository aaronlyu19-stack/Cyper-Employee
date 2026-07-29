package cn.caijiajia.channelcoreapi.domain.loan;

import cn.caijiajia.channelcoreapi.constants.loan.OrderStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单信息
 *
 * @author: wuqingwu
 * @create: 2025/02/12 09:59
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class StageOrderBO {

    /**
     * 数禾用户标识
     */
    private String uid;
    /**
     * 渠道订单号
     */
    private String channelLoanId;
    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;
    /**
     * 借款金额
     */
    private Integer lendAmount;
    /**
     * 数禾订单号
     */
    private String orderNo;
    /**
     * 总分期数
     */
    private Integer totalStage;
    /**
     * 订单状态
     */
    private OrderStatus orderStatus;
    /**
     * 所属渠道
     */
    private String channel;
    /**
     * 订单所属产品编码
     */
    private String productCd;
    /**
     * 放款资方
     */
    private String assetBank;
    /**
     * 资产包
     */
    private String assetId;
    /**
     * 逾期天数
     */
    private Integer overDueDays;
    /**
     * 结清时间
     */
    private LocalDate paidOutDate;
    /**
     * 起息日
     */
    private LocalDate firstInterestDate;
    /**
     * 订单日化利率 例如：0.000986
     */
    private BigDecimal interestRate;
    /**
     * 订单年化利率 例如：23.99
     */
    private BigDecimal annualFeeRate;
    /**
     * 借款时的用户年化费率
     * 值为 null 时和说明,和订单实际年化费率相等
     * 例如：23.99
     *
     * @see #annualFeeRate
     */
    private BigDecimal originAnnualFeeRate;
    /**
     * 借款本金
     */
    private Integer loanPrincipal;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 还款分期列表，列表元素类型为 StagePlanBO
     */
    private List<StagePlanBO> stagePlanBos;

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;

    /**
     * 权益订单号
     */
    private String equityOrderNo;

}
