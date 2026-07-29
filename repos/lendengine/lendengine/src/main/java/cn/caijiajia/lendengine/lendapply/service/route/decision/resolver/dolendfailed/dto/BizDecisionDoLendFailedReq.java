package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolendfailed.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.SimpleBankInfo;
import cn.caijiajia.lendengine.lendapply.service.route.decision.dto.BizDecisionLendApplyReq;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @author limingliang
 */
@Getter
@Setter
public class BizDecisionDoLendFailedReq extends BizDecisionLendApplyReq {

    private List<SimpleBankInfo> failedBankList;

}
