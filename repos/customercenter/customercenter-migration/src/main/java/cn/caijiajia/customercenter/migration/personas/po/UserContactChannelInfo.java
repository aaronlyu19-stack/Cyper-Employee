package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户渠道联系人信息表
 *
 * @author 付晓飞
 * @date 2024/7/6 下午4:28
 */
@Getter
@Setter
@Table(name = "user_contact_channel_info")
public class UserContactChannelInfo implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Integer id;

    /**
     * 用户uid
     */
    private String uid;

    /**
     * 第一联系人姓名
     */
    private String contactNameFst;

    /**
     * 第一联系人号码
     */
    private String contactNbrFst;

    /**
     * 第一联系人关系
     */
    private String contactRelFst;

    /**
     * 第一联系人信息获取方式(R:通讯录获取,O:非通讯录)
     */
    private String infoTypeFst;

    /**
     * 第二联系人姓名
     */
    private String contactNameSec;

    /**
     * 第二联系人号码
     */
    private String contactNbrSec;

    /**
     * 第二联系人关系
     */
    private String contactRelSec;

    /**
     * 第二联系人信息获取方式(R:通讯录获取,O:非通讯录)
     */
    private String infoTypeSec;

    /**
     * 第三联系人姓名
     */
    private String contactNameThd;

    /**
     * 第三联系人号码
     */
    private String contactNbrThd;

    /**
     * 第三联系人关系
     */
    private String contactRelThd;

    /**
     * 第三联系人信息获取方式(R:通讯录获取,O:非通讯录)
     */
    private String infoTypeThd;

    /**
     * 第四联系人姓名
     */
    private String contactNameFor;

    /**
     * 第四联系人号码
     */
    private String contactNbrFor;

    /**
     * 第四联系人关系
     */
    private String contactRelFor;

    /**
     * 第四联系人信息获取方式(R:通讯录获取,O:非通讯录)
     */
    private String infoTypeFor;

    /**
     * 渠道
     */
    private String channel;

    /**
     * 数据隔离标志（1：隔离，0：不隔离）
     */
    private Integer dataIsolationFlag;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}