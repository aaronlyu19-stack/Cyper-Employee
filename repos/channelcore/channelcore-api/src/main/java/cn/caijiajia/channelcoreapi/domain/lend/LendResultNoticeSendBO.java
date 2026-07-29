package cn.caijiajia.channelcoreapi.domain.lend;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 借款结果通知发送业务对象
 *
 * @author liuchenglong
 * @date 2025-02-28 17:56
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendResultNoticeSendBO {

    /**
     * 用户 id
     */
    private String uid;

    /**
     * 渠道用户 id
     */
    private String cuid;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 借款流水号
     */
    private String lendSerial;

    /**
     * 渠道借款流水号
     */
    private String channelLendSerial;

    /**
     * 借款状态
     * S-借款成功
     * F-借款失败
     * P-借款处理中
     */
    private String lendStatus;
    /**
     * 借款审核状态
     */
    private AuditStatus auditStatus;

    /**
     * 渠道订单号
     */
    private String channelLoanId;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 借款金额
     */
    private Integer amount;

    /**
     * 借款期数
     */
    private Integer stage;

    /**
     * 放款时间
     */
    private Long lentTime;

    /**
     * 订单日化利率
     */
    private BigDecimal interestRate;
    /**
     * 订单年利率
     */
    private BigDecimal annualFeeRate;

    /**
     * 状态码
     */
    private ResponseEnum code;

    /**
     * 状态描述
     */
    private String message;

    /**
     * 是否首借订单
     */
    private Indicator firstLoan;
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 资方名称
     */
    private String bankName;


    /**
     * 银行卡号
     */
    private String bankCardNo;

    /**
     * 渠道扩展参数
     */
    private LendExtendInfo extendInfo;

    /**
     * 内部授信流水号
     */
    private String lawId;
}
