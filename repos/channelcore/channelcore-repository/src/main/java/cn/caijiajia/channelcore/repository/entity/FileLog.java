package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 文件上传记录表
 * Description: 文件上传记录表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_file_log")
public class FileLog {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 交易流水号
     */
    private String serial;
    /**
     * 渠道用户id
     */
    private String openId;
    /**
     * 小贷用户uid
     */
    private String uid;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 附件类型
     */
    private String type;
    /**
     * 附件地址
     */
    private String originFilePath;
    /**
     * 附件地址
     */
    private String filePath;
    /**
     * 文件状态
     */
    private String handleStatus;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
