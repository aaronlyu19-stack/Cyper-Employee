package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.collections4.MapUtils;

import java.util.Map;

/**
 * @author limingliang
 * @date 2018/7/30
 * @Description:
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlockLendConfig {
    /**
     * 被判为异常订单的阈值时间
     */
    Map<String, Integer> blockThresholdBanks;
    /**
     * 资金方列表，当前用于确定是否可以手动处理异常订单。
     */
    Map<String, Boolean> manualHandleBanks;

    /**
     * 判断手动处理资金方列表是否为空
     *
     * @param config 异常订单配置
     * @return 是否为空
     */
    public static boolean isManualHandleNotEmpty(BlockLendConfig config) {
        if (config != null) {
            return MapUtils.isNotEmpty(config.manualHandleBanks);
        }
        return false;
    }

}
