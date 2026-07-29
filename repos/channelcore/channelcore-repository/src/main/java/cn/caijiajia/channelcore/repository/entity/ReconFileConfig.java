package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 对账文件配置表
 * Description: 对账文件配置表
 * Copyright: 数禾科技 Copyright(c) 2024-11-05
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "recon_file_config")
public class ReconFileConfig {
    /**
     * 自增id
     */
    @Id
    private Long id;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 文件类型
     */
    private String fileType;
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 文件名格式
     */
    private String filePreFix;
    /**
     * 上传方式
     */
    private String uploadType;
    /**
     * 用户名
     */
    private String userName;
    /**
     * 用户密码
     */
    private String userPws;
    /**
     * 地址
     */
    private String url;
    /**
     * 端口
     */
    private Integer port;
    /**
     * 文件目录
     */
    private String fileDirectory;
    /**
     * 内部文件地址
     */
    private String innerFileAdress;
    /**
     * 内部文件桶
     */
    private String innerOssBucketName;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 创建人
     */
    private String createBy;
    /**
     * 修改时间
     */
    private Date updatedAt;
    /**
     * 修改人
     */
    private String updateBy;
}
