package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资方和代理code数据
 *
 * @author 付晓飞
 * @date 2024/3/27 9:49 上午
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IpAssetBo {

    /**
     * 资方code
     */
    private String assetBank;

    /**
     * 代理code
     */
    private String proxyCode;

}
