package cn.caijiajia.hbloandeal.bo.supplement;


import cn.caijiajia.riskbizcore.common.constant.BlockSupplementInfoType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;


/**
 * 补件跳转-对客信息配置
 *
 * @author gyk
 * @date 2023/04/25 10:06 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplementJumpInfoConfig {

    // 单一补件流程
    private Map<BlockSupplementInfoType, SupplementSingleConfig> supplementSingleInfo;

    // 补件列表流程
    private SupplementSingleConfig supplementListInfo;

}
