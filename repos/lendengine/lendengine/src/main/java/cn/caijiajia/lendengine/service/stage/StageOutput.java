package cn.caijiajia.lendengine.service.stage;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @Auther: houjun
 * @Date: 2018/6/1 12:37
 * @Description:
 */
@Data
public class StageOutput {

    private List<StageDom> stageList = new ArrayList<>();


    public StageDom getByStage(Integer stage) {
        if (stageList == null)
            return null;
        for (StageDom sd : stageList) {
            if (Objects.equals(stage, sd.getStage()))
                return sd;
        }

        return null;
    }
}
