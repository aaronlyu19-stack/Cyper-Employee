package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.feignclient.UserFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户信息「user」
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherUserInfoFromUserImpl implements IBizCacheService<String, UserVo> {

    @Autowired
    private UserFeignClient userFeignClient;

    @Override
    public UserVo fetch(String uid) {
        return userFeignClient.getUserInfo(uid);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.USER_INFO_FROM_USER;
    }
}
