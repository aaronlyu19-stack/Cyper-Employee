package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 借款记录
 *
 * @author liuchenglong
 * @date 2025-02-20 14:59
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "lend_record")
public class LendRecord {

    /**
     * 主键
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * API渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道借款交易号
     */
    @Column(name = "request_serial")
    private String channelLendSerial;

    /**
     * 内部交易号
     */
    @Column(name = "lend_serial")
    private String lendSerial;

    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 内部用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 渠道订单号
     */
    @Column(name = "channel_loan_id")
    private String channelLoanId;

    /**
     * 内部订单号
     */
    @Column(name = "order_no")
    private String orderNo;

    /**
     * 借款金额
     */
    @Column(name = "amount")
    private Integer amount;

    /**
     * 借款期数
     */
    @Column(name = "stage")
    private Integer stage;

    /**
     * 借款用途
     */
    @Column(name = "purpose")
    private String purpose;

    /**
     * 审核状态：
     * audited 审核通过
     * rejected 审核拒绝
     */
    @Column(name = "audit_status")
    private AuditStatus auditStatus;

    /**
     * 借款状态
     */
    @Column(name = "loan_status")
    private LendStatus loanStatus;

    /**
     * 业务类型
     */
    @Column(name = "business_type")
    private String businessType;

    /**
     * 银行
     */
    @Column(name = "bank")
    private String bank;

    /**
     * 资方id
     */
    @Column(name = "asset_id")
    private String assetId;

    /**
     * 优惠券ID
     */
    @Column(name = "coupon_id")
    private String couponId;

    /**
     * 响应码
     */
    @Column(name = "code")
    private ResponseEnum code;

    /**
     * 响应描述
     */
    @Column(name = "message")
    private String message;

    /**
     * 银行卡号
     */
    @Column(name = "bank_card_no")
    private String bankCardNo;

    /**
     * 借款日期
     */
    @Column(name = "lend_time")
    private LocalDate lendTime;

    /**
     * 放款时间
     */
    @Column(name = "lent_time")
    private LocalDateTime lentTime;

    /**
     * 借款业务对象
     * 异步流程重新拉起时加载
     */
    @Column(name = "lend_info")
    private String lendInfo;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 权益code
     */
    @Column(name = "equity_code")
    private String equityCode;

    /**
     * 权益token
     */
    @Column(name = "equity_token")
    private String equityToken;

    /**
     * 渠道权益订单号
     */
    @Column(name = "channel_equity_order_no")
    private String channelEquityOrderNo;

    /**
     * 权益订单号
     */
    @Column(name = "equity_order_no")
    private String equityOrderNo;
}
