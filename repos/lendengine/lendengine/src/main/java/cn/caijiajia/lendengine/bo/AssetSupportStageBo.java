package cn.caijiajia.lendengine.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 资方支持分期金额信息
 *
 * @author: 黄昊
 * @date: 2025/4/27 11:46 AM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AssetSupportStageBo {

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 期数主键
     */
    private Integer key;
    /**
     * 最小分期金额
     */
    private Integer minAmt;
    /**
     * 最大分期金额
     */
    private Integer maxAmt;
    /**
     * 是否默认分期计划
     */
    private Boolean isDefault;
}
