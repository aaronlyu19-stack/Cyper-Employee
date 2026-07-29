package cn.caijiajia.customercenter.customer.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 号码服务应用权限表
 *
 * @author 黄士民
 * @date 2024/6/18 14:13
 */
@Getter
@Setter
@Table(name = "contact_permission")
public class ContactPermission {
    /**
     * 主键
     */
    @Id
    private Long id;
    /**
     * 被授权的系统
     */
    private String authorizedSystem;
    /**
     * 号码类型
     */
    private String phoneType;
    /**
     * 使用场景
     */
    private String usageScene;
    /**
     * 用途
     */
    private String purpose;
    /**
     * 创建人
     */
    private String createdBy;
    /**
     * 是否有效  1：有效 0：无效
     */
    private Boolean valid;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
