package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 用户表注册表
 * Description: 用户表注册表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "bus_user_info")
public class UserInfo {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 渠道用户ID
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
     * 姓名
     */
    private String name;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 撞库md5值
     */
    private String md5;
    /**
     * 默认扣款卡
     */
    private String defaultRepayCard;
    /**
     * 默认放款卡
     */
    private String defaultLendCard;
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
}
