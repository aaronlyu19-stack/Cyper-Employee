package cn.caijiajia.user.domain;

import java.util.Date;
import lombok.Data;

/**
 * 长session续期的临时对象
 * @author : zds
 * @date : 2024/5/23 9:21
 */
@Data
public class SessionTemp {
    /**
     * uid
     */
    private String uid;
    /**
     * app名称
     */
    private String appName;
    /**
     * sessionId
     */
    private String sessionId;
    /**
     * 设备id
     */
    private String deviceId;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}