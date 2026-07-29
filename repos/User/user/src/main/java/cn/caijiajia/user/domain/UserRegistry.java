package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * 用户全量注册表
 * @author : zds
 * @date : 2024/6/19 20:13
 */
@Data
public class UserRegistry {
    /**
    * 自增主键
    */
    private Long id;

    /**
    * 用户手机号
    */
    private String mobile;

    /**
    * UUID类型的用户ID
    */
    private String uid;

    /**
    * 手机号的MD5值
    */
    private String mobileMd5;

    /**
    * 用户状态，CLOSED: 注销状态、CHANGE_MOBILE:修改手机号
    */
    private String status;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 更新时间
    */
    private Date updatedAt;
}