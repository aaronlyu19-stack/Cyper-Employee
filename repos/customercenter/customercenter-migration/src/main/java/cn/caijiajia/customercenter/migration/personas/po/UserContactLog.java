package cn.caijiajia.customercenter.migration.personas.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 用户联系人历史记录表
 *
 * @author 付晓飞
 * @date 2024/7/6 下午4:32
 */
@Getter
@Setter
@Table(name = "user_contact_log")
public class UserContactLog implements ISynData {
    /**
     * 主键id
     */
    @Id
    private Integer id;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 联系人关系
     */
    private String contactRelation;

    /**
     * 联系方式号码
     */
    private String contactMobile;

    /**
     * 联系人备注名称
     */
    private String contactName;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}