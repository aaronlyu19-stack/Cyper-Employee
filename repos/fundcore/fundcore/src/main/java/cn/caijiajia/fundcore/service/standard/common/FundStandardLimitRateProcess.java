package cn.caijiajia.fundcore.service.standard.common;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess;
import cn.caijiajia.fundcore.bo.trans.IDarkCheckTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.jasmine.RateLimiterClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 限流
 *
 * @author liuchenglong
 * @date 2021/12/29 下午3:05
 */
@Service
public class FundStandardLimitRateProcess extends AbstractStandardBizFlowProcess<IDarkCheckTransBo> {

    @Autowired
    private RateLimiterClient rateLimiterClient;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<IDarkCheckTransBo> processContext, IDarkCheckTransBo transBo) {
        String limitRateKey = Optional.ofNullable(configs.getLimitRateByScene())
                .map(sceneMap -> sceneMap.get(transBo.getBizSupport().name()))
                .map(limitMap -> limitMap.get(transBo.getBank()))
                .orElse(null);
        return Optional.ofNullable(limitRateKey).map(key -> {
            if (!rateLimiterClient.acquire(key)) {
                return createPausedProcessResult(String.format("%s:限流", transBo.getBizSupport().name()));
            }
            return createSuccessProcessResult();
        }).orElseGet(AbstractBizFlowProcess::createSuccessProcessResult);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
