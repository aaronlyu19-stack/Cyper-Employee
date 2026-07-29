package cn.caijiajia.customercenter.migration.personas.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * personas.user_del
 *
 * @author 黄昊
 * @date 2024/7/3 2:08 PM
 */
@Getter
@Setter
@Table(name = "user_del")
public class UserDel {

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
     * 操作人UID
     */
    private String operatorUid;

    /**
     * 用户注册时间
     */
    private Date registerAt;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;
}
