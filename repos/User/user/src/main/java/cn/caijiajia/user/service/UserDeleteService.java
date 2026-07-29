package cn.caijiajia.user.service;

import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.*;
import cn.caijiajia.user.mapper.*;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author wangjingbo
 * @date 2021/10/14
 */
@Slf4j
@Service
public class UserDeleteService {

    @Resource
    private UserAuthorizedDeviceMapper userAuthorizedDeviceMapper;

    @Resource
    private UserExtendInfoMapper userExtendInfoMapper;

    @Resource
    private UserFirstLoginRecordMapper userFirstLoginRecordMapper;

    @Resource
    private UserLockRegisterMapper userLockRegisterMapper;

    @Resource
    private UserLoginRecordMapper userLoginRecordMapper;

    @Resource
    private UserMobileHashMapper userMobileHashMapper;

    @Resource
    private UserWeixinInfoMapper userWeixinInfoMapper;

    @Resource
    private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

    @Resource
    private SessionMapper sessionMapper;

    @Autowired
    private LongSessionMapper longSessionMapper;

    @Autowired
    private LogoutEventService logoutEventService;

    @Autowired
    private UserCloseEventService userCloseEventService;

    @Autowired
    private UserRegistryService userRegistryService;
    @Autowired
    private UserDao userDao;
    @Autowired
    private WeixinUserLoginThirdPartyService weixinUserLoginThirdPartyService;
    @Autowired
    private SwitchConfig switchConfig;

    private void deleteWxLoginBindByUidOld(String uid) {
        UserWeixinInfoExample weixinExample = new UserWeixinInfoExample();
        weixinExample.createCriteria().andUidEqualTo(uid);
        List<UserWeixinInfo> weixinInfoList = userWeixinInfoMapper.selectByExample(weixinExample);
        if(!ObjectUtils.isEmpty(weixinInfoList)){
            for(UserWeixinInfo record : weixinInfoList){
                userWeixinInfoMapper.deleteByPrimaryKey(record.getId());
            }
        }
    }

    /**
     * 删除用户信息
     * @param uid uid
     * @param operatorUid 操作人uid
     */
    public void deleteUser(String uid ,String operatorUid){
        if(StringUtils.isBlank(uid)){
            return;
        }
        // 删除userRegistry 表中的信息。
        userRegistryService.deleteUserRegistry(uid, operatorUid);

        // 删除用户记录
        User user = userDao.findOneByUid(uid);
        if(user == null){
            return;
        }
        // 删除用户的时候，发出用户注销（关闭）事件通知网关。
        userCloseEventService.sendUserCloseEvent(uid);

        userDao.deleteByUid(uid);

        // 删除用户授权设备信息
        UserAuthorizedDevice device = new UserAuthorizedDevice();
        device.setUid(uid);
        userAuthorizedDeviceMapper.deleteAuthorizedDevice(device);

        // 删除用户扩展信息
        userExtendInfoMapper.deleteByUid(uid);

        // 删除用户第一次登录信息
        userFirstLoginRecordMapper.deleteByUid(uid);

        // 删除用户锁定信息
        UserLockRegisterExample lockExample = new UserLockRegisterExample();
        lockExample.createCriteria().andUidEqualTo(uid);
        List<UserLockRegister> userLockRegisterList = userLockRegisterMapper.selectByExample(lockExample);
        if(!ObjectUtils.isEmpty(userLockRegisterList)){
            for(UserLockRegister record : userLockRegisterList){
                userLockRegisterMapper.deleteByPrimaryKey(record.getId());
            }
        }

        // 删除用户登陆信息
        userLoginRecordMapper.deleteByUid(uid);

        // 删除用户手机号hash表
        userMobileHashMapper.deleteByUid(uid);

        DoubleWriterUtils.doubleWriterNoReturn(
                "UserDeleteService.deleteUser"
                , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                , () -> deleteWxLoginBindByUidOld(uid)
                , () -> weixinUserLoginThirdPartyService.deleteAppWxLoginBindByUid(uid)
        );

        thirdPartyUserGzhProxy.delWechatData(uid);
        // 退出该用户前，发送退出登录事件
        logoutEventService.sendLogOutEvent(uid);
        // 退出该用户
        sessionMapper.deleteSessionByUid(uid);
        longSessionMapper.deleteByUid(uid);
    }

}
