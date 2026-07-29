package cn.caijiajia.channelcore.integration.http.feign.user;

import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 用户相关接口委托类
 *
 * @author wangtaotao
 */
@Component
@Slf4j
public class UserDelegator {

    @Autowired
    private UserFeignClient userFeignClient;

    /**
     * 获取用户信息
     *
     * @param uid 用户id
     * @return 用户信息
     */
    public UserVo getUserInfo(String uid) {
        return userFeignClient.getUserInfo(uid);
    }
}
