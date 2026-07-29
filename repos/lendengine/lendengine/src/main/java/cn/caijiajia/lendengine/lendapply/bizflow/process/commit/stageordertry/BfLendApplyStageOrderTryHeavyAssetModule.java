package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.process.commit.stageordertry.base.BfLendApplyStageOrderTryCommonModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_STAGE_ORDER_TRY_HEAVY_ASSET)
public class BfLendApplyStageOrderTryHeavyAssetModule extends BfLendApplyStageOrderTryCommonModule {

    @Autowired
    private Configs configs;

    @Override
    protected boolean stageOrderTryForStageOrder(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        loanCoreStageOrderTryService.createOrderForStageOrder(input, lendApplyBo);
        return true;
    }
}
