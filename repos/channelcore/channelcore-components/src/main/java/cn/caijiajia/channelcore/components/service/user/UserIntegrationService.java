package cn.caijiajia.channelcore.components.service.user;

import cn.caijiajia.channelcore.components.domain.ChannelConfigBo;
import cn.caijiajia.channelcore.components.domain.credit.*;
import cn.caijiajia.channelcore.components.domain.user.UserApplyInfoBO;
import cn.caijiajia.channelcore.components.domain.user.UserBasicInfoBO;
import cn.caijiajia.channelcore.components.integration.customer.CustomerProxy;
import cn.caijiajia.channelcore.components.integration.user.UserFeignClientProxy;
import cn.caijiajia.channelcore.components.service.config.ConfigIntegrationService;
import cn.caijiajia.channelcore.components.service.credit.CreditIntegrationService;
import cn.caijiajia.channelcore.constants.enums.CloseStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.UserCloseRecord;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.repository.settlerule.UserRepo;
import cn.caijiajia.channelcore.utils.Checker;
import cn.caijiajia.user.common.resp.UserRegistryResp;
import cn.caijiajia.user.common.resp.UserVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Optional;

/**
 * 用户相关集成服务
 *
 * @author xiayu
 */

@Slf4j
@Service
public class UserIntegrationService {

    @Autowired
    private UserFeignClientProxy userFeignClientProxy;

    @Autowired
    private CreditIntegrationService creditIntegrationService;

    @Autowired
    private CustomerProxy customerProxy;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserDbService userDbService;

    @Autowired
    private UserConverter userConverter;

    @Resource
    private ConfigIntegrationService configIntegrationService;

    /**
     * 注册用户
     * @param creditApplyInfoBo 业务上下文
     * @return 用户信息
     */
    public UserInfo registerUser(CreditApplyInfoBo creditApplyInfoBo) {
        String mobile = Optional.ofNullable(creditApplyInfoBo).map(CreditApplyInfoBo::getApplyInfo).map(UserApplyInfoBO::getUserBasicInfo).map(UserBasicInfoBO::getMobile).orElse(null);
        String userName = Optional.ofNullable(creditApplyInfoBo).map(CreditApplyInfoBo::getApplyInfo).map(UserApplyInfoBO::getUserBasicInfo).map(UserBasicInfoBO::getName).orElse(null);
        return this.registerUser(creditApplyInfoBo.getChannel(), creditApplyInfoBo.getOpenId(), mobile, creditApplyInfoBo.getUid(), userName);
    }

    /**
     * 注册新用户
     *
     * @param channel  channel
     * @param openId   cuid
     * @param mobile   mobile
     * @param uid      uid
     * @param userName userName
     * @return UserInfo
     */
    public UserInfo registerUser(String channel, String openId, String mobile, String uid, String userName) {
        Checker.checkFalseThrowSeverException(StringUtils.isAllBlank(mobile, uid) || StringUtils.isBlank(openId), ChannelBusinessErrorEnum.PARAM_ERROR);
        UserInfo userInfo = userRepo.findOneByOpenIdChannel(channel, openId);
        if (userInfo != null && StringUtils.isNotBlank(userInfo.getUid())) {
            return userInfo;
        }
        UserVo userVo = null;
        try {
            userVo = userFeignClientProxy.openLogin(mobile, uid);
        } catch (Exception e) {
            log.error("【注册】调用user系统/openLogin/{" + mobile + "}服务异常.", e);
        }
        Checker.checkFalseThrowSeverException(userVo == null || StringUtils.isBlank(userVo.getUid()), ChannelBusinessErrorEnum.USER_REGISTER_ERROR);
        userInfo = userRepo.findOneByOpenIdChannelMobile(openId, channel, mobile);
        if (null == userInfo) {
            userInfo = userDbService.insertUserInfo(channel, openId, userVo, userName);
        }
        return userInfo;
    }


    public UserRegisterInfoBo register(UserRegisterInfoBo bizBo) {
        UserInfo register = registerUser(bizBo.getChannel(), bizBo.getOpenId(), bizBo.getMobile(), bizBo.getUid(), bizBo.getName());
        bizBo.setUid(register.getUid());
        return bizBo;
    }

    /**
     * 更改手机号
     * @param bizBo 业务上下文
     * @return bo
     */
    public UserRegisterInfoBo changeRegisterInfo(UserRegisterInfoBo bizBo) {
        CreditSupplementInfoBo creditSupplementInfoBo = userConverter.convertSupplement(bizBo);
        creditIntegrationService.supplement(creditSupplementInfoBo);
        return bizBo;
    }

