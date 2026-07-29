package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.api.IBizDecisionElementOutputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.constants.BizDecisionHoldFuseAutomicElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author handian
 * @Date 2022/8/19 13:58
 * @Description:
 */
@Service
public class BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver implements IBizDecisionElementOutputResolver<BizDecisionHoldFuseAutomaticParamResp> {

    @Override
    public BizDecisionHoldFuseAutomaticParamResp resolve(Object value) {
        if (value == null) {
            return null;
        }
        List<StrategyBankInfoBo> strategyBankInfoBos = JSON.parseArray(JSONObject.toJSONString(value), StrategyBankInfoBo.class);
        BizDecisionHoldFuseAutomaticParamResp resp = new BizDecisionHoldFuseAutomaticParamResp();
        resp.setBankInfoBos(strategyBankInfoBos);
        return resp;
    }

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionHoldFuseAutomicElementEnum.BANK_INFO_LIST;
    }
}

