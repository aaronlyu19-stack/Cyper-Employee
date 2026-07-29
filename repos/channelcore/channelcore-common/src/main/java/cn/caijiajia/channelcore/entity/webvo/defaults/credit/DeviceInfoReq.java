package cn.caijiajia.channelcore.entity.webvo.defaults.credit;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DeviceInfoReq {

    private String cjjId;
    /**
     * 设备类型
     */
    private String osType;
    private String altitude;
    private String appName;
    private String appVersion;
    /**
     * 手机品牌
     */
    private String brand;
    private String bssi;
    /**
     *渠道
     */
    private String channel;
    private String city;

    /**
     * ip地址
     */
    private String clientIp;
    /**
     * mac地址
     */
    private String clientMac;
    private String country;
    private String cpuAbi;
    private String cpuSerial;
    private String density;
    /**
     * 手机序列号
     */
    private String deviceId;
    private String deviceToken;
    private String fingerprint;
    private String heightPixels;
    private String iccid;
    private String idfaUuid;
    /**
     *手机imei
     */
    private String imei;
    /**
     * 手机imsi
     */
    private String imsi;
    private String innerAppVersion;
    private String isJailBreak;
    /**
     * 是否有过root行为
     */
    private String isRoot;
    /**
     * 是否为模拟器
     */
    private String isVirtual;
    private String latitude;
    private String longitude;
    private String manufacturer;
    private String mobile;
    /**
     * 手机型号
     */
    private String model;
    /**
     *网络状态 wifi/4g/3g/2g
     */
    private String networkType;
    private String osName;
    /**
     * 系统版本号
     */
    private String osVersion;
    private String province;
    private String pushProvider;
    private String ssid;
    private String startUid;
    private String tdid;
    private String userPhoneName;
    private String widthPixels;
    private String idfv;
    //短信列表
    private List<SmsForm> sms;
    private List<AppDataBo> appList;
    //r_c
    private String requestChannel;
    //android系统给的一个唯一标识
    private String androidId;

    @Data
    public static class SmsForm {
        private String smsPhone;
        private String smsTime;
        private String smsDirection;
        private String smsContent;
    }

    @Data
    public class AppDataBo {

        private String name;

        private String packageName;

        private String installTime;

        private boolean systemApp;

        private String appScheme;
    }
}
