package cn.caijiajia.customercenter.operation.po;


import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 功能描述：审批记录表
 *
 * @author 刘豪
 * @date 2024/4/30 16:13
 */

@Getter
@Setter
@Table(name = "approval_log")
public class ApprovalLog {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 租户id
     */
    private String tenantId;
    /**
     * 信息字段编码
     */
    private String code;
    /**
     * 信息分类， 基本信息 联系人信息，工作信息，地址信息
     */
    private String templateType;
    /**
     * 审批类型 CUSTOMER_TEMPLATE
     */
    private String approvalType;
    /**
     * 审批编号
     */
    private String approvalNo;
    /**
     * 流水号
     */
    private String bizSerial;
    /**
     * 请求的配置参数
     */
    private String requestConfig;
    /**
     * 原有的配置
     */
    private String originalConfig;
    /**
     * 状态：AUDITED(审批通过(不生效))/REFUSE(审批拒绝)/SUCCESS(生效)
     */
    private String approvalStatus;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 创建人UID
     */
    private String createdUid;
    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
