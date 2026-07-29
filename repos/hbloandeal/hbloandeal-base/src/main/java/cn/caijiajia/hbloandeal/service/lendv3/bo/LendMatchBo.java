package cn.caijiajia.hbloandeal.service.lendv3.bo;

import cn.caijiajia.lendfacade.common.bo.LendBlockInfo;
import cn.caijiajia.riskbizcore.common.constant.RiskBizBlockType;
import cn.caijiajia.tradecommon.logmonitor.base.LogMonitorConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 类的功能
 *
 * @author sjh
 * @date 2022/4/13 8:39 PM
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LendMatchBo extends LendRouteResponse implements ILogExtend{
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
