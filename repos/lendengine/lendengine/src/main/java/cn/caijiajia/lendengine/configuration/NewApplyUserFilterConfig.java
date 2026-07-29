package cn.caijiajia.lendengine.configuration;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 新户过滤配置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewApplyUserFilterConfig {

    /**
     * 需要过滤的渠道列表
     */
    private List<String> lendSourcesToFilter;

    /**
     * 新户特征代码
     */
    private String featureCode;

    /**
     * 支持的资金包列表
     */
    private List<String> supportAssetIds;

}
