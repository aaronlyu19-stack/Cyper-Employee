package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto;

import cn.caijiajia.lendengine.lendapply.service.route.decision.dto.BizDecisionLendApplyReq;
import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class BizDecisionDoLendReq extends BizDecisionLendApplyReq {

    private String repayCardNo;
}
