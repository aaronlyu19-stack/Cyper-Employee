package cn.caijiajia.channelcoreapi.repository.po;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 还款计划对账文件
 * @author shaowei.duan
 * @date 2025-06-11
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "loan_term_file")
public class LoanTermFile {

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
     * 外部平台订单号
     */
    private String outOrderNo;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 应还款日
     */
    private LocalDate pmtDueDate;
    /**
     * 应还本金
     */
    private Integer schdTotalPrin;
    /**
     * 应还利息
     */
    private Integer schdTotalInt;
    /**
     * 应还担保费
     */
    private Integer schdTotalGuarFee;
    /**
     * 应还罚息
     */
    private Integer schdTotalPen;
    /**
     * 应还提前结清手续费
     */
    private Integer schdTotalPreFee;
    /**
     * 合同利率
     */
    private BigDecimal interestRate;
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
    /**
     * 文件标签
     */
    @Column(name = "file_tag")
    private String fileTag;
}
