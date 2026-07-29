package cn.caijiajia.lendengine.service.lend.light.v2.p060vt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.service.lend.bo.LightVtSparklingResult;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.lendengine.service.lend.light.LightRouteConstants.*;

/**
 * 轻资产对客话术后置处理节点
 *
 * @author 付晓飞
 * @date 2022/10/10 10:10 上午
 */
@Slf4j
@Service
public class LightVtPostProcessService extends AbstractBizFlowLendService {

    @Override
    public String getBizNodeName() {
        return "轻资产对客话术后置处理节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        Map<String, Object> facts = processContext.getFacts();
        LELog.printByEnv(log, "sparkling output {}", JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect));
        LightVtSparklingResult sparklingResult = JSON.parseObject(JSON.toJSONString(facts, SerializerFeature.DisableCircularReferenceDetect), LightVtSparklingResult.class);
        LendRouteV3Resp lightLendRouteResp = Optional.ofNullable(context.getLendRouteResp()).orElseGet(LendRouteV3Resp::new);
        context.setLendRouteResp(lightLendRouteResp);
        lightLendRouteResp.setResultNo(sparklingResult.getResultNo());
        lightLendRouteResp.setAppLayout("N");
        lightLendRouteResp.setLightPreLoan(false);
        lightLendRouteResp.setLoanAllow(LOAN_ALLOW_TYPE_0);
        lightLendRouteResp.setLoanMsg(TradeUtils.nvl(sparklingResult.getReason(), DEFAULT_LOAN_MSG));
        lightLendRouteResp.setLoanCode(LIGHT_PRELOAN_NO_ASSET_CODE);
        context.setLendRouteResp(lightLendRouteResp);
        return createSuccessProcessResult();
    }
}
