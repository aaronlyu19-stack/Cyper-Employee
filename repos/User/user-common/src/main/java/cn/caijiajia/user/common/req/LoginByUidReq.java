package cn.caijiajia.user.common.req;

import lombok.Data;

@Data
public class LoginByUidReq extends DeviceInfo {

    /**
     * 登录方式
     */
    private String loginType;

}
