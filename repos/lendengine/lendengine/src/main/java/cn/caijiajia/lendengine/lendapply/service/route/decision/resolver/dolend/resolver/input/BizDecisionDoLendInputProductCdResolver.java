package cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.resolver.input;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.api.IBizDecisionDoLendInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.dto.BizDecisionDoLendReq;
import org.springframework.stereotype.Service;

/**
 * productCd输入项构建
 *
 * @author fuxiaofei
 * at 2022/6/22 2:03 下午
 */
@Service
public class BizDecisionDoLendInputProductCdResolver implements IBizDecisionDoLendInputResolver {

    @Override
    public IElementProvided elementProvided() {
        return BizDecisionDoLendElementEnum.PRODUCT_CD;
    }

    @Override
    public String resolve(BizDecisionDoLendReq req) {
        return req.getInput().getProductCd();
    }
}
