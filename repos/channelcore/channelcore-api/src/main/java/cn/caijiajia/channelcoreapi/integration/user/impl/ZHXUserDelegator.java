package cn.caijiajia.channelcoreapi.integration.user.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.ZhxLendApplyMapping;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.integration.BaseZhxDelegator;
import cn.caijiajia.channelcoreapi.integration.user.IUserDelegator;
import cn.caijiajia.user.common.channeluser.req.ChannelChangeMobileReq;
import cn.caijiajia.user.common.channeluser.req.ChannelCloseReq;
import cn.caijiajia.user.common.channeluser.req.ChannelUserRegistryReq;
import cn.caijiajia.user.common.channeluser.resp.ChannelUserResp;
import cn.caijiajia.user.common.req.ChangeMobileReqForXd;
import cn.caijiajia.user.common.req.CloseReqForXd;
import cn.caijiajia.user.common.req.UserRegistryForXdReq;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.feignclient.ChannelUserFeignClient;
import cn.caijiajia.user.feignclient.UserForXdFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 调用还款应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Slf4j
@Component
public class ZHXUserDelegator extends BaseZhxDelegator implements IUserDelegator {
    @Autowired
    private ChannelUserFeignClient channelUserFeignClient;
    @Autowired
    private UserForXdFeignClient userForXdFeignClient;

    /**
     * 用户注册
     *
     * @param channel 渠道
     * @param mobile  手机号
     * @param uid  uid
     * @return UserBO
     */
    @Override
    public UserBO userRegistry(String channel, String mobile, String uid) {
        return super.apply(() -> {
            ChannelUserRegistryReq channelUserRegistryReq = new ChannelUserRegistryReq();
            channelUserRegistryReq.setChannel(channel);
            channelUserRegistryReq.setMobile(mobile);
            channelUserRegistryReq.setUid(uid);
            ChannelUserResp channelUserRegistryResp = channelUserFeignClient.userRegistry(channelUserRegistryReq);
            return ZhxLendApplyMapping.INSTANCE.convertUserBO(channelUserRegistryResp);
        });
    }

    /**
     * 按uid和渠道查询用户信息
     *
     * @param uid 用户id
     * @param channel 渠道
     * @return UserBO
     */
    @Override
    public UserBO getUserByUidAndChannel(String uid, String channel) {
        return super.apply(() -> {
            ChannelUserResp channelUserRegistryResp = channelUserFeignClient.getUserByUidAndChannel(uid, channel);
            return ZhxLendApplyMapping.INSTANCE.convertUserBO(channelUserRegistryResp);
        });
    }

    /**
     * 按手机号和渠道查询用户信息
     * @param mobile 手机号
     * @param channel 渠道
     * @return UserBO
     */
    @Override
    public UserBO getUserByMobileAndChannel(String mobile, String channel) {
        return super.apply(() -> {
            ChannelUserResp channelUserRegistryResp = channelUserFeignClient.getUserByMobileAndChannel(mobile, channel);
            return ZhxLendApplyMapping.INSTANCE.convertUserBO(channelUserRegistryResp);
        });
    }

    /**
     * 修改手机号
     *
     * @param uid uid
     * @param channel 渠道
     * @param newMobile 新手机号
     */
    @Override
    public void changeMobile(String uid, String channel, String newMobile) {
        super.apply(() -> {
            ChannelChangeMobileReq channelUserRegistryReq = new ChannelChangeMobileReq();
            channelUserRegistryReq.setChannel(channel);
            channelUserRegistryReq.setUid(uid);
            channelUserRegistryReq.setNewMobile(newMobile);
            channelUserFeignClient.changeMobile(channelUserRegistryReq);
        });
    }

    /**
     * 用户注销
     *
     * @param channel 渠道
     * @param uid uid
     */
    @Override
    public void close(String channel, String uid){
        super.apply(() -> {
            final ChannelCloseReq channelCloseReq = new ChannelCloseReq();
            channelCloseReq.setChannel(channel);
            channelCloseReq.setUid(uid);
            channelUserFeignClient.close(channelCloseReq);
        });
    }

    /**
     * 用户注册
     *
     * @param channel 渠道
     * @param mobile 手机号
     * @return 用户
     */
    @Override
    public UserBO openLogin(String channel, String mobile) {
        return super.apply(() -> {
            UserRegistryForXdReq userRegistryForXdReq = new UserRegistryForXdReq();
            userRegistryForXdReq.setMobile(mobile);
            UserRegistryResp userVo = userForXdFeignClient.userRegistryForXD(userRegistryForXdReq);
            return ZhxLendApplyMapping.INSTANCE.convertUserBO(userVo);
        });
    }

    /**
     * 按手机号查询用户信息
     * 已注销不会返回
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    @Override
    public UserBO getUserInfoByMobile(String mobile) {
        return super.apply(() -> {
            try {
                UserRegistryResp userVo = userForXdFeignClient.getUserRegistryByMobileForXD(mobile);
                return ZhxLendApplyMapping.INSTANCE.convertUserBO(userVo);
            } catch (Exception e) {
                log.warn("查询用户信息失败! mobile:{}, error {}", mobile, e.getMessage());
                return null;
            }
        });
    }

    /**
     * 按手机号查询用户信息
     * 返回全部用户状态
     *
     * @param mobile 手机号明文
     * @return UserBO
     */
    @Override
    public UserBO getUserInfoByMobileWithAllStatus(String mobile) {
        return null;
    }

    /**
     * 按uid查询用户信息
     * 返回全部用户状态
     *
     * @param uid uid
     * @return UserBO
     */
    @Override
    public UserBO getUserInfoUid(String uid) {
        return super.apply(() -> {
            UserRegistryResp userVo = userForXdFeignClient.getUserRegistry(uid);
            return ZhxLendApplyMapping.INSTANCE.convertUserBO(userVo);
        });
    }

    /**
     * 用户初始化
     *
     * @param mobile 手机号
     * @return 用户
     */
    @Override
    public UserBO initUser(String channel, String mobile, String uid) {
        return super.apply(() -> {
            UserRegistryForXdReq userRegistryForXdReq = new UserRegistryForXdReq();
            userRegistryForXdReq.setMobile(mobile);
            userRegistryForXdReq.setUid(uid);
            UserRegistryResp userVo = userForXdFeignClient.userRegistryForXD(userRegistryForXdReq);
            return ZhxLendApplyMapping.INSTANCE.convertUserBO(userVo);
        });
    }

    /**
     * 变更手机号
     *
     * @param mobile 手机号
     * @param uid  uid
     */
    @Override
    public void changeMobile(String mobile, String uid) {
        super.apply(() -> {
            ChangeMobileReqForXd user = new ChangeMobileReqForXd();
            user.setNewMobile(mobile);
            user.setUid(uid);
            userForXdFeignClient.changeMobileForXd(user);
        });
    }

    @Override
    public void closeUser(String uid) {
        super.apply(() -> {
            CloseReqForXd closeReqForXd = new CloseReqForXd();
            closeReqForXd.setUid(uid);
            userForXdFeignClient.closeForXd(closeReqForXd);
        });
    }

    @Override
    protected String callError() {
        return CallError.CALL_USER_ERROR.getMsg();
    }
}
