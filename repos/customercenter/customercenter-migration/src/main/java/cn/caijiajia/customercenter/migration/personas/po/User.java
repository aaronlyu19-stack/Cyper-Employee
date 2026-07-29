package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 用户注册表
 * Description: 用户注册表
 * Copyright: 数禾科技 Copyright(c) 2024-06-28
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "user")
public class User implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 客户号
     */
    private String customerNo;
    /**
     * 姓名
     */
    private String name;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 身份证号
     */
    private String identificationNo;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 状态, CLOSED表示销户了
     */
    private String status;
}

