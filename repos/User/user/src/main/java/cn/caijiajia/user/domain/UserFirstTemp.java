package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * @author : zds
 * @date : 2022/7/18 下午 2:01
 */
@Data
public class UserFirstTemp {
    private String uid;

    private String province;

    private String city;

    private String fromAppName;

    private String firstCjjId;

    /**
    * NO_PASSWORD
    */
    private String status;

    private Date createdAt;

    private Date updatedAt;
}