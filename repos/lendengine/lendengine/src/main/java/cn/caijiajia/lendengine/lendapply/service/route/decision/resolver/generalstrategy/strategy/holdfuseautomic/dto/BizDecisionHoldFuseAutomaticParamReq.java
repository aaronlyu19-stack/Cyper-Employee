package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.api.IGeneralStrategyParamReq;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * @author handian
 * @Date 2022/8/19 13:41
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BizDecisionHoldFuseAutomaticParamReq implements IGeneralStrategyParamReq {

    private Map<String, Object> facts;


}
