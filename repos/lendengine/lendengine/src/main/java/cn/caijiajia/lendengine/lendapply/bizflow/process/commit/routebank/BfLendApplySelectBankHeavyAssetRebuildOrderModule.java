package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank;

import cn.caijiajia.lendengine.common.constant.LoanServiceMapLeSceneEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.HeavyAssetStopPollingDeciderService;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideOutput;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_SELECT_BANK_HEAVY_ASSET_REBUILD_ORDER)
public class BfLendApplySelectBankHeavyAssetRebuildOrderModule extends BfLendApplySelectBankHeavyAssetCommonModule {

    @Autowired
    private HeavyAssetStopPollingDeciderService heavyAssetStopPollingDeciderService;

    @Override
    protected SimpleLendApplyReselectBankDecideOutput decideStopPolling(LendApplyCommitContext context) {
        return heavyAssetStopPollingDeciderService.decideStopPollingRebuildOrder(context);
    }

    @Override
    protected String selectBankScene() {
        return LoanServiceMapLeSceneEnum.HEAVY_LEND_ROUTE_REBUILD.getCode();
    }
}
