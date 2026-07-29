package cn.caijiajia.lendfacade.common.req;

import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Map;

/**
 * 借款撮合请求
 */
@Data
@ApiModel(value = "借款撮合请求")
public class LendMatchRequest extends LendRouteRequest implements ILogExtend {

    @ApiModelProperty(value = "设备ID")
    private String cjjId;

    @ApiModelProperty(value = "设备信息")
    private JSONObject deviceInfo;

    @ApiModelProperty(value = "扩展信息")
    private Map<String, Object> extendInfo;

    @Override
    public Map<String, Object> logExtend() {
        return LendengineCommonUtils.assemblingLogExtend(this);
    }

    public Map<String, Object> fetchExtendInfo() {
        if (extendInfo == null) {
            extendInfo = Maps.newHashMap();
        }
        return extendInfo;
    }
}
