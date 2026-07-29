package cn.caijiajia.lendengine.lendapply.service.route.decision;

import cn.caijiajia.lendengine.common.bo.FundInfoV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.api.IBizDecisionCommonLendRouteInputResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.dto.BizDecisionCommonLendRouteReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.commonroute.service.BizDecisionCommonLendRouteResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionCommonLendRoutePerformer {

    @Autowired
    private BizDecisionCommonLendRouteResolverFactory bizDecisionCommonLendRouteResolverFactory;

    public Map<String, Object> fetchReqFacts(LendRouteV3Bo lendRouteV3Bo, List<BizDecisionBankRouteElementEnum> factProvidedList) {
        BizDecisionCommonLendRouteReq req = buildBaseBizDecisionReq(lendRouteV3Bo);
        if (lendRouteV3Bo.getAnnualFeeRate() != null) {
            // 轮询利率不为空时设置
            req.setActualAnnualFeeRate(String.valueOf(lendRouteV3Bo.getAnnualFeeRate()));
        }
        return simpleResolveFactsInput(factProvidedList, req);
    }

    public Map<String, Object> fetchReqFactsDownGrade(LendRouteV3Bo lendRouteV3Bo, FundInfoV3 fundInfoV3, List<BizDecisionBankRouteElementEnum> factProvidedList) {
        BizDecisionCommonLendRouteReq req = buildBaseBizDecisionReq(lendRouteV3Bo);
        updateBizDecisionReq(req, fundInfoV3, lendRouteV3Bo);
        return simpleResolveFactsInput(factProvidedList, req);
    }

    private <T extends IElementProvided> Map<String, Object> simpleResolveFactsInput(List<T> factProvidedList, BizDecisionCommonLendRouteReq req) {
        Map<String, Object> factsInput = Maps.newHashMap();
        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            IBizDecisionCommonLendRouteInputResolver resolver = bizDecisionCommonLendRouteResolverFactory.resolve(key);
            String value = ignoreException(() -> resolver.resolve(req), resolver);
            factsInput.put(key, value);
        }
        return factsInput;
    }

    private BizDecisionCommonLendRouteReq buildBaseBizDecisionReq(LendRouteV3Bo lendRouteV3Bo) {
        BizDecisionCommonLendRouteReq req = new BizDecisionCommonLendRouteReq();
        req.setUid(lendRouteV3Bo.getUid());
        req.setBizSerial(lendRouteV3Bo.getBizSerial());
        req.setBizType(lendRouteV3Bo.getBizType());
        req.setProductCd(lendRouteV3Bo.getProductCd());
        req.setLendAmount(lendRouteV3Bo.getLendAmount());
        req.setStage(lendRouteV3Bo.getStage());
        req.setCouponId(lendRouteV3Bo.getCouponId());
        req.setLendSource(LendSourceService.transferToAlias(lendRouteV3Bo.getLendSource()));
        req.setLendRouteWay(lendRouteV3Bo.getLendRouteWay());
        req.setHasUsedEquity(lendRouteV3Bo.isHasUsedEquity());
        return req;
    }

    private void updateBizDecisionReq(BizDecisionCommonLendRouteReq req, FundInfoV3 fundInfoV3, LendRouteV3Bo lendRouteV3Bo) {
        // 降级获取productCd修改，改为直接从营销方案获取（原方式兜底）
        String productCd = lendRouteV3Bo.fetchRepayTypeProductCdMap().get(fundInfoV3.getRepayTyeCode());
        if (StringUtils.isBlank(productCd)) {
            LELog.warn(log, null, () -> LogPayLoad.of("丘比特路由中未计算出productCd", req.getProductCd(), fundInfoV3));
            productCd = updateProductCd(req.getProductCd(), fundInfoV3);
        }
        req.setProductCd(productCd);
        req.setStage(fundInfoV3.getStage());
    }

    private String updateProductCd(String sourceProductCd, FundInfoV3 fundInfoV3) {
        if (RepaymentEnum.ANY_REPAY.name().equals(fundInfoV3.getRepayTyeCode())) {
            return BizTypeToProductCdConverter.switchForAnyRepay(sourceProductCd);
        } else if (RepaymentEnum.PLAN_REPAY.name().equals(fundInfoV3.getRepayTyeCode())) {
            return BizTypeToProductCdConverter.switchForPlanRepay(sourceProductCd);
        } else if (RepaymentEnum.FREE_REPAY.name().equals(fundInfoV3.getRepayTyeCode())) {
            return BizTypeToProductCdConverter.switchForFreeRepay(sourceProductCd);
        } else {
            LELog.warn(log, null, () -> LogPayLoad.of("丘比特路由中还款方式不合法", sourceProductCd, fundInfoV3));
            return sourceProductCd;
        }
    }

    private <T> T ignoreException(Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> "丘比特路由外部输入项构建发生异常");
            return null;
        }
    }

    private <T> T ignoreException(Supplier<T> supplier, IElementProvider elementProvider) {
        try {
            return supplier.get();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("丘比特路由外部输入项构建发生异常",
                    elementProvider.elementProvided().getKey(), elementProvider.elementProvided().getCaption()));
            return null;
        }
    }
}
