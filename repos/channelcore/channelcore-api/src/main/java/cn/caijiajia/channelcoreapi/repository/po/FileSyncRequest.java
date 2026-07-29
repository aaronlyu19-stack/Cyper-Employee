package cn.caijiajia.channelcoreapi.repository.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 文件同步请求表
 * Description: 文件同步请求表
 * Copyright: 数禾科技 Copyright(c) 2025-01-11
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "file_sync_request")
public class FileSyncRequest {
    /**
     * 自增主键
     */
    @Id
    private Long id;
    /**
     * 流水号
     */
    private String serial;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 渠道名
     */
    private String channel;
    /**
     * 业务场景
     */
    private String entryScene;
    /**
     * 状态
     */
    private String status;
    /**
     * 文件信息
     */
    private String fileInfo;
    /**
     * 重试次数
     */
    private Integer retryCount;
    /**
     * 错误信息
     */
    private String message;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
