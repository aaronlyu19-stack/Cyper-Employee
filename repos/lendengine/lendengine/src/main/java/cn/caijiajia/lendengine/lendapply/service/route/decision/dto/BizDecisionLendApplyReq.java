package cn.caijiajia.lendengine.lendapply.service.route.decision.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class BizDecisionLendApplyReq {

    private LendApplyCommitInput input;

    private LendApplyBo lendApplyBo;

}
