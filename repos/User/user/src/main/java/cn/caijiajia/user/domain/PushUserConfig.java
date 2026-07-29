package cn.caijiajia.user.domain;

import lombok.Data;

import java.util.Date;

/**
 * PushUserConfig
 *
 * @author huangchengkang
 * @see 2025/3/24 11:14
 */
@Data
public class PushUserConfig {
    private Long id;
    private String uid;
    private String pushSwitchConfig;
    private Date createdAt;
    private Date updatedAt;
}
