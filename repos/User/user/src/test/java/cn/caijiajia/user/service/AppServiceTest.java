package cn.caijiajia.user.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.user.BaseTest;
import cn.caijiajia.user.domain.App;
import cn.caijiajia.user.domain.AppChannel;
import cn.caijiajia.user.domain.Session;
import cn.caijiajia.user.domain.UserLoginRecord;
import cn.caijiajia.user.mapper.*;
import cn.caijiajia.user.producer.UserEventsProducer;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;

@RunWith(MockitoJUnitRunner.class)
public class AppServiceTest extends BaseTest {

    @InjectMocks
    private AppService appService;

    @Mock
    private AppMapper appMapper;

    @Mock
    private AppChannelMapper appChannelMapper;

    @Mock
    private UserChannelMapper userChannelMapper;

    @Mock
    private SessionMapper sessionMapper;

    @Mock
    private UserLoginRecordMapper userLoginRecordMapper;

    @Mock
    private UserEventsProducer userEventsProducer;

    @Test
    public void getOaidByCjjIdAndAppNameTest(){
        App app = new App();
        app.setOaid(UUID.randomUUID().toString());
        PowerMockito.when(appMapper.getAppByCjjId(any(), any())).thenReturn(app);
        String oaidByCjjIdAndAppName = appService.getOaidByCjjIdAndAppName(cjjId(), appName());
        Assert.assertNotNull(oaidByCjjIdAndAppName);

        // is null
        PowerMockito.when(appMapper.getAppByCjjId(any(), any())).thenReturn(null);
        oaidByCjjIdAndAppName = appService.getOaidByCjjIdAndAppName(cjjId(), appName());
        Assert.assertNull(oaidByCjjIdAndAppName);
    }

    @Test
    public void getAppCountTest(){
        PowerMockito.when(appMapper.countApp(any(), any())).thenReturn(1);
        Integer count = appService.getAppCount("", "hb");
        Assert.assertTrue(count == 1);
    }

    @Test
    public void checkIfIdfaExistsTest(){
        PowerMockito.when(appMapper.countApp(any(), any())).thenReturn(1);
        boolean b = appService.checkIfIdfaExists("");
        Assert.assertFalse(b);
    }

    @Test
    public void getAppChannelByLoginRecordTest(){
        // not null
        UserLoginRecord userLoginRecord = new UserLoginRecord();
        userLoginRecord.setAppName("hb");
        PowerMockito.when(appMapper.getAppByCjjIdAndAppName(any(), any())).thenReturn(null);
        PowerMockito.when(userLoginRecordMapper.getFuzzyFirstLoginRecord(any(), any())).thenReturn(userLoginRecord);
        appService.getAppChannelByLoginRecord(uid(), cjjId());

        userLoginRecord.setAppName("advisor");
        PowerMockito.when(userLoginRecordMapper.getFuzzyFirstLoginRecord(any(), any())).thenReturn(userLoginRecord);
        appService.getAppChannelByLoginRecord(uid(), cjjId());

        // is null
        PowerMockito.when(userLoginRecordMapper.getFuzzyFirstLoginRecord(any(), any())).thenReturn(null);
        AppChannel appChannelByLoginRecord = appService.getAppChannelByLoginRecord(uid(), cjjId());
        Assert.assertNull(appChannelByLoginRecord);
    }

    @Test
    public void getAppChannelV2Test(){

        // not null
        String channel = "hb";
        PowerMockito.when(userChannelMapper.getUserChannel(any())).thenReturn(channel);
        appService.getAppChannelV2(uid(), cjjId());

        // is null
        PowerMockito.when(userChannelMapper.getUserChannel(any())).thenReturn(null);
        PowerMockito.when(appChannelMapper.getAppChannelByCjjIdAndAppName(any(), any())).thenReturn(null);
        AppChannel appChannelV2 = appService.getAppChannelV2(uid(), cjjId());
        Assert.assertNull(appChannelV2);

    }

    @Test
    public void queryDeviceIdByUidAndAppNameTest(){
        Session session = new Session();
        session.setDeviceId(UUID.randomUUID().toString());

        // not null
        PowerMockito.when(sessionMapper.findSessionByUidAndAppName(any(), any())).thenReturn(session);
        appService.queryDeviceIdByUidAndAppName(uid(), appName());

        // is null
        PowerMockito.when(sessionMapper.findSessionByUidAndAppName(any(), any())).thenReturn(null);
        String result = appService.queryDeviceIdByUidAndAppName(uid(), appName());
        Assert.assertNull(result);
    }

    @Test
    public void getAppChannelTest(){
        Session session = new Session();
        session.setDeviceId(UUID.randomUUID().toString());

        // not null
        PowerMockito.when(sessionMapper.findSessionByUidAndAppName(any(), any())).thenReturn(session);
        PowerMockito.when(appChannelMapper.getAppChannelByCjjIdAndAppName(any(), any())).thenReturn(null);
        appService.getAppChannel(uid(), appName());

        // is null
        PowerMockito.when(sessionMapper.findSessionByUidAndAppName(any(), any())).thenReturn(null);
        appService.getAppChannel(uid(), appName());
    }


    @Test
    public void tdCallbackTest(){
        PowerMockito.when(appChannelMapper.save(any())).thenReturn(1);
        try {
            appService.tdCallback(new AppChannel());
        } catch (Exception e) {
            Assert.fail();
        }
    }

    @Test
    public void saveAppTest(){
        String cjjId = UUID.randomUUID().toString().toUpperCase();
        int innerAppVersion = 1050900;
        String tdid = UUID.randomUUID().toString();
        String osName = "i";
        String pushProvider = "AA";
        String deviceToken = UUID.randomUUID().toString();
        String idfaUUID = UUID.randomUUID().toString();
        String imei = "aaaa";
        String builtInChannel = "aaaa";
        String oaid = UUID.randomUUID().toString();
        String androidId = UUID.randomUUID().toString();


        // app is null
        PowerMockito.when(appMapper.getAppByCjjId(any(), any())).thenReturn(null);
        PowerMockito.doNothing().when(appMapper).addApp(any());
        PowerMockito.doNothing().when(userEventsProducer).sendDeviceActivationMsg(any());
        appService.saveApp(cjjId,innerAppVersion, tdid, osName, pushProvider,deviceToken, idfaUUID, imei, builtInChannel, oaid, androidId);

        // app not null
        App app = getIosApp();
        PowerMockito.when(appMapper.getAppByCjjId(any(), any())).thenReturn(app);
        PowerMockito.doNothing().when(appMapper).updateApp(any());
        PowerMockito.doNothing().when(userEventsProducer).sendDeviceActivationMsg(any());
        appService.saveApp(cjjId,innerAppVersion, tdid, osName, pushProvider,deviceToken, idfaUUID, imei, builtInChannel, oaid, androidId);
    }


}
