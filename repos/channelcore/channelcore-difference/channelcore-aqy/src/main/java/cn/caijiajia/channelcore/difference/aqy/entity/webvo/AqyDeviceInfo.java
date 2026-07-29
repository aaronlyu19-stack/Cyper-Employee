package cn.caijiajia.channelcore.difference.aqy.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 设备信息
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyDeviceInfo extends RestFulRequestBody {

    private static final long serialVersionUID = 1526939740120637310L;

    /**
     * 手机品牌
     */
    @NotBlank(message = "手机品牌不能为空")
    private String brand;
    /**
     * 设备类型
     */
    @NotBlank(message = "设备类型不能为空")
    private String osType;
    /**
     * 手机型号
     */
    @NotBlank(message = "手机型号不能为空")
    private String model;

    /**
     * mac地址
     */
    private String mac;

    /**
     * 手机imei
     */
    private String imei;

    /**
     * 手机imsi
     */
    @NotBlank(message = "手机imsi不能为空")
    private String imsi;

    /**
     * 手机序列号
     */
    @NotBlank(message = "手机序列号不能为空")
    private String deviceId;

    /**
     * 手机androidId
     */
    private String androidId;
    /**
     * wifi名称
     */
    private String wifiName;
    /**
     * wifi-mac
     */
    private String wifiMac;
    /**
     * 屏幕分辨率
     */
//    @NotBlank(message = "屏幕分辨率不能为空")
    private String screenResolution;
    /**
     * 网络状态 wifi/4g/3g/2g
     */
    private String networkStatus;
    /**
     * 是否有过root行为
     */
//    @NotBlank(message = "是否有过root行为不能为空")
    private String hasRoot;

    /**
     * 是否为模拟器
     */
//    @NotBlank(message = "是否为模拟器不能为空")
    private String isEmulator;

    /**
     * 运营商名称
     */
//    @NotBlank(message = "运营商名称不能为空")
    private String operater;

    /**
     * 系统版本号
     */
//    @NotBlank(message = "系统版本号不能为空")
    private String clientOsVersion;

    /**
     * 系统SDK版本
     */
//    @NotBlank(message = "系统SDK版本不能为空")
    private String clientOsVersionInt;

    /**
     * 外网IP地址
     */
//    @NotBlank(message = "外网IP地址不能为空")
    private String ip;

    /**
     * 内网IP地址
     */
    private String innerIp;

}
