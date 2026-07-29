package cn.caijiajia.user.common.msg;

import cn.caijiajia.user.common.req.DeviceInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

/**
 * Name: LoginMsg<br>
 * Date: 2018/7/6<br>
 * Time: 上午11:35<br>
 *
 * @author yaocheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginMsg {
    /**
     * cjjid
     */
    private String cjjid;
    /**
     * 登录失败的时候为空
     */
    private String uid;
    /**
     * 登录手机号
     */
    private String mobile;
    /**
     * 客户端类型
     */
    private String requestChannel;
    /**
     * 是否成功
     */
    private boolean success;
    /**
     * 是否是第一次登录
     */
    private boolean firstLogin;

    /**
     * 登录时间
     */
    private Date loginAt;

    /**
     * 登录设备信息
     */
    private DeviceInfo deviceInfo;

    /**
     *
     * get all params from ParameterThreadLocal.java
     *
     */
    private Map<String,Object> parameters;
}
