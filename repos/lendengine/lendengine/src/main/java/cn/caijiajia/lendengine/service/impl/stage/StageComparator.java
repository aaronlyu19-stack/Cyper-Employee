package cn.caijiajia.lendengine.service.impl.stage;

import cn.caijiajia.lendengine.service.stage.StageDom;

import java.util.Comparator;

/**
 * @Auther: houjun
 * @Date: 2018/6/1 13:52
 * @Description:
 */
public class StageComparator implements Comparator<StageDom> {
    @Override
    public int compare(StageDom p1, StageDom p2) {
        return p1.getStage().compareTo(p2.getStage());
    }
}
