package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 用户申请表
 * Description: 用户申请表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_user_apply")
public class UserApply {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 渠道进件交易号
     */
    private String serial;
    /**
     * 渠道用户ID
     */
    private String cuid;
    /**
     * 还呗用户uid
     */
    private String uid;
    /**
     * API渠道
     */
    private String channel;
    /**
     * 授信id
     */
    private String lawid;
    /**
     * 申请状态（ 通过 拒绝 授信中）
     */
    private String status;
    /**
     * 授信额度
     */
    private Integer creditLimit;
    /**
     * 失败描述
     */
    private String message;
    /**
     * 来源
     */
    private String source;
    /**
     * 扩展字段
     */
    private String extInfo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 重资产授信额度
     */
    private Integer assetLimit;
    /**
     * 轻资产授信额度
     */
    private Integer lightLimit;
    /**
     * API重资产审核状态 AUDITING（审核中）、DENIED（审核拒绝）、ACCEPTED（审核通过）
     */
    private String assetAuditStatus;
    /**
     * API轻资产审核状态 AUDITING（审核中）、DENIED（审核拒绝）、ACCEPTED（审核通过）
     */
    private String lightAuditStatus;
    /**
     * 首次审核类型 API_ASSET（API重资产）、API_LIGHT（API轻资产）
     */
    private String firstBusType;
    /**
     * 重资产账户额度到期时间
     */
    private Date assetAccountExpireDate;
    /**
     * 外部风险机构
     */
    private String outerRiskCode;
}
