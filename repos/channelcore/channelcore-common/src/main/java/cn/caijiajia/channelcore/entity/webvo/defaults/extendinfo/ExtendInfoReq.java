package cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.io.Serializable;
import java.util.Map;

/**
 * 渠道扩展信息
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("渠道扩展信息")
public class ExtendInfoReq implements Serializable {

    private static final long serialVersionUID = 1811899228825352395L;
    /**
     * 渠道扩展商户信息
     */
    @ApiModelProperty("渠道扩展商户信息")
    private ExtendMerchantInfoReq extendMerchantInfoReq;
    /**
     * 渠道埋点扩展信息
     */
    @ApiModelProperty("渠道埋点扩展信息")
    private ExtendTrackingInfoReq extendTrackingInfoReq;
    /**
     * 渠道其他扩展信息
     */
    @ApiModelProperty("渠道其他扩展信息")
    private ExtendOtherInfoReq extendOtherInfoReq;
    /**
     * 渠道绑卡扩展信息
     */
    @ApiModelProperty("渠道绑卡扩展信息")
    private ExtendCardInfoReq extendCardInfoReq;
    /**
     * 渠道设备扩展信息
     */
    @ApiModelProperty("渠道设备扩展信息")
    private ExtendDeviceInfoReq extendDeviceInfoReq;
    /**
     * 渠道交互扩展信息
     */
    @ApiModelProperty("渠道交互扩展信息")
    private ExtendMutualInfoReq extendMutualInfoReq;

    @ApiModelProperty("渠道人脸活体扩展信息")
    private ExtendFaceInfoReq extendFaceInfoReq;

    /**
     * 渠道扩展信息转成map
     * @return
     */
    public Map<String, Object> convertMap() {
        Map<String, Object> extMap = Maps.newHashMap();
        extMap.putAll(this.convertMap(extendMerchantInfoReq));
        extMap.putAll(this.convertMap(extendTrackingInfoReq));
        extMap.putAll(this.convertMap(extendOtherInfoReq));
        extMap.putAll(this.convertMap(extendCardInfoReq));
        extMap.putAll(this.convertMap(extendDeviceInfoReq));
        extMap.putAll(this.convertMap(extendMutualInfoReq));
        extMap.putAll(this.convertMap(extendFaceInfoReq));
        return extMap;
    }

    private Map<String, Object> convertMap(Object obj) {
        if (obj != null) {
            JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(obj));
            return jsonObject.getInnerMap();
        }
        return Maps.newHashMap();
    }
}
