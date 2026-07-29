package cn.caijiajia.user.service;

import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.event.ChangeMobileEvent;
import cn.caijiajia.user.mapper.LongSessionMapper;
import cn.caijiajia.user.mapper.SessionMapper;
import cn.caijiajia.user.mapper.UserMobileHashMapper;
import cn.caijiajia.user.utils.doubleWriter.DoubleWriterUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Objects;

@Slf4j
@Service
public class ChangeMobileService {

    @Autowired
    private SessionMapper sessionMapper;

    @Autowired
    private LongSessionMapper longSessionMapper;

    @Autowired
    private UserMobileHashMapper userMobileHashMapper;

    @Autowired
    private WeixinUserLoginService weixinUserLoginService;

    @Autowired
    private UserService userService;

    @Autowired
    private Configs configs;

    @Autowired
    private LogoutEventService logoutEventService;

    @Autowired
    private UserCloseEventService userCloseEventService;

    @Autowired
    private UserRegistryService userRegistryService;

    @Autowired
    private SessionExpireReasonService sessionExpireReasonService;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ApplicationEventPublisher applicationEventPublisher;

    @Autowired
    private ThirdUserLoginService thirdUserLoginService;

    @Autowired
    private SwitchConfig switchConfig;

    @Autowired
    private WeixinUserLoginThirdPartyService weixinUserLoginThirdPartyService;

