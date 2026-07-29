package cn.caijiajia.user;

import cn.caijiajia.user.common.req.DeviceInfo;
import cn.caijiajia.user.domain.App;
import org.powermock.core.classloader.annotations.PowerMockIgnore;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@PowerMockIgnore({"javax.management.*","com.alibaba.fastjson.*"})
public class BaseTest {

    protected String uid() {
        return UUID.randomUUID().toString();
    }
    protected String mobile() {
        return String.format("180%s", ThreadLocalRandom.current().nextInt(10000000, 99999999));
    }
    protected String cjjId() {
        return UUID.randomUUID().toString().replace("-","").toLowerCase();
    }

    protected String idfa() {
        return UUID.randomUUID().toString();
    }

    protected String tdid() {
        return UUID.randomUUID().toString();
    }

    protected String oaid() {
        return UUID.randomUUID().toString();
    }

    protected String appName() {
        return "hb";
    }

    protected App getIosApp() {
        App app = getApp("i");
        return app;
    }

    protected App getAnApp() {
        App app = getApp("a");
        return app;
    }

    private App getApp(String osName) {
        App app = new App();
        app.setOsName("i");
        app.setAppName(appName());
        app.setCjjId(cjjId());
        app.setDeviceToken(UUID.randomUUID().toString());
        app.setIdfaUUID(idfa());
        app.setInnerAppVersion(1050900);
        app.setImei(UUID.randomUUID().toString());
        app.setPushProvider("testPushProvider");
        app.setOaid(UUID.randomUUID().toString());
        app.setTdId(UUID.randomUUID().toString());
        return app;
    }

    protected DeviceInfo deviceInfo(){
        DeviceInfo deviceInfo = new DeviceInfo();
        deviceInfo.setCjjId(cjjId());
        deviceInfo.setAppName(appName());
        deviceInfo.setChannel("hb");
        deviceInfo.setOsName("i");
        return deviceInfo;
    }
}
