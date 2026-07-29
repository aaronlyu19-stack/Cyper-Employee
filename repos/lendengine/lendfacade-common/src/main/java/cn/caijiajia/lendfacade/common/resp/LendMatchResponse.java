package cn.caijiajia.lendfacade.common.resp;

import cn.caijiajia.lendfacade.common.bo.LendBlockInfo;
import cn.caijiajia.riskbizcore.common.constant.RiskBizBlockType;
import cn.caijiajia.tradecommon.logmonitor.base.ILogExtend;
import cn.caijiajia.tradecommon.logmonitor.base.LogMonitorConstants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 借款撮合响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "借款撮合响应")
public class LendMatchResponse extends LendRouteResponse implements ILogExtend {

    @ApiModelProperty(value = "借款阻断信息")
    private LendBlockInfo lendBlockInfo;


    @Override
    public Map<String, Object> logExtend() {
        Map<String, Object> map = new HashMap();
        if (lendBlockInfo != null && RiskBizBlockType.FORCE_BLOCK.name().equals(lendBlockInfo.getRiskBlockType())) {
            map.put(LogMonitorConstants.RESP_CODE, RiskBizBlockType.FORCE_BLOCK.name());
            map.put(LogMonitorConstants.RESP_MSG, "强制阻断,流程终止");
        }
        return map;
    }
}
