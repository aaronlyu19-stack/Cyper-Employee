package cn.caijiajia.hbloandeal.service.lendv3.tryLend.manage;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendResolverContainer;
import cn.caijiajia.hbloandeal.service.lendv2.component.TryLendResolverLogInterceptor;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.RiskBlockAndLendRouteResolver;
import cn.caijiajia.hbloandeal.service.lendv3.heavy.StructureTryLendResolver;
import cn.caijiajia.hbloandeal.service.lendv3.light.LendMatchCheckResolver;
import cn.caijiajia.hbloandeal.service.lendv3.light.LightRouteFailSuperLoanResolver;
import cn.caijiajia.hbloandeal.service.lendv3.light.StructureLightTryLendResolver;
import com.google.common.collect.ImmutableList;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Slf4j
@Service
public class TryLendLightHeavyManage {

    @Resource(name = "lightRouteFailSuperLoanResolver")
    private LightRouteFailSuperLoanResolver lightRouteFailSuperLoanResolver;

    @Resource(name = "lendMatchCheckResolver")
    private LendMatchCheckResolver lendMatchCheckResolver;

    @Resource(name = "riskBlockAndLendRouteResolver")
    private RiskBlockAndLendRouteResolver riskBlockAndLendRouteResolver;

    @Resource(name = "structureTryLendResolver")
    private StructureTryLendResolver structureTryLendResolver;

    @Resource(name = "structureLightTryLendResolver")
    private StructureLightTryLendResolver structureLightTryLendResolver;

    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    /**
     * 借款trylend处理分流
     *
     * @param req trylend请求参数
     * @return trylend结果
     */
    public TryLendV2Resp tryLend(TryLendV2Req req) {
        //轻重分支
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(req.getAccountType())) {
            return flowTraceProxyUtil.getBean(this.getClass()).lightProcessing(req);
        } else if (AccountType.ACCOUNT_TYPE_HEAVY.equals(req.getAccountType())) {
            return flowTraceProxyUtil.getBean(this.getClass()).heavyProcessing(req);
        } else {
            return null;
        }
    }


    /**
     * 轻资产分支
     *
     * @param req trylend请求参数
     * @return trylend结果
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRYLEND_CLICKLEND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public TryLendV2Resp lightProcessing(@FlowNodeBizData(type = ContextBizDataType.PROXY) TryLendV2Req req) {
        return new LendResolverContainer<TryLendV2Req, TryLendV2Resp>()
                .ofLendResolver(
                        ImmutableList.of(
                                lightRouteFailSuperLoanResolver,
                                lendMatchCheckResolver,
                                structureLightTryLendResolver
                        )
                ).ofInterceptor(
                        ImmutableList.of(new TryLendResolverLogInterceptor())
                )
                .resolveLendProcess(req);
    }

    /**
     * 重资产分支
     *
     * @param req trylend请求参数
     * @return trylend结果
     */
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_TRYLEND_CLICKLEND, contextSourceType = ContextSourceType.METHOD_PARAM)
    public TryLendV2Resp heavyProcessing(@FlowNodeBizData(type = ContextBizDataType.PROXY) TryLendV2Req req) {
        //主营借款流程
        return new LendResolverContainer<TryLendV2Req, TryLendV2Resp>()
                .ofLendResolver(
                        ImmutableList.of(
                                lendMatchCheckResolver,
                                riskBlockAndLendRouteResolver,
                                structureTryLendResolver
                        )
                ).ofInterceptor(
                        ImmutableList.of(new TryLendResolverLogInterceptor())
                )
                .resolveLendProcess(req);
    }
}