    /**
     * 处理更改手机号数据
     * @param user
     * @param newMobile
     */
    public void handleChangeMobileUserData(User user, String newMobile, String scene) {

        ChangeMobileEvent changeMobileEvent = new ChangeMobileEvent(this);
        changeMobileEvent.setUid(user.getUid());
        changeMobileEvent.setOldMobile(user.getMobile());
        changeMobileEvent.setNewMobile(newMobile);
        changeMobileEvent.setScene(scene);
        // 新手机号已被注册
        User newUser = userDao.findOneByMobileWithAllStatus(newMobile);
        if (Objects.nonNull(newUser)) {
            if (Objects.equals(newUser.getStatus(), Meta.Status.CLOSED)) {
                log.warn("修改手机号[{}->{}]时，用户[{}]已注销！", user.getMobile(), newMobile, newUser.getUid());
            }
            if(userService.regLockoutNewPolicySwitch(newMobile)){
                // 走新逻辑
                // 如果新用户是正常状态，则需要修改状态
                // 测试点
                if (newUser.getStatus() == null || newUser.getStatus() == Meta.Status.NO_PASSWORD || newUser.getStatus() == Meta.Status.NORMAL) {
                    changeMobileEvent.setNewMobileOldUid(newUser.getUid());
                    changeMobileEvent.setNewMobileOldStatus(newUser.getStatus() == null ? null : newUser.getStatus().name());
                    // 用户被修改手机号，发出用户注销（关闭）事件通知网关
                    userCloseEventService.sendUserCloseEvent(newUser.getUid());
                    // 记录session过期原因
                    sessionExpireReasonService.changeMobile(newUser.getUid());

                    if (Objects.equals(scene, Meta.Status.API_REPLACE.name())) {
                        userDao.updateStatusByUid(newUser.getUid(), Meta.Status.API_REPLACE.name());
                        changeMobileEvent.setNewMobileNewStatus(Meta.Status.API_REPLACE.name());
                    } else {
                        userDao.updateStatusByUid(newUser.getUid(), Meta.Status.CHANGE_MOBILE.name());
                        changeMobileEvent.setNewMobileNewStatus(Meta.Status.CHANGE_MOBILE.name());
                    }
                    // 解除微信绑定
                    DoubleWriterUtils.doubleWriterNoReturn(
                            "ChangeMobileService.handleChangeMobileUserData"
                            , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                            , ()-> weixinUserLoginService.unbind(newUser.getUid())
                            , ()-> weixinUserLoginThirdPartyService.unbind(newUser.getUid())
                    );

                    // 将第三方账户的绑定关系解绑。
                    thirdUserLoginService.miniAppAutoUnBindThirdPartyPlatformUser(Collections.singletonList(newUser.getUid()));

                    // 退出该用户前，发送退出登录事件
                    logoutEventService.sendLogOutEvent(newUser.getUid());
                    // 退出该用户
                    sessionMapper.deleteSessionByUid(newUser.getUid());
                    longSessionMapper.deleteByUid(newUser.getUid());
                }
            }else{
                // 走老逻辑
                changeMobileEvent.setNewMobileOldUid(newUser.getUid());
                changeMobileEvent.setNewMobileOldStatus(newUser.getStatus() == null ? null : newUser.getStatus().name());

                // 将新账户的手机号更新为mobile_20 , 状态更新为 CHANGE_MOBILE、API_REPLACE
                String changeMobile = userDao.findLastChangeMobile(newMobile);

                String toMobile = String.format("%s_20", newMobile);
                if (StringUtils.isNotEmpty(changeMobile)) {
                    int index = Integer.parseInt(changeMobile.substring(changeMobile.lastIndexOf("_") + 1));
                    toMobile = String.format("%s_%d", newMobile, index + 1);
                }

                // 用户被修改手机号，发出用户注销（关闭）事件通知网关
                userCloseEventService.sendUserCloseEvent(newUser.getUid());
                // 记录session过期原因
                sessionExpireReasonService.changeMobile(newUser.getUid());
                if(Objects.equals(scene,Meta.Status.API_REPLACE.name())){
                    userDao.updateRegistedUserApiReplace(newMobile, toMobile);
                    changeMobileEvent.setNewMobileNewStatus(Meta.Status.API_REPLACE.name());
                }else{
                    userDao.updateRegistedUserChangeMobile(newMobile, toMobile);
                    changeMobileEvent.setNewMobileNewStatus(Meta.Status.CHANGE_MOBILE.name());
                }
                // 解除微信绑定
                DoubleWriterUtils.doubleWriterNoReturn(
                        "ChangeMobileService.handleChangeMobileUserData"
                        , switchConfig.getUserThirdUserAppBindLoginDoubleWriter()
                        , ()-> weixinUserLoginService.unbind(newUser.getUid())
                        , ()-> weixinUserLoginThirdPartyService.unbind(newUser.getUid())
                );

                // 退出该用户前，发送退出登录事件
                logoutEventService.sendLogOutEvent(newUser.getUid());
                // 退出该用户
                sessionMapper.deleteSessionByUid(newUser.getUid());
                longSessionMapper.deleteByUid(newUser.getUid());
            }

        }
        userDao.updateUserMobileAndStatusByUid(user.getUid(), newMobile, Meta.Status.NORMAL.name());

        // 数据库迁移阿里云，原user上的触发器删除（insert into user_mobile_hash(mobile_md5, uid, mobile) values (md5(new.mobile), new.uid, new.mobile) on duplicate key update uid = new.uid），改用java实现
        if (Objects.equals(configs.getMobileHashAddIdRollback(), 0)) {
            userMobileHashMapper.saveOrUpdate(newMobile, user.getUid());
        }
        // 退出该用户前，发送退出登录事件
        logoutEventService.sendLogOutEvent(user.getUid());
        // 退出该用户
        sessionMapper.deleteSessionByUid(user.getUid());
        longSessionMapper.deleteByUid(user.getUid());

        // userRegistry 表的状态也要改。
        if(Objects.equals(scene,Meta.Status.API_REPLACE.name())){
            userRegistryService.apiReplace(user.getUid(), newMobile);
        }else{
            userRegistryService.changeMobile(user.getUid(), newMobile);
        }

        // 发布修改手机号事件
        applicationEventPublisher.publishEvent(changeMobileEvent);

        try {
            //保存到号码服务
            if (userService.contactIncrementStart()) {
                User contactUser = new User();
                contactUser.setUid(user.getUid());
                contactUser.setMobile(newMobile);
                contactUser.setFromAppName(user.getFromAppName());
                if (Objects.equals(configs.getChangMobileToContactService(), 0)) {
                    //老逻辑，只保存了注册手机号类型。
                    userService.saveToContactService(contactUser);
                } else {
                    //新逻辑，修改手机号场景。
                    userService.saveChangMobileToContactService(contactUser);
                }
            } else {
                log.info("保存联系人信息尚未开始");
            }
        } catch (Exception e) {
            log.info("保存到号码服务失败", e);
        }
    }
}
