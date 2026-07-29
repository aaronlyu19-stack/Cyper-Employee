package cn.caijiajia.hbloandeal.util;

import cn.caijiajia.hbloandeal.common.bo.StageBo;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-15 16:09
 * @Description:
 */
public class StageBoUtil {

    public static cn.caijiajia.lendengine.common.bo.StageBo translate(StageBo source) {
        cn.caijiajia.lendengine.common.bo.StageBo target = new cn.caijiajia.lendengine.common.bo.StageBo();
        target.setStage(source.getKey());
        target.setText(source.getText());
        target.setDefaultStage(source.getDefaultFlag());
        target.setEnable(source.getEnable());
        return target;
    }
}
