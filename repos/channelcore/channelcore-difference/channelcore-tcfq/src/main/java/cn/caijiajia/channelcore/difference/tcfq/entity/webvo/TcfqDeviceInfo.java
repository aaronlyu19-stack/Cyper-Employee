package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * <pre>
 * 设备信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqDeviceInfo extends RestFulRequestBody {
    private static final long serialVersionUID = -2616403516699501990L;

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
     * 手机imei
     */
    private String imei;
    /**
     * 手机imsi
     */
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
     * 手机iccid
     */
    private String iccid;
    /**
     * 手机mac地址
     */
    private String clientMac;
    /**
     * 手机广告标识符IDFA
     */
    private String idfaUuid;
    /**
     * wifi名称
     */
    private String wifiName;
    /**
     * wifi-mac
     */
    private String wifiMac;
    /**
     * 手机内存
     */
    private String memory;
    /**
     * 手机存储空间
     */
    private String totalSpace;
    /**
     * 手机可用存储空间
     */
    private String usefulSpace;
    /**
     * 屏幕分辨率
     */
    private String screenResolution;
    /**
     * 状态
     */
    private String networkStatus;
    /**
     * 屏幕密度
     */
    private String dpi;
    /**
     * 屏幕高度
     */
    private String height;
    /**
     * 屏幕宽度
     */
    private String width;
    /**
     * 手机电量
     */
    private String power;
}
