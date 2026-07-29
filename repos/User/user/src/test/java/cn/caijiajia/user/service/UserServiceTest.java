package cn.caijiajia.user.service;

import cn.caijiajia.card.feignclient.CardUserFeignClient;
import cn.caijiajia.deviceinfo.rpc.DeviceInfoFeignClient;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.kms.starter.CredentialsClient;
import cn.caijiajia.passplus.feignclient.PassplusServiceFeignClient;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.personas.feignclient.PersonasFeignClient;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.riskbizcore.feignclient.RiskbizcoreFeignClient;
import cn.caijiajia.securityservice.common.resp.DecryptedResp;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.bo.WhiteListAccountConfig;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.common.resp.UserVo;
import cn.caijiajia.user.configuration.Configs;
import cn.caijiajia.user.configuration.SwitchConfig;
import cn.caijiajia.user.dao.ThirdPartyUserGzhProxy;
import cn.caijiajia.user.dao.UserDao;
import cn.caijiajia.user.domain.User;
import cn.caijiajia.user.domain.UserAuthorizedDevice;
import cn.caijiajia.user.feignDelegate.ETunnelDelegator;
import cn.caijiajia.user.feignDelegate.SecurityserviceDelegator;
import cn.caijiajia.user.feignDelegate.SecurityserviceFeignDelegator;
import cn.caijiajia.user.feignDelegate.UserLoanDelegator;
import cn.caijiajia.user.form.CipherTextForm;
import cn.caijiajia.user.mapper.*;
import cn.caijiajia.user.producer.UserEventsProducer;
import cn.caijiajia.vcode.feignclient.VcodeFeignClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.compress.utils.Lists;
import org.dozer.Mapper;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;

import java.util.*;
import java.util.concurrent.Executor;

import static org.mockito.ArgumentMatchers.any;

