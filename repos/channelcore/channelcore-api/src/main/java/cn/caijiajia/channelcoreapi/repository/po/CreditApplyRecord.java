package cn.caijiajia.channelcoreapi.repository.po;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.credit.RealNameStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDateTime;

/**
 * <pre>
 * 授信进件记录
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/2
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "credit_apply_record")
public class CreditApplyRecord {

    @Id
    @Column(name = "id")
    private Long id;
    /**
     * 进件请求流水号
     */
    @Column(name = "request_serial")
    private String requestSerial;
    /**
     * 还呗内部授信流水号(AC)
     */
    @Column(name = "law_id")
    private String lawId;
    /**
     * 渠道
     */
    @Column(name = "channel")
    private String channel;
    /**
     * 渠道用户id
     */
    @Column(name = "cuid")
    private String cuid;
    /**
     * 还呗用户uid
     */
    @Column(name = "uid")
    private String uid;
    /**
     * 进件自定义输入项
     */
    @Column(name = "credit_apply_info")
    private String creditApplyInfo;
    /**
     * 进件申请状态
     */
    @Column(name = "credit_status")
    private CreditApplyStatus creditStatus;
    /**
     * 重资产审核状态
     */
    @Column(name = "asset_audit_status")
    private CreditApplyStatus assetAuditStatus;
    /**
     * 轻资产审核状态
     */
    @Column(name = "light_audit_status")
    private CreditApplyStatus lightAuditStatus;
    /**
     * 进件结果code
     */
    @Column(name = "code")
    private ResponseEnum code;
    /**
     * 进件结果信息
     */
    @Column(name = "message")
    private String message;
    /**
     * 风险回捞-外部风险机构
     */
    @Column(name = "outer_risk_code")
    private String outerRiskCode;
    /**
     * 轻资产资产包
     */
    @Column(name = "asset_bank")
    private String assetBank;
    /**
     * 轻资产资产包
     */
    @Column(name = "asset_id")
    private String assetId;

    /**
     * 实名状态
     */
    @Column(name = "real_name_status")
    private RealNameStatus realNameStatus;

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
     * 渠道授信ID
     */
    @Column(name = "channel_account_id")
    private String channelAccountId;
}
