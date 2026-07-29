package cn.caijiajia.lendengine.lendapply.service.resolver.entranceresolver;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;

import java.util.Set;

/**
 * @author limingliang
 */
public interface ILendApplyEntranceResolver {

    Set<BfLendApplyFlowEntranceEnum> entranceEnumSet();

    void arrangeForEntranceInput(LendApplyCommitInput input);
}
