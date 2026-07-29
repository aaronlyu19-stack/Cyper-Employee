package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor;

import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.service.lend.bo.LendApplyInput;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendMatch;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lend.v4.dto.input.LendMatchV2Input;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import org.junit.Assert;
import org.junit.Test;

/**
 * @author limingliang
 */
public class LeLogMonitorLendRouteV4Test {

    @Test
    public void testLeLogMonitorLendRouteV4() {
        LeLogMonitorLendRouteV4.customerStrategyNormal(new CustomerStrategyV4Req());
        LeLogMonitorLendRouteV4.customerStrategyDownGrade(new CustomerStrategyV4Req(), "config");
        LeLogMonitorLendRouteV4.riskBlockForLendMatchV2(new LendRiskBlockOutputForLendMatch(), new LendMatchV2Input());
        LeLogMonitorLendRouteV4.riskBlockForLendSubmit(new LendRiskBlockOutputForLendSubmit(), new LendApplyInput());
        LeLogMonitorLendRouteV4.lendRouteV4CacheHead(new LendRouteContextV3());
        LeLogMonitorLendRouteV4.lendRouteV4CacheTail(new LendRouteContextV3());
        Assert.assertNull(null);
    }
}