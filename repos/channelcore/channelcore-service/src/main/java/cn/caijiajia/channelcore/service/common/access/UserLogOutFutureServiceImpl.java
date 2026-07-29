package cn.caijiajia.channelcore.service.common.access;


import cn.caijiajia.channelcore.enums.AccessTargetBizFlowEnum;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class UserLogOutFutureServiceImpl extends AbsAccessFutureCall {

    @Autowired
    private UserFeignClient userFeignClient;
    @Autowired
    private UserInfoHelper userInfoHelper;

    @Override
    public String getTargeKey() {
        return AccessTargetBizFlowEnum.ACC_RULE_NOT_USER_LOGOUT.getTargetKey();
    }

    @Override
    public Boolean when(Map<String, Object> fact) {
        return true;
    }

    @Override
    public String then(Map<String, Object> fact) {
        String userLogOutTag = ACCESS_TARGE_TRUE;
        Object uidObj = fact.get(ACCESS_RUN_ARGUMENT_UID);
        if (null == uidObj) {
            logger.warn(">>>>警告.参数不合法 直接返回 false");
            return ACCESS_TARGE_DEFAULT;
        }
        String uid = uidObj.toString();
        try {
            UserVo userVo=userFeignClient.getUserInfo(uid);
            if(userInfoHelper.isUserCancelled(userVo)){
                logger.info("此用户被注销! uid:" + uid);
                userLogOutTag=ACCESS_TARGE_FALSE;
            }
        } catch (Exception e) {
            logger.warn("userLogOutProcess getUserInfo 异常,uid={}",uid,e);
        }

        return userLogOutTag;
    }


}