@RunWith(MockitoJUnitRunner.class)
public class UserServiceTest extends BaseTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserDao userDao;

    @Mock
    private ThirdPartyUserGzhProxy thirdPartyUserGzhProxy;

    @Mock
    private Configs configs;

    @Mock
    private SecurityserviceFeignDelegator securityserviceFeignDelegator;

    @Mock
    private VcodeFeignClient vcodeFeignClient;

    @Mock
    private Mapper dozerMapper;

    @Mock
    private SessionMapper sessionMapper;

    @Mock
    private UserPendingMessageMapper userPendingMessageMapper;

    @Mock
    private UserChannelMapper userChannelMapper;

    @Mock
    private AppActionMapper appActionMapper;

    @Mock
    private UserFirstLoginRecordMapper userFirstLoginRecordMapper;

    @Mock
    private Executor taskExecutor;

    private String systemUserToken = "81a188e2-d524-11e5-9b82-025381c27583";

    @Mock
    private SensitiveWordsLookupService sensitiveWordsLookupService;

    @Mock
    private UserLoanDelegator userLoanDelegator;

    @Mock
    private SecurityserviceDelegator securityserviceDelegator;

    @Mock
    private UserEventsProducer userEventsProducer;

    @Mock
    private UserAuthorizedDeviceMapper userAuthorizedDeviceMapper;

    @Mock
    private UserLoginRecordMapper userLoginRecordMapper;

    @Mock
    private CardUserFeignClient cardUserFeignClient;

    @Mock
    private UserLockRegisterMapper userLockRegisterMapper;

    @Mock
    private UserMobileHashMapper userMobileHashMapper;

    @Mock
    private RedisClient redisClient;

    @Mock
    private RiskbizcoreFeignClient riskbizcoreFeignClient;

    @Mock
    private PassplusServiceFeignClient passplusServiceFeignClient;

    @Mock
    private PersonasFeignClient personasFeignClient;

    @Mock
    private DeviceInfoFeignClient deviceInfoFeignClient;

    @Mock
    private ClosedUserService closedUserService;

    @Mock
    private AppService appService;
    @Mock
    private WeixinUserLoginService weixinUserLoginService;

    @Mock
    private CredentialsClient credentialsClient;

    @Mock
    private ETunnelDelegator eTunnelDelegator;

    @Test
    public void testRequestVcode2() throws Exception {
        String successMobile = "18079637223";
        String errorMobile = "18079637223";

        String successType = Meta.VcodeType.COMMON.getName();

        Mockito.doReturn("^(0|86|17951)?(13[0-9]|15[012356789]|166|17[0-9]|18[0-9]|14[57]|19[89])[0-9]{8}$").when(configs).getMobileRegex();

        try {
            userService.requestVcode(errorMobile, successType, Meta.SmsType.SMS.name());
        } catch (Exception e) {
        }

        try {
            userService.requestVcode(successMobile, "failType", Meta.SmsType.SMS.name());
        } catch (Exception e) {
        }


        try {
            User user = new User();
            user.setStatus(Meta.Status.CLOSED);
            PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
            userService.requestVcode(successMobile, Meta.VcodeType.REGISTER.getName(), Meta.SmsType.SMS.name());
            Assert.fail();
        } catch (Exception e) {
        }


        try {
            User user = new User();
            PowerMockito.when(configs.getUserCancelReRegisterSwitch()).thenReturn(0);
            PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
            PowerMockito.when(userLockRegisterMapper.countByExample(any())).thenReturn(1);
            userService.requestVcode(successMobile, Meta.VcodeType.REGISTER.getName(), Meta.SmsType.SMS.name());
            Assert.fail();
        } catch (Exception e) {
        }

        try {
            User user = new User();
            PowerMockito.when(configs.getUserCancelReRegisterSwitch()).thenReturn(0);
            PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
            PowerMockito.when(userLockRegisterMapper.countByExample(any())).thenReturn(0);
            PowerMockito.when(vcodeFeignClient.sendVCode(any())).thenReturn(Maps.newHashMap());
            userService.requestVcode(successMobile, Meta.VcodeType.REGISTER.getName(), Meta.SmsType.SMS.name());
        } catch (Exception e) {
            // Assert.fail();
            e.printStackTrace();
        }

    }


    @Test
    public void testRequestVcode1() throws Exception {
        CipherTextForm cipherTextForm = new CipherTextForm();
        String type = "register";

        DecryptedResp decrypted = new DecryptedResp();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("mobile", "18079356721");
        jsonObject.put("smsType", "SMS");
        decrypted.setPlainRequest(jsonObject.toJSONString());
        PowerMockito.when(securityserviceFeignDelegator.decrypt(any())).thenReturn(decrypted);
        PowerMockito.when(configs.getMobileRegex())
                .thenReturn("^(0|86|17951)?(13[0-9]|15[012356789]|166|17[0-9]|18[0-9]|14[57]|19[89])[0-9]{8}$");

        User user = new User();
        user.setStatus(Meta.Status.NO_PASSWORD);
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
        PowerMockito.when(userLockRegisterMapper.countByExample(any())).thenReturn(0);
        PowerMockito.when(vcodeFeignClient.sendVCode(any())).thenReturn(new HashMap<>());
        try {
            userService.requestVcode(cipherTextForm, type);
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }

    @Mock
    private LoginPasswordService loginPasswordService;

    @Test
    public void testSetLoginPwd() throws Exception {
        DeviceInfo deviceInfo = new DeviceInfo();
        DecryptedResp decrypted = new DecryptedResp();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("mobile", "18079356721");
        jsonObject.put("vCode", "123456");
        jsonObject.put("seqNo", "1111111111");
        decrypted.setPlainRequest(jsonObject.toJSONString());
        decrypted.setSkVersion(1);
        PowerMockito.when(securityserviceFeignDelegator.decrypt(any())).thenReturn(decrypted);
        PowerMockito.doNothing().when(vcodeFeignClient).verifyVCode(any());

        User user = new User();
        user.setUid(UUID.randomUUID().toString());
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
        PowerMockito.when(securityserviceFeignDelegator.decrypt(any())).thenReturn(decrypted);
        PowerMockito.doNothing().when(securityserviceFeignDelegator).setLoginPassword(any());
        PowerMockito.doNothing().when(userDao).updateUserStatusNull(any());
        Mockito.doNothing().when(loginPasswordService).resetLoginPassword(any());

        try {
            userService.setLoginPwd("", "", cjjId(), tdid(), deviceInfo, "1");
        } catch (Exception e) {
        }
    }


    @Test
    public void testSetCipherLoginPwd() throws Exception {

    }


    @Test
    public void testModifyLoginPwd() throws Exception {
        try {
            DecryptedResp decrypted = new DecryptedResp();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", uid());
            jsonObject.put("cipherOriLoginPwd", "xx");
            jsonObject.put("cipherNewLoginPwd", "xx");
            decrypted.setPlainRequest(jsonObject.toJSONString());
            decrypted.setSkVersion(1);
            PowerMockito.when(securityserviceFeignDelegator.decrypt(any())).thenReturn(decrypted);
            PowerMockito.doNothing().when(securityserviceFeignDelegator).verifyLoginPassword(any());
            PowerMockito.doNothing().when(securityserviceFeignDelegator).setLoginPassword(any());

            userService.modifyLoginPwd("aa", "aa");
        } catch (Exception e) {
            Assert.fail();
        }
    }


    @Test
    public void testLogin() throws Exception {
        try {
            DeviceInfo deviceInfo = new DeviceInfo();
            deviceInfo.setCjjId(cjjId());
            userService.login("c", "", deviceInfo, null);
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }
    }


    @Test
    public void testDoLogin() throws Exception {

    }


    @Test
    public void testProcessLogin2() throws Exception {
        User user = new User();
        user.setUid("lkdjfle");
        DeviceInfo deviceInfo = new DeviceInfo();
        UserVo userVo = new UserVo();
        Mockito.when(dozerMapper.map(any(), any())).thenReturn(userVo);
        Mockito.when(configs.getUserTokenPwdKmsSwitch()).thenReturn(0);
        Mockito.when(configs.getUserTokenPwd()).thenReturn("sefdfs5sefdfs5sefdfs5sefdfs5sefdfs5");

        WhiteListAccountConfig config = new WhiteListAccountConfig();
        config.setAppSet(new HashSet<>());
        config.setUidSet(new HashSet<>());
        config.getAppSet().add("hb");
        config.getUidSet().add("lkdjfle");
        Mockito.when(configs.getWhiteListAccountConfig()).thenReturn(config);

        Mockito.doNothing().when(sessionMapper).saveOrUpdateSessionButNotUpdateSessionId(any());
        Mockito.doNothing().when(longSessionMapper).saveOrUpdateSessionButNotUpdateSessionId(any());

        Mockito.when(configs.getTrustTokenPwd()).thenReturn("sefdfs5sefdfs5sefdfs5sefdfs5sefdfs5");
        Mockito.when(thirdPartyUserGzhProxy.getBindFromByUid(any(), any())).thenReturn(Collections.singletonList("sefdfs5sefdfs5sefdfs5sefdfs5sefdfs5"));
        Mockito.doNothing().when(taskExecutor).execute(any());


        userService.processLogin(user, deviceInfo, false, "VCODE_TYPE", null);
    }


    @Test
    public void testProcessLogin1() throws Exception {
        try {
            User user = new User();
            DeviceInfo deviceInfo = new DeviceInfo();
            userService.processLogin(user, deviceInfo, false, "VCODE_TYPE", null);
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }
    }


    @Test
    public void testInnerLogin() throws Exception {

    }


    @Test
    public void testVerifyDeviceByMobile() throws Exception {

    }


    @Test
    public void testVerifyDevice() throws Exception {
        List<String> uidWhiteList = Collections.singletonList("uid2");
        PowerMockito.when(configs.getUidWhiteListForDeviceVerify()).thenReturn(uidWhiteList);
        ParameterThreadLocal.setOs("i");
        ParameterThreadLocal.setIv(10217);
        PowerMockito.when(configs.getUserToCustomerSwitch()).thenReturn(0);
        List<UserAuthorizedDevice> authorizedDevices = Lists.newArrayList();
        PowerMockito.when(userAuthorizedDeviceMapper.getUserAuthorizedDevices(any())).thenReturn(authorizedDevices);
        PowerMockito.doNothing().when(closedUserService).validate(any());
        PowerMockito.doNothing().when(userAuthorizedDeviceMapper).saveUserAuthorizedDevices(any());

        userService.verifyDevice("uid1", new DeviceInfo());
    }

    @Test
    public void testVerifyDevice2() throws Exception {
        List<String> uidWhiteList = Collections.singletonList("uid2");
        PowerMockito.when(configs.getUidWhiteListForDeviceVerify()).thenReturn(uidWhiteList);
        ParameterThreadLocal.setOs("i");
        ParameterThreadLocal.setIv(10217);
        ParameterThreadLocal.setCjjId("cjjid");
        PowerMockito.when(configs.getUserToCustomerSwitch()).thenReturn(0);
        UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
        userAuthorizedDevice.setIdfaUuid("setIdfaUuid");
        userAuthorizedDevice.setCjjId("cjjid");

        List<UserAuthorizedDevice> authorizedDevices = Collections.singletonList(new UserAuthorizedDevice());
        PowerMockito.when(userAuthorizedDeviceMapper.getUserAuthorizedDevices(any())).thenReturn(authorizedDevices);
        PowerMockito.doNothing().when(closedUserService).validate(any());
        PowerMockito.doNothing().when(userAuthorizedDeviceMapper).saveUserAuthorizedDevices(any());

        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setIdfaUuid("setIdfaUuid");
        userService.verifyDevice("uid1", deviceInfo);
    }

    @Test
    public void testVerifyDevice3() throws Exception {
        List<String> uidWhiteList = Collections.singletonList("uid2");
        PowerMockito.when(configs.getUidWhiteListForDeviceVerify()).thenReturn(uidWhiteList);
        ParameterThreadLocal.setOs("i");
        ParameterThreadLocal.setIv(10217);
        ParameterThreadLocal.setCjjId("cjjid");
        PowerMockito.when(configs.getUserToCustomerSwitch()).thenReturn(0);
        UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
        userAuthorizedDevice.setIdfaUuid("setIdfaUuid");
        userAuthorizedDevice.setCjjId("cjjid");

        List<UserAuthorizedDevice> authorizedDevices = Collections.singletonList(userAuthorizedDevice);
        PowerMockito.when(userAuthorizedDeviceMapper.getUserAuthorizedDevices(any())).thenReturn(authorizedDevices);
        PowerMockito.doNothing().when(closedUserService).validate(any());
        PowerMockito.doNothing().when(userAuthorizedDeviceMapper).saveUserAuthorizedDevices(any());

        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setIdfaUuid("setIdfaUuid");
        userService.verifyDevice("uid1", deviceInfo);
    }

    @Test
    public void testVerifyDevice4() throws Exception {
        List<String> uidWhiteList = Collections.singletonList("uid2");
        PowerMockito.when(configs.getUidWhiteListForDeviceVerify()).thenReturn(uidWhiteList);
        ParameterThreadLocal.setOs("a");
        ParameterThreadLocal.setIv(10217);
        ParameterThreadLocal.setCjjId("cjjid");
        PowerMockito.when(configs.getUserToCustomerSwitch()).thenReturn(0);
        UserAuthorizedDevice userAuthorizedDevice = new UserAuthorizedDevice();
        userAuthorizedDevice.setIdfaUuid("setIdfaUuid");
        userAuthorizedDevice.setCjjId("cjjid");

        List<UserAuthorizedDevice> authorizedDevices = Collections.singletonList(userAuthorizedDevice);
        PowerMockito.when(userAuthorizedDeviceMapper.getUserAuthorizedDevices(any())).thenReturn(authorizedDevices);
        PowerMockito.doNothing().when(closedUserService).validate(any());
        PowerMockito.doNothing().when(userAuthorizedDeviceMapper).saveUserAuthorizedDevices(any());

        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setIdfaUuid("setIdfaUuid");
        userService.verifyDevice("uid1", deviceInfo);
    }


    @Test
    public void testOpenLogin() throws Exception {
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
        PowerMockito.when(configs.getCustomerGenerateUidSwitch()).thenReturn(1);
        PowerMockito.when(configs.getUserCancelReRegisterSwitch()).thenReturn(0);
        CustomerInfoRes customerInfoRes = new CustomerInfoRes();
        customerInfoRes.setUid("uid");
        PowerMockito.when(personasFeignClient.register(any())).thenReturn(customerInfoRes);
        //PowerMockito.doNothing().when(userMapper).save(any());
        //PowerMockito.doNothing().when(userMobileHashMapper).saveOrUpdate(any(),any());
        //PowerMockito.doNothing().when(userEventsProducer).signUpWithApi(any(),any());
        Mockito.when(configs.getUserTokenPwdKmsSwitch()).thenReturn(0);
        Mockito.when(configs.getUserTokenPwd()).thenReturn("sefdfs5sefdfs5sefdfs5sefdfs5sefdfs5");
        WhiteListAccountConfig config = new WhiteListAccountConfig();
        config.setAppSet(new HashSet<>());
        config.setUidSet(new HashSet<>());
        config.getAppSet().add("hb");
        config.getUidSet().add("lkdjfle");
        Mockito.when(configs.getWhiteListAccountConfig()).thenReturn(config);

        Mockito.doNothing().when(sessionMapper).saveOrUpdateSessionButNotUpdateSessionId(any());
        Mockito.doNothing().when(longSessionMapper).saveOrUpdateSessionButNotUpdateSessionId(any());

        Mockito.when(configs.getTrustTokenPwd()).thenReturn("sefdfs5sefdfs5sefdfs5sefdfs5sefdfs5");
        userService.openLogin("18888");
    }



    @Test
    public void testSaveUserAuthorizedDevices() throws Exception {
        try {
            PowerMockito.doNothing().when(closedUserService).validate(any());
            PowerMockito.doNothing().when(userAuthorizedDeviceMapper).saveUserAuthorizedDevices(any());
            userService.saveUserAuthorizedDevices(uid(), deviceInfo());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testDeleteVerifiedDevice() throws Exception {
        try {
            PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
            userService.deleteVerifiedDevice("", deviceInfo());

            User user = new User();
            user.setUid(UUID.randomUUID().toString());
            PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
            PowerMockito.when(configs.getUserToCustomerSwitch()).thenReturn(1);
            PowerMockito.doNothing().when(deviceInfoFeignClient).deleteVerifiedDevice(any());
            userService.deleteVerifiedDevice("", deviceInfo());

            PowerMockito.when(configs.getUserToCustomerSwitch()).thenReturn(0);
            PowerMockito.doNothing().when(userAuthorizedDeviceMapper).deleteAuthorizedDevice(any());
            userService.deleteVerifiedDevice("", deviceInfo());
        } catch (Exception e) {
            Assert.fail();
        }
    }


    @Test
    public void testVerifyCipherLoginPwd() throws Exception {
        try {
            PowerMockito.doNothing().when(securityserviceFeignDelegator).verifyLoginPassword(any());
            userService.verifyCipherLoginPwd(uid(), "", 1);
        } catch (Exception e) {
            Assert.fail();
        }
    }


    @Test
    public void testVerifyLoginPwd() throws Exception {
        DecryptedResp decrypted = new DecryptedResp();
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("mobile", mobile());
        jsonObject.put("cipherLoginPwd", "pwd");
        decrypted.setPlainRequest(jsonObject.toJSONString());
        PowerMockito.when(securityserviceFeignDelegator.decrypt(any())).thenReturn(decrypted);

        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(null);
        try {
            userService.verifyLoginPwd("", "");
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }

        User user = new User();
        user.setUid(uid());
        PowerMockito.when(userDao.findOneByMobileWithAllStatus(any())).thenReturn(user);
        PowerMockito.doNothing().when(securityserviceFeignDelegator).verifyLoginPassword(any());
        userService.verifyLoginPwd("", "");

    }


    @Test
    public void testTrustedLogin() throws Exception {

    }


    @Test
    public void testGenerateSessionId() throws Exception {
        WhiteListAccountConfig whiteListAccountConfig = new WhiteListAccountConfig();
        PowerMockito.doNothing().when(sessionMapper).saveSession(any());
        PowerMockito.when(configs.getWhiteListAccountConfig()).thenReturn(whiteListAccountConfig);
        String sessionId = userService.generateSessionId(uid());
        Assert.assertNotNull(sessionId);
    }


    @Test
    public void testLogout() throws Exception {
        try {
            PowerMockito.doNothing().when(sessionMapper).deleteSession(any());
            userService.logout(uid());
        } catch (Exception e) {
            Assert.fail(e.getMessage());
        }
    }


    @Test
    public void testUpdateUserProfile() throws Exception {
        try {
            PowerMockito.doNothing().when(sessionMapper).deleteSession(any());
            userService.updateUserProfile(uid(), "", "", "", 0, "", "");

            Assert.fail();
        } catch (Exception e) {
            // unit test
        }

    }


    @Test
    public void testUpdateUserProfileNoToken() throws Exception {
        try {
            PowerMockito.when(sensitiveWordsLookupService.isSensitiveWordContained(any())).thenReturn(true);
            userService.updateUserProfile(uid(), "xx", "", "", 0,"","");
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }

    }


    @Test
    public void testGetUserBasic() throws Exception {

        try {
            userService.getUserBasic(null, "");
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }

        User user = new User();
        user.setUid(uid());
        PowerMockito.when(userDao.getUserBasic(any())).thenReturn(user);

        try {
            Map<String, Object> userBasic = userService.getUserBasic(uid(), "81a188e2-d524-11e5-9b82-025381c27583");
            Assert.fail();
        } catch (Exception e) {
            // unit test
        }
    }

    @Mock
    private LongSessionMapper longSessionMapper;

    @Mock
    private SwitchConfig switchConfig;

    @Test
    public void testRefreshSessionUpdateTime() throws Exception{
        ParameterThreadLocal.setUid("uid");
        ParameterThreadLocal.setRequestChannel("channel");
        ParameterThreadLocal.setIv(123);

        PowerMockito.when(switchConfig.getLongSessionSwitch()).thenReturn(1);

        Map<String, Integer> map = new HashMap<>();
        map.put("channel", 123);

        PowerMockito.when(configs.getLongSessionInnerAppVersion()).thenReturn(map);

        PowerMockito.when(longSessionMapper.selectByUidAndAppName(any(), any())).thenReturn(null);
        userService.refreshSessionUpdateTime("1", "1", "1");
    }



    @Test
    public void testVerifyUserToken() throws Exception {

    }


    @Test
    public void testVerifySession() throws Exception {

    }


    @Test
    public void testGetUserInfo2() throws Exception {

    }


    @Test
    public void testGetUserInfo1() throws Exception {

    }


    @Test
    public void testGetUserInfoByMobile() throws Exception {

    }


    @Test
    public void testGetUserByMobile() throws Exception {

    }


    @Test
    public void testUpdateClosedUserMobile() throws Exception {

    }


    @Test
    public void testGetUserInfoByMobileWithAllStatus() throws Exception {

    }


    @Test
    public void testLockUserRegister() throws Exception {

    }


    @Test
    public void testUnlockUserRegister() throws Exception {

    }


    @Test
    public void testIsUserLockRegister() throws Exception {

    }


    @Test
    public void testVerifyDeviceByUid() throws Exception {

    }


    @Test
    public void testLoginByMobile() throws Exception {

    }


    @Test
    public void testLoginByUid() throws Exception {

    }


    @Test
    public void testIsVirtualMobile() throws Exception {

    }


    @Test
    public void testIsVirtualMobileWithException() throws Exception {

    }


    @Test
    public void testMobileCheck() throws Exception {

    }



    @Test
    public void testRegister() throws Exception {

    }


    @Test
    public void testCleanUserPendingMessage() throws Exception {

    }


    @Test
    public void testGetUidsByMobiles() throws Exception {

    }


    @Test
    public void testMobileNext() throws Exception {

    }


    @Test
    public void testVerifyId() throws Exception {

    }


    @Test
    public void testVerifyVcode() throws Exception {

    }


    @Test
    public void testInternalVerifyVcode() throws Exception {

    }


    @Test
    public void testSetLoginPwdWithOTP() throws Exception {

    }


    @Test
    public void testGetFirstLoginRecord() throws Exception {

    }


    @Test
    public void testGetExactFirstLoginRecord() throws Exception {

    }


    @Test
    public void testCleanUserLoginRecordJob() throws Exception {

    }


    @Test
    public void testCleanUserLoginRecord() throws Exception {

    }


    @Test
    public void testGetUidsByMobileFromDiffDs() throws Exception {

    }


    @Test
    public void testSetUnionLoginPasswordByUid() throws Exception {

    }


    @Test
    public void testQueryUidByMobile() throws Exception {

    }


    @Test
    public void testHasCancelHistory() throws Exception {

    }


    @Test
    public void testGetUserCancelDetail() throws Exception {

    }


    @Test
    public void testRun2() throws Exception {

    }


    @Test
    public void testRun1() throws Exception {

    }
}
