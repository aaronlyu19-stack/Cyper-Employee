package cn.caijiajia.channelcoreapi.domain.user;

import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 用户注册返回对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/14
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class UserBO implements Serializable {

    private static final long serialVersionUID = 5990672738240503874L;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 用户状态
     * 正常状态为null
     */
    private UserStatus status;
    /**
     * 来源应用名称
     * api直接就是渠道名channel
     */
    private String fromAppName;

    /**
     * 用户是否可用
     * true：可用
     * false：不可用
     * 空：未设置值
     */
    private Boolean userAvailable;
}
