package cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.impl;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver.ILendApplyEntranceResolver;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.util.Args;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyEntranceHeavyAssetResolver implements ILendApplyEntranceResolver {

    @Override
    public Set<BfLendApplyFlowEntranceEnum> entranceEnumSet() {
        return Sets.newHashSet(BfLendApplyFlowEntranceEnum.HEAVY_ASSET);
    }

    @Override
    public void arrangeForEntranceInput(LendApplyCommitInput input) {
        Args.notNull(input.getBank(), "bank");
        Args.notNull(input.getAssetId(), "assetId");
        Args.notNull(input.getLendCardId(), "lendCardId");
        Args.notNull(input.getProductCd(), "productCd");
    }
}
