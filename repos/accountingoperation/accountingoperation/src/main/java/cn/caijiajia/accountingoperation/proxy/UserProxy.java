package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 用户中心服务代理
 * @author: xiajiyun
 * @createDate: 2022-10-10 10:05 上午
 */
@Service
@Slf4j
public class UserProxy {

    @Autowired
    private UserFeignClient userFeignClient;

    /**
     * 根据uid获取用户信息
     * @param uid
     * @return
     */
    public UserVo getUserInfo(String uid){
        return userFeignClient.getUserInfo(uid);
    }


    /**
     * 根据uid获取用户信息-捕获异常, 暂时在更新用户姓名会用到
     * @param uid
     * @return
     */
    public UserVo getUserInfoNoException(String uid){
        try {
            return userFeignClient.getUserInfo(uid);
        } catch (Exception e) {
            log.warn("查询用户中心接口异常, uid = {}, ", uid, e);
            return null;
        }
    }

}
