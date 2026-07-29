package cn.caijiajia.channelcoreapi.repository.po;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import javax.persistence.Id;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 借款对账文件
 * 
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "loan_lend_file")
public class LoanLendFile {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 放款流水号
     */
    private String exBizOrderId;
    /**
     * 外部平台订单号
     */
    private String outOrderNo;
    /**
     * 资方订单号
     */
    private String fundOrderNo;
    /**
     * 借款时间
     */
    private LocalDate lendDate;
    /**
     * 放款成功时间
     */
    private LocalDateTime withDrawDate;
    /**
     * 贷款本金
     */
    private Integer loanPrincipal;
    /**
     * 总期数
     */
    private Integer loanTerm;
    /**
     * 贷款用途
     */
    private String lendPurpose;
    /**
     * 产品代码
     */
    private String productCd;
    /**
     * 客户风险定价
     */
    private BigDecimal riskIntRate;
    /**
     * 资金方
     */
    private String bank;
    /**
     * 资产
     */
    private String assetId;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 文件行号
     */
    private Integer lineNo;
    /**
     * 业务状态码
     */
    private String code;
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 最后更新时间
     */
    private LocalDateTime updatedAt;
}
