package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 授信日志表
 * Description: 授信日志表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_user_apply_log")
public class UserApplyLog {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 渠道进件交易号
     */
    private String serial;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 还呗用户uid
     */
    private String uid;
    /**
     * API渠道
     */
    private String channel;
    /**
     * 授信id
     */
    private String lawId;
    /**
     * 进件信息
     */
    private String applyInfo;
    /**
     * 申请状态（提交失败 提交成功）
     */
    private String status;
    /**
     * 失败描述
     */
    private String message;
    /**
     * 扩展字段
     */
    private String extInfo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 失败错误码
     */
    private String code;

    /**
     * 文件同步状态
     */
    private String fileStatus;
}
