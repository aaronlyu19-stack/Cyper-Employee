package cn.caijiajia.customercenter.migration.card.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title: 注销用户备份信息表
 * Description: 注销用户备份信息表
 * Copyright: 数禾科技 Copyright(c) 2024-06-24
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "closed_user_backup_info")
public class ClosedUserBackupInfo implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 身份证号码
     */
    private String certificateNo;
    /**
     * 银行卡号
     */
    private String cardNo;
    /**
     * 银行卡Id
     */
    private String cardId;
    /**
     * 数据类型（实名信息:real_name、卡信息:card、预绑卡信息:pre_card）
     */
    private String infoType;
    /**
     * 备份数据
     */
    private String backupInfo;
    /**
     * 用户注销时间
     */
    private Date closedAt;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;

}
