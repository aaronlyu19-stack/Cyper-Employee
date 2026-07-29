package cn.caijiajia.channelcoreapi.domain.user;

import lombok.Data;

import java.util.Date;

/**
 * 用户注册接口响应参数对象
 *
 * @author liuchenglong
 * @date 2025-08-12 10:36
 */
@Data
public class UserRegistryBO {
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 生成的uid
     */
    private String uid;
    /**
     * 手机号md5值
     */
    private String mobileMd5;

    /**
     * 状态
     */
    private String status;

    /**
     * 用户是否可用
     * true：可用
     * false：不可用
     * 空：未设置值
     */
    private Boolean userAvailable;

    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
