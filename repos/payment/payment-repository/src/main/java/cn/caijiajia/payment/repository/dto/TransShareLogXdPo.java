package cn.caijiajia.payment.repository.dto;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 交易组合信息表
 * Description: 交易组合信息表
 */
@Getter
@Setter
@Table(name = "trans_share_log_xd")
public class TransShareLogXdPo {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 商户号
     */
    private String memberId;
    /**
     * 交易序列号
     */
    private String transSerial;
    /**
     * 交易类型：USER_PAY, MERCH_PAY
     */
    private String transType;
    /**
     * 渠道
     */
    private String thirdPartyChannel;
    /**
     * 真实支付渠道
     */
    private String realChannel;
    /**
     * 业务编码
     */
    private String bizCode;
    /**
     * 支付时间
     */
    private Date merchDate;
    /**
     * 分账商户号
     */
    private String shareMemberId;
    /**
     * 分账金额
     */
    private Integer shareAmount;
    /**
     * 助贷方主体
     */
    private String entityType;
    /**
     * 分账状态：SUCCESS，FAILED, UNKNOWN
     */
    private String shareStatus;
    /**
     * 分账对账: UNRECON,SUCCESS
     */
    private String shareReconStatus;
    /**
     * 渠道原始返回
     */
    private String thirdPartyResult;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 交易时间
     */
    private Date updatedAt;
    /**
     * 商户流水号
     */
    private String merchSerial;
}

