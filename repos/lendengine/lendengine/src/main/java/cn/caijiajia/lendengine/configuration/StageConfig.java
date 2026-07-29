package cn.caijiajia.lendengine.configuration;

import cn.caijiajia.lendengine.util.Args;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Auther: houjun
 * @Date: 2018/9/28 13:17
 * @Description:
 */
@Data
public class StageConfig {
    //<bizType,List<StageUnit>>
    private Map<String, List<StageUnit>> stageMaps = new HashMap<>();

    public List<StageUnit> getStageList(String bizType) {
        Args.notNull(stageMaps, "stageMaps");
        List<StageUnit> stageList = stageMaps.get(bizType);
        if (stageList == null || stageList.isEmpty())
            stageList = stageMaps.get("defaultStages");
        Args.notEmpty(stageList, "stageList");
        return stageList;
    }

    @Data
    public static class StageUnit {
        private Integer stage;
        private String text;
        private Integer min;
        private Integer max;
        private boolean defaultStage = false;
        private boolean enable = false;

    }

}
