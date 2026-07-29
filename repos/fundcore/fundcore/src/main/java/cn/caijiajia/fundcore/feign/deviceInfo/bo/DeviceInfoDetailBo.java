package cn.caijiajia.fundcore.feign.deviceInfo.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 设备详情信息
 *
 * <p>用于存储用户设备的完整信息，包括硬件参数、网络状态、地理位置、系统信息等，
 * 主要用于风控分析、设备指纹识别和反欺诈场景</p>
 *
 * @author 黄士民
 * @date 2025/11/4 16:39
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DeviceInfoDetailBo {

    // ==================== 用户标识信息 ====================
    /**
     * 采集加加内部用户ID
     */
    private String cjjId;

    /**
     * 用户UID
     * 系统内部用户唯一标识
     */
    private String uid;

    // ==================== 设备基本信息 ====================
    /**
     * 操作系统类型
     * 如"Android"、"iOS"
     */
    private String os;

    /**
     * 设备品牌
     * 如"HUAWEI"、"Xiaomi"、"Apple"
     */
    private String brand;

    /**
     * 设备制造商
     * 如"HUAWEI"、"Xiaomi"、"Apple Inc."
     */
    private String manufacturer;

    /**
     * 设备型号
     * 如"Mate 40 Pro"、"iPhone 13"
     */
    private String model;

    /**
     * 是否为虚拟设备/模拟器
     * "true"表示是模拟器，"false"表示真实设备
     */
    private String isVirtual;

    /**
     * 是否越狱（iOS设备）
     * "true"表示已越狱
     */
    private String isJailBreak;

    /**
     * 是否Root（Android设备）
     * "true"表示已Root
     */
    private String isRoot;

    // ==================== 屏幕与显示信息 ====================
    /**
     * 屏幕密度（DPI）
     * 每英寸像素数，如"480"
     */
    private String density;

    /**
     * 屏幕高度（像素）
     * 如"2340"
     */
    private String heightPixels;

    /**
     * 屏幕宽度（像素）
     * 如"1080"
     */
    private String widthPixels;

    // ==================== 硬件标识信息 ====================
    /**
     * 设备指纹
     * 由多个设备特征组合生成的唯一标识字符串
     */
    private String fingerPrint;

    /**
     * CPU架构
     * 如"arm64-v8a"、"armeabi-v7a"
     */
    private String cpuAbi;

    /**
     * CPU序列号
     * 设备CPU的唯一标识
     */
    private String cpuSerial;

    /**
     * ICCID（集成电路卡识别码）
     * SIM卡的唯一标识号，20位数字
     */
    private String iccid;

    /**
     * IDFA/UUID
     * iOS广告标识符或通用唯一识别码
     */
    private String idfaUuid;

    /**
     * IMEI（国际移动设备识别码）
     * 手机设备的唯一标识，15位数字
     */
    private String imei;

    /**
     * IMSI（国际移动用户识别码）
     * SIM卡用户的唯一标识，15位数字
     */
    private String imsi;

    /**
     * Android设备ID
     * Android系统分配的唯一设备标识
     */
    private String androidId;

    /**
     * 设备序列号
     * Android Build.SERIAL或设备序列号
     */
    private String buildSerial;

    /**
     * 设备ID
     * 通用设备唯一标识
     */
    private String deviceId;

    // ==================== 网络信息 ====================
    /**
     * WiFi SSID（服务集标识）
     * 当前连接的WiFi网络名称
     */
    private String ssid;

    /**
     * WiFi BSSID（基本服务集标识）
     * 当前连接的WiFi路由器MAC地址
     */
    private String bssi;

    /**
     * 客户端IP地址
     * 设备当前的公网或内网IP
     */
    private String clientIp;

    /**
     * 客户端IP类型
     * 如"IPv4"、"IPv6"、"内网"、"公网"
     */
    private String clientIpType;

    /**
     * 客户端MAC地址
     * 设备网卡的物理地址
     */
    private String clientMac;

    /**
     * 蓝牙MAC地址
     * 设备蓝牙模块的物理地址
     */
    private String btMac;

    /**
     * 网络类型
     * 如"WiFi"、"4G"、"5G"、"3G"
     */
    private String networkType;

    /**
     * WiFi名称
     * 当前连接的WiFi网络名称（与ssid类似）
     */
    private String wifiName;

    /**
     * 是否使用VPN
     * true表示当前正在使用VPN连接
     */
    private boolean vpnUsed;

    // ==================== 地理位置信息 ====================
    /**
     * 国家
     * 如"中国"、"China"
     */
    private String country;

    /**
     * 省份
     * 如"广东省"、"北京市"
     */
    private String province;

    /**
     * 城市
     * 如"深圳市"、"广州市"
     */
    private String city;

    /**
     * 纬度
     * GPS定位纬度坐标，如"22.5431"
     */
    private String latitude;

    /**
     * 海拔高度（米）
     * GPS定位海拔高度
     */
    private String altitude;

    /**
     * 经度
     * GPS定位经度坐标，如"114.0579"
     */
    private String longitude;

    // ==================== 系统信息 ====================
    /**
     * 操作系统名称
     * 如"Android"、"iOS"
     */
    private String osName;

    /**
     * 操作系统版本
     * 如"13.0"、"16.4"
     */
    private String osVersion;

    /**
     * 用户手机名称
     * 用户自定义的设备名称，如"张三的iPhone"
     */
    private String userPhoneName;

    // ==================== 存储信息 ====================
    /**
     * 设备总存储空间（字节）
     * 设备内部存储的总容量
     */
    private long totalSpace;

    /**
     * 设备剩余存储空间（字节）
     * 设备内部存储的可用容量
     */
    private long freeSpace;

    /**
     * 可用内存（字节）
     * 设备当前可用的RAM内存
     */
    private long availableMemery;

    /**
     * 总内存（字节）
     * 设备RAM的总容量
     */
    private long memory;

    // ==================== 应用信息 ====================
    /**
     * 内部应用版本
     * 应用内部版本号，用于区分不同的构建版本
     */
    private String innerAppVersion;

    /**
     * 应用版本
     * 对外显示的应用版本号，如"3.2.1"
     */
    private String appVersion;

    /**
     * 渠道
     * 应用分发渠道，如"huawei"、"xiaomi"、"appstore"
     */
    private String channel;

    // ==================== 风控标识信息 ====================
    /**
     * Maxent设备ID
     * 第三方风控平台（Maxent）生成的设备唯一标识
     */
    private String maxentId;

    /**
     * 同盾设备ID
     * 第三方风控平台（同盾）生成的设备唯一标识
     */
    private String tdid;

    // ==================== 时间信息 ====================
    /**
     * 当前时间
     * 采集设备信息时的时间戳
     */
    private Date currentTime;

    /**
     * 设备出厂时间
     * 设备的生产日期或首次激活时间
     */
    private Date factoryTime;

    /**
     * 记录创建时间
     * 该设备信息记录的创建时间
     */
    private Date createdAt;

    /**
     * 记录更新时间
     * 该设备信息记录的最后更新时间
     */
    private Date updatedAt;
}