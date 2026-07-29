package cn.caijiajia.hbloandeal.borrow.bo;

import cn.caijiajia.hbloandeal.util.util.ArgsUtils;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName StageConfig
 * @Author wangzhenbin
 * @Date 2019/4/19 10:59 AM
 * @Version 1.0
 **/
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class StageConfig {

    private Map<String, List<StageUnit>> stageMaps = new HashMap<>();

    @Setter
    @Getter
    public static class StageUnit {
        private Integer stage;
        private String text;
        private Integer min;
        private Integer max;
        private boolean defaultStage = false;
        private boolean enable = false;

    }

    public List<StageUnit> getStageList(String bizType) {
        ArgsUtils.notNull(stageMaps, "stageMaps");
        List<StageUnit> stageList = stageMaps.get(bizType);
        if (stageList == null || stageList.isEmpty())
            stageList = stageMaps.get("defaultStages");
        ArgsUtils.notEmpty(stageList, "stageList");
        return stageList;
    }
}
