package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <pre>
 * 借款分期计划快照表
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/11/10
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "lend_term_snapshot")
public class LendTermSnapshot {

    /**
     * 主键id
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;

    /**
     * 渠道订单号
     */
    @Column(name = "channel_order_no")
    private String channelOrderNo;

    /**
     * 订单号
     */
    @Column(name = "order_no")
    private String orderNo;

    /**
     * 用户id
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;

    /**
     * 期数
     */
    @Column(name = "term_no")
    private Integer termNo;

    /**
     * 应还款日
     */
    @Column(name = "pmt_due_date")
    private LocalDate pmtDueDate;

    /**
     * 应还本金
     */
    @Column(name = "schd_total_prin")
    private Integer schdTotalPrin;

    /**
     * 应还利息
     */
    @Column(name = "schd_total_int")
    private Integer schdTotalInt;

    /**
     * 应还担保费
     */
    @Column(name = "schd_total_guar_fee")
    private Integer schdTotalGuarFee;

    /**
     * 应还罚息
     */
    @Column(name = "schd_total_pen")
    private Integer schdTotalPen;

    /**
     * 应还提前结清手续费
     */
    @Column(name = "schd_total_pre_fee")
    private Integer schdTotalPreFee;

    /**
     * 合同利率
     */
    @Column(name = "interest_rate")
    private BigDecimal interestRate;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 最后更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}