package cn.caijiajia.lendengine.configuration;

import lombok.Data;

/**
 * 还享花路由配置
 *
 * @author 付晓飞
 * @date 2024/7/24 下午4:51
 */
@Data
public class FlashRouteConfig {

    /**
     * 重试次数
     */
    private int retryTimes = 1;

    /**
     * 兜底资方
     */
    private String bottomAssetId = "FOCUS_LOAN";

    /**
     * 资金包key
     */
    private String assetIdFactKey = "outputAssetId";

}
