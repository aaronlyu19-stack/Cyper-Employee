package cn.caijiajia.lendengine.lendapply.bizflow.util;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;

import java.time.Instant;
import java.util.Date;

/**
 * @author limingliang
 */
public class LeBizFlowBizContextUtils {

    private LeBizFlowBizContextUtils() {
    }

    public static void resetTimeContextBeforeDoLend(LendApplyBo.Time time) {
        time.setDoLendTime(Date.from(Instant.now()));
        time.setDockingLendResultQueryCount(0);
    }
}
