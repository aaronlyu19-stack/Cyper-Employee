package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 文件批次表
 * Description: 文件批次表
 * Copyright: 数禾科技 Copyright(c) 2024-11-05
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_trade_batch_file")
public class TradeBatchFile {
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
     * 文件类型
     */
    private String fileType;
    /**
     * 文件唯一id
     */
    private String fileUuid;
    /**
     * 批次号，默认yyyymmdd
     */
    private String batchNo;
    /**
     * 上级批次号,默认：batch_no值；需要分拆文件
     */
    private String superiorNo;
    /**
     * 输入方式:输入（I）、输出（O）
     */
    private String fileTransfer;
    /**
     * 处理状态:初始化（R）、处理中(P)、处理成功(S)、处理失败(F)
     */
    private String processStatus;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 文件地址
     */
    private String address;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
