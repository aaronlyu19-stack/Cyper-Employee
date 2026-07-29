package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.FlowOrder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class FundConfigV3Service extends BizFlowLendService {

    @Autowired
    Configs configs;

    @Autowired
    private CusStrategyV3Service cusStrategyV3Service;

    @Override
    public String getBizNodeName() {
        return "资金配置节点";
    }

    @Override
    @FlowOrder
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 context) {
        // 异步执行取数
        asyncProcess(context);
        setFundInfoValues(context);
        return createSuccessProcessResult();
    }


    private void setFundInfoValues(LendRouteContextV3 context) {
        context.getFundInfoV3().setAssetIdWithBankAssetIdDict(buildAssetIdDictMap(k -> k));
        context.getFundInfoV3().setAssetIdWithBankDict(buildAssetIdDictMap(k -> StringUtils.substringBefore(k, "-")));
    }

    private Map<String, String> buildAssetIdDictMap(Function<String, String> function) {
        Map<String, String> map = new HashMap<>();
        configs.getFundsPartnerConfig().forEach((k, v) -> {
            String s;
            if (StringUtils.isNotEmpty(s = function.apply(k))) {
                map.put(v.getAssetId(), s);
            }
        });
        return map;
    }

    /**
     * 异步执行取数
     *
     * @param context       路由上下文
     */
    private void asyncProcess(LendRouteContextV3 context) {
        // 异步查询额度
        cusStrategyV3Service.asyncQueryLimitResult(context.getLendRouteBoV3(), context);
    }

}
