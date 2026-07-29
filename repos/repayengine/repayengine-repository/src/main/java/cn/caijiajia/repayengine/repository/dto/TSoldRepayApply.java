package cn.caijiajia.repayengine.repository.dto;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 出让订单还款记录表 DO
 * @author Claude Code
 * @date 2026-03-13
 */
@Getter
@Setter
@Table(name = "sold_repay_apply")
public class TSoldRepayApply {

    /**
     * 主键ID
     */
    @Id
    @Column(name = "id")
    private Long id;

    /**
     * 出让还款申请编号
     */
    @Column(name = "repay_apply_no")
    private String repayApplyNo;

    /**
     * 用户ID
     */
    @Column(name = "uid")
    private String uid;

    /**
     * 订单号
     */
    @Column(name = "order_no")
    private String orderNo;

    /**
     * 业务流水号
     */
    @Column(name = "biz_serial")
    private String bizSerial;

    /**
     * 受让方机构Code
     */
    @Column(name = "biz_code")
    private String bizCode;

    /**
     * 受让方机构名称
     */
    @Column(name = "biz_code_name")
    private String bizCodeName;

    /**
     * 还款金额(分)
     */
    @Column(name = "repay_amount")
    private Integer repayAmount;

    /**
     * 还款状态: INIT_ABORT/PROCESSING/SUCCESS/FAILED
     */
    @Column(name = "repay_status")
    private String repayStatus;

    /**
     * 状态描述
     */
    @Column(name = "status_desc")
    private String statusDesc;

    /**
     * 还款方式: MANUAL_DEDUCT-主动还款
     */
    @Column(name = "repay_way")
    private String repayWay;

    /**
     * 还款卡ID
     */
    @Column(name = "bank_card_id")
    private String bankCardId;

    /**
     * Payment支付流水号
     */
    @Column(name = "payment_serial")
    private String paymentSerial;

    /**
     * 扩展字段(JSON)
     */
    @Column(name = "ext_field")
    private String extField;

    /**
     * 请求来源
     */
    @Column(name = "request_source")
    private String requestSource;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private Date createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by")
    private String createdBy;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private Date updatedAt;

    /**
     * 更新人
     */
    @Column(name = "updated_by")
    private String updatedBy;
}
