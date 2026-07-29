package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * 用户注册表
 * @author : zds
 * @date : 2024/6/22 14:59
 */
@Data
public class PersonasUserTemp {
    /**
    * 主键id
    */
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
    * 创建时间
    */
    private Date createdAt;

    /**
    * 更新时间
    */
    private Date updatedAt;
}