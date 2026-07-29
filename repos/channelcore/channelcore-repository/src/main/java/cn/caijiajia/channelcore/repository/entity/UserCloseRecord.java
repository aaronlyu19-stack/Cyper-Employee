package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 用户注销记录表
 * Description: 用户注销记录表
 * Copyright: 数禾科技 Copyright(c) 2025-08-28
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "user_close_record")
public class UserCloseRecord {
    /**
     * 自增主键
     */
    @Id
    private Long id;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 请求流水号
     */
    private String requestSerial;
    /**
     * 注销uid
     */
    private String uid;
    /**
     * 注销cuid
     */
    private String cuid;
    /**
     * 状态
     */
    private String status;
    /**
     * 状态码
     */
    private String code;
    /**
     * 描述信息
     */
    private String msg;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
