package cn.caijiajia.fundcore.feign.obtiandata.resp.device;

import lombok.*;

import java.util.Date;

@Getter @Setter
public class DeviceDetailResp {
    private String cjjId;
    private String uid;
    private String os;
    private String brand;
    private String manufacturer;
    private String model;
    private String isVirtual;
    private String density;
    private String heightPixels;
    private String widthPixels;
    private String fingerPrint;
    private String cpuAbi;
    private String cpuSerial;
    private String iccid;
    private String idfaUuid;
    private String imei;
    private String imsi;
    private String ssid;
    private String bssi;
    private String clientIp;
    private String clientMac;
    private String country;
    private String province;
    private String city;
    private String isJailBreak;
    private String isRoot;
    private String latitude;
    private String altitude;
    private String longitude;
    private String networkType;
    private String osName;
    private String osVersion;
    private String userPhoneName;
    private String btMac;
    private Date currentTime;
    private boolean vpnUsed;
    private String buildSerial;
    private long totalSpace;
    private long freeSpace;
    private Date factoryTime;
    private String wifiName;
    private long availableMemery;
    private long memory;
    private String maxentId;
    private String tdid;
    private String deviceId;
    private String androidId;
    private String innerAppVersion;
    private String appVersion;
    private String channel;
}
