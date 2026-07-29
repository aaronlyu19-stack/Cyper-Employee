package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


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
public class ExtendDeviceInfoReq extends RestFulRequestBody {

    private static final long serialVersionUID = 8893726293222556764L;
    /**
     * 手机品牌
     */
    @JSONField(name = "device_brand")
    @ApiModelProperty("手机品牌")
    private String brand;
    /**
     * 设备类型
     */
    @JSONField(name = "device_os_type")
    @ApiModelProperty("设备类型")
    private String osType;
    /**
     * 手机型号
     */
    @JSONField(name = "device_model")
    @ApiModelProperty("手机型号")
    private String model;
    /**
     * 手机imei
     */
    @JSONField(name = "device_imei")
    @ApiModelProperty("手机imei")
    private String imei;
    /**
     * 手机imsi
     */
    @JSONField(name = "device_imsi")
    @ApiModelProperty("手机imsi")
    private String imsi;
    /**
     * 手机序列号
     */
    @JSONField(name = "device_Id")
    @ApiModelProperty("手机序列号")
    private String deviceId;
    /**
     * 手机androidId
     */
    @JSONField(name = "device_android_id")
    @ApiModelProperty("手机androidId")
    private String androidId;
    /**
     * 手机iccid
     */
    @JSONField(name = "device_icc_id")
    @ApiModelProperty("手机iccid")
    private String iccid;
    /**
     * 手机mac地址
     */
    @JSONField(name = "device_client_mac")
    @ApiModelProperty("手机mac地址")
    private String clientMac;
    /**
     * 手机广告标识符IDFA
     */
    @JSONField(name = "device_idfa_uuid")
    @ApiModelProperty("手机广告标识符IDFA")
    private String idfaUuid;
    /**
     * wifi名称
     */
    @JSONField(name = "device_wifi_name")
    @ApiModelProperty("wifi名称")
    private String wifiName;
    /**
     * wifi名称
     */
    @JSONField(name = "device_wifi_mac")
    @ApiModelProperty("wifi名称")
    private String wifiMac;
    /**
     * 手机内存
     */
    @JSONField(name = "device_memory")
    @ApiModelProperty("手机内存")
    private String memory;
    /**
     * 手机存储空间
     */
    @JSONField(name = "device_total_space")
    @ApiModelProperty("手机存储空间")
    private String totalSpace;
    /**
     * 手机可用存储空间
     */
    @JSONField(name = "device_useful_space")
    @ApiModelProperty("手机可用存储空间")
    private String usefulSpace;
    /**
     * 屏幕分辨率
     */
    @JSONField(name = "device_screen_resolution")
    @ApiModelProperty("屏幕分辨率")
    private String screenResolution;
    /**
     * 网络状态
     */
    @JSONField(name = "device_network_status")
    @ApiModelProperty("网络状态")
    private String networkStatus;
    /**
     * 屏幕密度
     */
    @JSONField(name = "device_dpi")
    @ApiModelProperty("屏幕密度")
    private String dpi;
    /**
     * 屏幕高度
     */
    @JSONField(name = "device_height")
    @ApiModelProperty("屏幕高度")
    private String height;
    /**
     * 屏幕宽度
     */
    @JSONField(name = "device_width")
    @ApiModelProperty("屏幕宽度")
    private String width;
    /**
     * 手机电量
     */
    @JSONField(name = "device_power")
    @ApiModelProperty("手机电量")
    private String power;
}