    /**
     * 关闭注册
     * @param userCloseBo 业务上下文
     * @return bo
     */
    public UserCloseBo closeRegister(UserCloseBo userCloseBo) {
        // 校验用户是否存在
        UserInfo userInfo = userRepo.findOneByUid(userCloseBo.getChannel(), userCloseBo.getUid());
        Checker.checkTrueThrowSeverException(userInfo != null, ChannelBusinessErrorEnum.USER_NOT_EXIST);
        userCloseBo.setOpenId(userInfo.getCuid());
        // 初始化关闭记录
        saveUserCloseRecord(userCloseBo);
        if (CloseStatusEnum.SUCCESS == userCloseBo.getStatus()) {
            log.info("【用户注销】用户注销幂等成功，uid:{}", userCloseBo.getUid());
            return userCloseBo;
        }
        ChannelConfigBo channelConfigBo = configIntegrationService.getChannelConfigBo(userCloseBo.getChannel());
        if (Indicator.Y.equals(channelConfigBo.getCheckCloseStatus())) {
            // 校验是否能注销
            checkCloseUser(userCloseBo);
            if (CloseStatusEnum.FAIL == userCloseBo.getStatus()) {
                log.info("【用户注销】用户注销校验失败，uid:{}， reason[{}]", userCloseBo.getUid(), userCloseBo.getErrorMessage());
                return userCloseBo;
            }
        }
        closeUser(userCloseBo);
        return userCloseBo;
    }

    private void checkCloseUser(UserCloseBo userCloseBo) {
        UserCloseCheckInfoBo userCloseCheckInfoBo = customerProxy.checkCloseUser(userCloseBo.getUid());
        if (!Indicator.isTrue(userCloseCheckInfoBo.getCheckResult())) {
            userCloseBo.setStatus(CloseStatusEnum.FAIL);
            userCloseBo.setErrorEnum(ChannelBusinessErrorEnum.ACCOUNT_CLOSE_CHECK_FAIL);
            userCloseBo.setErrorMessage(userCloseCheckInfoBo.getMsg());
            userDbService.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.FAIL.name(), userCloseBo.getErrorEnum().getCode(), userCloseBo.getErrorMessage());
        }
    }

    private void closeUser(UserCloseBo userCloseBo) {
        try {
            userFeignClientProxy.closeUser(userCloseBo.getUid());
            customerProxy.closeUser(userCloseBo.getUid());
            userCloseBo.setStatus(CloseStatusEnum.SUCCESS);
            userDbService.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.SUCCESS.name(), null,  null);
        } catch (Exception e) {
            log.error("【用户注销】调用异常，uid[{}]", userCloseBo.getUid(), e);
            userCloseBo.setStatus(CloseStatusEnum.FAIL);
            userCloseBo.setErrorEnum(ChannelBusinessErrorEnum.ACCOUNT_CLOSE_ERROR);
            userCloseBo.setErrorMessage(ChannelBusinessErrorEnum.ACCOUNT_CLOSE_ERROR.getMsg());
            userDbService.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.PROCESSING.name(), CloseStatusEnum.FAIL.name(), userCloseBo.getErrorEnum().getCode(), userCloseBo.getErrorMessage());
        }
    }

    private void saveUserCloseRecord(UserCloseBo userCloseBo) {
        UserCloseRecord userCloseRecord = userDbService.findOneBySerialAndChannel(userCloseBo.getChannel(), userCloseBo.getRequestSerial());
        if (userCloseRecord != null) {
            if (CloseStatusEnum.SUCCESS.name().equals(userCloseRecord.getStatus())) {
                userCloseBo.setStatus(CloseStatusEnum.SUCCESS);
                return;
            }
            userDbService.updateUserCloseStatus(userCloseBo.getChannel(), userCloseBo.getRequestSerial(), CloseStatusEnum.FAIL.name(), CloseStatusEnum.PROCESSING.name(), null, null);
        } else{
            userCloseBo.setStatus(CloseStatusEnum.PROCESSING);
            userDbService.insertUserCloseRecord(userCloseBo);
        }
        userCloseBo.setStatus(CloseStatusEnum.PROCESSING);
    }

    /**
     * 更改注册信息
     * @param creditSupplementInfoBo 业务上下文
     */
    public void changeRegisterInfo(CreditSupplementInfoBo creditSupplementInfoBo) {
        UserInfo userInfo = userRepo.findOneByUid(creditSupplementInfoBo.getChannel(), creditSupplementInfoBo.getUid());
        Checker.checkTrueThrowSeverException(userInfo != null, ChannelBusinessErrorEnum.USER_NOT_EXIST);
        String newMobile = Optional.ofNullable(creditSupplementInfoBo).map(CreditSupplementInfoBo::getSupplementInfo).map(UserApplyInfoBO::getUserBasicInfo).map(UserBasicInfoBO::getMobile).orElse(null);
        if (StringUtils.isNotBlank(newMobile)) {
            userFeignClientProxy.changeMobile(newMobile, userInfo.getUid());
            userDbService.changeMobile(userInfo, newMobile);
        }
    }

    /**
     * 校验用户状态
     * @param uid uid
     */
    public void checkUserStatus(String uid) {
        UserRegistryResp userRegistry = userFeignClientProxy.getUserRegistry(uid);
        Checker.checkTrueThrowSeverException(userRegistry != null, ChannelBusinessErrorEnum.USER_NOT_EXIST);
        Checker.checkFalseThrowSeverException("CLOSED".equalsIgnoreCase(userRegistry.getStatus()), ChannelBusinessErrorEnum.ACCOUNT_CLOSED);
    }
}
