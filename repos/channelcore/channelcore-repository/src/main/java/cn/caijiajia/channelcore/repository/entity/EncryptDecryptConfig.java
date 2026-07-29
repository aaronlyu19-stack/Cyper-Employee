package cn.caijiajia.channelcore.repository.entity;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 加解密配置表
 * Description: 加解密配置表
 * Copyright: 数禾科技 Copyright(c) 2024-09-20
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "encrypt_decrypt_config")
public class EncryptDecryptConfig {
    /**
     * 自增id
     */
    @Id
    private Long id;
    /**
     * 类型
     */
    private String type;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 签名加密类型
     */
    private String signEncryptType;
    /**
     * 字符编码
     */
    private String encoding;
    /**
     * 是否使用配置
     */
    private Integer encryptConfig;
    /**
     * 内部私钥
     */
    private String innerPrk;
    /**
     * 内部公钥
     */
    private String innerPuk;
    /**
     * 外部公钥
     */
    private String outerPuk;
    /**
     * 是否加签
     */
    private Boolean sign;
    /**
     * 签名类型
     */
    private String signType;
    /**
     * 签名算法
     */
    private String signAlgorithm;
    /**
     * 加签字段
     */
    private String signFields;
    /**
     * 签名地址
     */
    private String signFieldPath;
    /**
     * 签名字段
     */
    private String signField;
    /**
     * 加签编码
     */
    private String signEncoding;
    /**
     * 是否加密
     */
    private Boolean encrypt;
    /**
     * 加密类型
     */
    private String encryptType;
    /**
     * 加密算法
     */
    private String encryptAlgorithm;
    /**
     * 随机数算法
     */
    private String secureRandomAlgorithm;
    /**
     * 加密字段地址
     */
    private String encryptFieldPath;
    /**
     * 加密密钥字段地址
     */
    private String encryptKeyFieldPath;
    /**
     * 加密密钥算法
     */
    private String encryptKeyAlgorithm;
    /**
     * 接口方法字段path
     */
    private String methodFieldPath;
    /**
     * 扩展属性
     */
    private String extInfo;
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
