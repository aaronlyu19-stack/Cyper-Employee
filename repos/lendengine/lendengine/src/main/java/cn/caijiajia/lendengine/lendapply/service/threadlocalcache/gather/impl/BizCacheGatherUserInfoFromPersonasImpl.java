package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserInfoFromPersonasGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用户信息「personas」
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherUserInfoFromPersonasImpl implements IBizCacheService<UserInfoFromPersonasGatherReq, UserInfo> {

    @Autowired
    protected SafetyRpc safetyRpc;

    @Override
    public UserInfo fetch(UserInfoFromPersonasGatherReq req) {
        UserInfo user = safetyRpc.getUserFromUserLoan(req.getUid(), req.getLendStepEnum());
        user.setOsType(req.getOsType());
        return user;
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.USER_INFO_FROM_PERSONAS;
    }
}
