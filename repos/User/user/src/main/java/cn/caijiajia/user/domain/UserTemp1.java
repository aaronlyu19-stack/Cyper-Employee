package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * @author : zds
 * @date : 2023/4/9 下午 4:33
 */
/**
    * 同步任务临时表
    */
@Data
public class UserTemp1 {
    private String uid;

    private String avatar;

    /**
    * NO_PASSWORD
    */
    private String status;

    private Date createdAt;

    private Date updatedAt;
}