package cn.caijiajia.lendengine.configuration;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by wangyang on 2018/1/24.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendAssetIdConfigBo {
    //无缝
    private Map<String, AssetInfo> wfAssetIdMap;
    //导流
    private Map<String, AssetInfo> dlAssetIdMap;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class AssetInfo {
        private String title;
        private String describe;
    }
}
