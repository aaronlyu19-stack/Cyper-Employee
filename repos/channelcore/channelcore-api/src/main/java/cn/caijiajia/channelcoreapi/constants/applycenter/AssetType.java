package cn.caijiajia.channelcoreapi.constants.applycenter;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 资金类型
 *
 * @author wangtaotao
 */

@Getter
@AllArgsConstructor
public enum AssetType {
    /**
     * 轻资产
     */
    LIGHT_ASSET,
    /**
     * 重资产
     */
    HEAVY_ASSET
}
