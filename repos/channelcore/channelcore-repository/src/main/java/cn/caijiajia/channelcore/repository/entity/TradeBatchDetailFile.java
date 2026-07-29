package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 文件上传详情表
 * Description: 文件上传详情表
 * Copyright: 数禾科技 Copyright(c) 2024-11-05
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_trade_batch_detail_file")
public class TradeBatchDetailFile {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * API渠道
     */
    private String channel;
    /**
     * 批次文件uuid
     */
    private String batchUuid;
    /**
     * 批次号，默认yyyymmdd
     */
    private String batchNo;
    /**
     * 文件内容
     */
    private String context;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
