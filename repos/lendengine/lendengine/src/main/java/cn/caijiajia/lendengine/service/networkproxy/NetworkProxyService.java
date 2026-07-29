package cn.caijiajia.lendengine.service.networkproxy;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.configuration.NetworkProxyConfig;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionGeneralPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyCodeResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.dto.BizDecisionNetworkProxyParamReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.output.BizDecisionNetworkProxyOutputEnabledResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.networkproxy.resolver.output.BizDecisionNetworkProxyOutputProxyCodeResolver;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.lendapply.service.middleware.async.LeCommonThreadPoolExecutor;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeReq;
import cn.caijiajia.lendengine.service.networkproxy.dto.NetworkProxyCodeResp;
import cn.caijiajia.lendengine.service.networkproxy.service.NetworkProxyBuilder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static cn.caijiajia.lendengine.service.networkproxy.service.NetworkProxyBuilder.*;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class NetworkProxyService {

    @Autowired
    private BizDecisionGeneralPerformer bizDecisionGeneralPerformer;

    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;

    @Autowired
    private BizDecisionNetworkProxyOutputEnabledResolver bizDecisionNetworkProxyOutputEnabledResolver;

    @Autowired
    private BizDecisionNetworkProxyOutputProxyCodeResolver bizDecisionNetworkProxyOutputProxyCodeResolver;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private LeCommonThreadPoolExecutor executor;

    @SuppressWarnings("java:S5411")
    public NetworkProxyCodeResp fetchProxyCode(NetworkProxyCodeReq networkProxyCodeReq) {
        NetworkProxyConfig networkProxyConfig = configFunctions.networkProxyConfig();
        if (!networkProxyConfig.getEnabled()) {
            return NetworkProxyBuilder.buildForBlockedByConfig();
        }
        if (StringUtils.isNotBlank(networkProxyCodeReq.getBank())
                && UserAccTypeCode.LIGHT_ASSET == facadeFundConfigClient.userAccTypeCode(networkProxyCodeReq.getBank())) {
            return buildForLightAsset();
        }
        return doFetchProxyCode(networkProxyCodeReq, networkProxyConfig);
    }

    private NetworkProxyCodeResp doFetchProxyCode(NetworkProxyCodeReq networkProxyCodeReq, NetworkProxyConfig networkProxyConfig) {

        ParameterThreadLocal.setUid(networkProxyCodeReq.getUid());
        GeneralStrategyReq<BizDecisionNetworkProxyParamReq> generalStrategyReq = buildGeneralStrategyReq(networkProxyCodeReq);

        CompletableFuture<GeneralStrategyResp> future = CompletableFuture.supplyAsync(() ->
                bizDecisionGeneralPerformer.launch(generalStrategyReq), executor.executorImmediate());

        GeneralStrategyResp generalStrategyResp;
        try {
            generalStrategyResp = future.get(networkProxyConfig.getTimeoutMilliseconds(), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            LELog.warn(log, e, () -> LogPayLoad.of("网络代理决策执行超时: " + networkProxyConfig.getTimeoutMilliseconds(), generalStrategyReq));
            return buildForBlockedByTimeout(networkProxyConfig.getTimeoutMilliseconds());
        } catch (InterruptedException e) {
            LELog.warn(log, e, () -> LogPayLoad.of("网络代理决策执行时被中断", generalStrategyReq));
            Thread.currentThread().interrupt();
            return buildForBlockedDefault(e.getMessage());
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("网络代理决策执行时异常", generalStrategyReq));
            return buildForBlockedDefault(e.getMessage());
        }

        Boolean enabled = bizDecisionNetworkProxyOutputEnabledResolver.resolve(generalStrategyResp.getParamRespMap());
        BizDecisionNetworkProxyCodeResp paramResp = bizDecisionNetworkProxyOutputProxyCodeResolver.resolve(generalStrategyResp.getParamRespMap());
        return buildNetworkProxyCodeResp(networkProxyCodeReq, enabled, paramResp);
    }
}
