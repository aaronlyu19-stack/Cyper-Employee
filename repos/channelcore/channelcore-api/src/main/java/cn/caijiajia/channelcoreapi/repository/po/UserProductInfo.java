package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * <pre>
 * 用户信息表
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/12/2
 */
@Getter
@Setter
@Table(name = "user_product_info")
public class UserProductInfo {

    @Id
    @Column(name = "id")
    private Long id;
    /**
     * 用户uid
     */
    @Column(name = "uid")
    private String uid;
    /**
     * 授信流水号
     */
    @Column(name = "law_id")
    private String lawId;
    /**
     * 申请渠道
     */
    @Column(name = "channel")
    private String channel;
    /**
     * 审批结果
     */
    @Column(name = "audit_status")
    private String auditStatus;
    /**
     * 审批时间
     */
    @Column(name = "audit_at")
    private LocalDateTime auditAt;
    /**
     * 拒绝原因
     */
    @Column(name = "refuse_reason")
    private String refuseReason;
    /**
     * 默认扣款卡
     */
    @Column(name = "default_repay_card")
    private String defaultRepayCard;
    /**
     * 默认扣款卡银行
     */
    @Column(name = "default_repay_card_bank_name")
    private String defaultRepayCardBankName;
    /**
     * 默认放款卡
     */
    @Column(name = "default_lend_card")
    private String defaultLendCard;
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
     * 扩展字段
     */
    @Column(name = "ext_info")
    private String extInfo;
}