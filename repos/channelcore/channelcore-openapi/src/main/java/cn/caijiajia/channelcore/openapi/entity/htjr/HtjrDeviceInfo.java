package cn.caijiajia.channelcore.openapi.entity.htjr;

import lombok.*;

import java.io.Serializable;

/**
 * 设备信息
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrDeviceInfo implements Serializable {

    private static final long serialVersionUID = 2636585082146148548L;
    /**
     * 设备ip
     */
    private String ip;
    /**
     * 设备IMEI
     */
    private String Imei;
    /**
     * 网络类型，这个直接从客户端获取，取值无法控制，类型较多
     * 枚举：wifi、2g、3g、4g、5G、CMNET、CTNET、0、1、4、5、3GNET、3GWAP、CMTDS、GMTDS
     * 取不到的时候：
     * Unknow、unavailable、DEFAULT
     */
    private String internetType;
    /**
     * 纬度
     */
    private String latitude;
    /**
     * 经度
     */
    private String longitude;
    /**
     * Mac地址
     */
    private String mac;
    /**
     * 手机型号
     */
    private String model;
    /**
     * 手机品牌
     */
    private String phoneMarker;
    /**
     * 操作系统
     */
    private String os;
    /**
     * 连接wifi的mac地址
     */
    private String bssid;
    /**
     * 连接wifi的名称
     */
    private String ssid;
    /**
     * Sim的唯一标识
     */
    private String cid;
    /**
     * IOS设备信息
     */
    private String IDFA;
    /**
     * 设备oaid
     */
    private String oaid;
    /**
     * 客户端版本号
     */
    private String appVersion;
    /**
     * 系统类型
     */
    private String platform;
    /**
     * 手机系统版本号
     */
    private String osVersion;
    /**
     * Android id
     */
    private String androidId;
}
