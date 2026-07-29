package cn.caijiajia.lendengine.service.lend.light.v2.p050sort;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.TraceNodeConstants;
import cn.caijiajia.lendengine.service.lend.bo.LightSortSparklingResult;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.tradecommon.logmonitor.service.TraceMonitor;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 轻资产排序策略后置处理节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:10 上午
 */
@Slf4j
@Service
public class LightSortPostProcessService extends AbstractBizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "轻资产排序策略后置处理节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        Map<String, Object> facts = processContext.getFacts();
        LELog.printByEnv(log, "sparkling output {}", JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect));
        LightSortSparklingResult sparklingResult = JSON.parseObject(JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect), LightSortSparklingResult.class);
        context.getLightFundInfo().getLightSortSparklingContext().setLightSortSparklingResult(sparklingResult);
        context.getLightFundInfo().setProcessAfterSort(sparklingResult.getSortBankNameList());
        context.getLightFundInfo().setBankList(sparklingResult.getBankList());
        context.getLightFundInfo().setSupportStages(sparklingResult.getSupportStages());
        TraceMonitor.addStep(context.getLendRouteReq().getTraceSerial(), TraceNodeConstants.LIGHT_FUND_SORT);
        return createSuccessProcessResult();
    }
}
