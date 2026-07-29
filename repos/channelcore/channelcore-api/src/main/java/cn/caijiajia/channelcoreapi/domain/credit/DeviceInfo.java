package cn.caijiajia.channelcoreapi.domain.credit;

import cn.caijiajia.channelcoreapi.constants.credit.DeviceOsType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * 设备信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/3
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class DeviceInfo implements Serializable {

    private static final long serialVersionUID = -6233842300666862747L;
    /**
     * 设备ID
     */
    private String deviceId;
    /**
     * SIM 卡国际唯一编码
     */
    private String imsi;
    /**
     * 手机号
     */
    private String mobile;
    /**
     * 手机制造商
     */
    private String manufacturer;
    /**
     * 设备唯一编码
     */
    private String imei;
    /**
     * 腾云ID
     */
    private String tdid;
    /**
     * 广告标识符（iOS)
     */
    private String idfaUuid;
    /**
     * 手机型号
     */
    private String model;
    /**
     * 手机品牌
     */
    private String brand;
    /**
     * 集成电路卡识别码
     */
    private String iccid;
    /**
     * CPU指令集
     */
    private String cpuAbi;
    /**
     * CPU系列号
     */
    private String cpuSerial;
    /**
     * GPS 定位经度
     */
    private String longitude;
    /**
     * GPS 定位纬度
     */
    private String latitude;
    /**
     * GPS定位海拔
     */
    private String altitude;
    /**
     * 屏幕高度
     */
    private String heightPixels;
    /**
     * 屏幕宽度
     */
    private String widthPixels;
    /**
     * 屏幕密度
     */
    private String density;
    /**
     * LBS国家
     */
    private String country;
    /**
     * LBS省份
     */
    private String province;
    /**
     * LBS城市
     */
    private String city;
    /**
     * 网络状态 wifi/4g/3g/2g
     */
    private String networkType;
    /**
     * 是否为模拟器
     * true/false
     */
    private String isVirtual;
    /**
     * 是否有过root行为
     * true/false
     */
    private String isRoot;
    /**
     * App 版本
     */
    private String appName;
    /**
     * 请求渠道（hb,hb_ds,hb_cash,hb_pay等）
     */
    private String requestChannel;
    /**
     * ip地址
     */
    private String clientIp;
    /**
     * 设备名称（i ：IOS，a：安卓）
     */
    private String osName;
    /**
     * 系统版本号
     */
    private String osVersion;
    /**
     * wifi网络的名字
     */
    private String ssid;
    /**
     * 热点mac地址
     */
    private String bssi;
    /**
     * 设备指纹
     */
    private String fingerprint;
    /**
     * android系统给的一个唯一标识
     */
    private String androidId;
    /**
     * mac地址
     */
    private String clientMac;
    /**
     * 是否越狱
     * true/false
     */
    private String isJailBreak;
    /**
     * 设备类型
     */
    private DeviceOsType osType;
    /**
     * 用户设备名称
     */
    private String userPhoneName;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 设备唯一编码(IOS)
     */
    private String idfv;

}
