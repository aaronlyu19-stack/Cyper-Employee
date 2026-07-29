package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.persistence.Id;
import javax.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * Copyright (C) 2025/10/15 Shanghai Shuhe.Co.Ltd. All rights reserved.
 * create date: 2025/10/15 13:52
 * <p>
 *
 * @author YR
 * @version V1.0.0
 * @desc 代偿明细对账文件
 * @datetime 2025/10/15 13:52
 **/
@Getter
@Setter
@ToString
@Accessors(chain = true)
@Table(name = "loan_compensate_detail_file")
public class LoanCompensateDetailFile {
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
     * 代偿流水号
     */
    private String bizKey;
    /**
     * 用户uid
     */
    private String uid;
    /**
     * 借据号
     */
    private String billNo;
    /**
     * 代偿类型
     */
    private String compensateType;
    /**
     * 期数
     */
    private Integer termNo;
    /**
     * 代偿日期 yyyy-MM-dd
     */
    private LocalDate compensateDate;
    /**
     * 代偿总金额
     */
    private Integer compensateAmount;
    /**
     * 代偿本金
     */
    private Integer compensatePrin;
    /**
     * 代偿利息
     */
    private Integer compensateInt;
    /**
     * 代偿保费
     */
    private Integer compensateGuarFee;
    /**
     * 代偿罚息
     */
    private Integer compensatePen;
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
