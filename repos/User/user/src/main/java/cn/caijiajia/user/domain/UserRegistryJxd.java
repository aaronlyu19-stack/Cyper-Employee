package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * jxd注册表
 * @author : zds
 * @date : 2024/9/10 9:30
 */
@Data
public class UserRegistryJxd {
    /**
    * 主键id
    */
    private Long id;

    /**
    * 用户id
    */
    private String uid;

    /**
    * 手机号
    */
    private String mobile;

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