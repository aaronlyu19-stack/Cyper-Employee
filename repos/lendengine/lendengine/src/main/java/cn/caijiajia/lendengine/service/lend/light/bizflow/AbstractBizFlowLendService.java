package cn.caijiajia.lendengine.service.lend.light.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import cn.caijiajia.lendengine.constant.LightFundRouteStepEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.LightRouteConstants;
import cn.caijiajia.lendengine.service.lend.v3.IBizFlowLendService;
import org.apache.commons.collections4.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zengxiaojie
 */
@Component
public abstract class AbstractBizFlowLendService extends BaseBizFlowProcess<LightLendRouteContext> implements IBizFlowLendService<LightLendRouteContext> {

    Logger logger = LoggerFactory.getLogger(AbstractBizFlowLendService.class);
    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Override
    protected ProcessResult doProcess(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        long start = System.currentTimeMillis();
        try {
            ProcessResult result = flowTraceProxyUtil.getBean(this.getClass()).doProcessAction(processContext, context);
            return result;
        } catch (Exception e) {
            logger.warn("轻资产路由bizflow异常!", e);
            return createErrorProcessResult(e.getMessage());
        } finally {
            String spendTime = (System.currentTimeMillis() - start) + "ms";

            if (MapUtils.isEmpty(context.getNodeExecuteCostTime())) {
                context.setNodeExecuteCostTime(new HashMap<>());
            }
            context.getNodeExecuteCostTime().put(getName() + "-" + System.currentTimeMillis(), spendTime);
        }
    }

    @Override
    public String getName() {
        return getBizNodeName();
    }

    protected void logWarn(LightFundRouteStepEnum stepEnum, String desc, LightLendRouteContext context, boolean printLog) {
        if (printLog) {
            LELog.warn(logger, null, () -> LogPayLoad.of(desc, context.getLendRouteReq().getUid()));
        }
        LogMonitorUtil.log(LightRouteConstants.LIGHT_ROUTE_V2_BIZ_KEY, () -> {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("bizType", context.getLendRouteReq().getBizType());
            jsonMap.put("desc", desc);
            jsonMap.put("step", stepEnum.getDecs());
            jsonMap.put("times", 1);
            jsonMap.put("uid", context.getLendRouteReq().getUid());
            return jsonMap;
        });
    }

}
