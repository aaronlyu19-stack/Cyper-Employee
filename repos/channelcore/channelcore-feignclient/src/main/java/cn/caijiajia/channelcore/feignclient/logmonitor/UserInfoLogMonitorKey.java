package cn.caijiajia.channelcore.feignclient.logmonitor;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日志监控枚举
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum UserInfoLogMonitorKey {

    /**
     * 用户产品信息
     */
    user_product_info("/user/productInfo", "用户产品信息"),
    /**
     * 用户信息查询
     */
    get_user_info("/getUserInfo", "用户信息查询"),
    /**
     * api用户详情查询
     */
    api_user_detail("/api/user/detail", "api用户详情查询"),
    ;

    /**
     * 接口名称
     */
    private final String interfaceCode;
    /**
     * 日志监控desc
     */
    private final String desc;
}
