package cn.caijiajia.lendengine.service.lend.light.v2.p001whitelist;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.lend.light.LightLendRouteContext;
import cn.caijiajia.lendengine.service.lend.light.bizflow.AbstractBizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 轻资产路由白名单处理process 本process中只调用模仿标签获取白名单数据
 * 相较于老流程中，没有调用商务策略的逻辑
 *
 * @author: 黄昊
 * @date: 2025/5/20 2:44 PM
 */
@Service
@Slf4j
public class LightWlV2ProcessService extends AbstractBizFlowLendService {

    @Resource
    LendRouteInputKeyV3Service lendRouteInputKeyV3Service;

    @Resource
    private LightWlPostProcessService lightWhiteListMagicProcess;

    @Override
    public String getBizNodeName() {
        return "轻资产路由白名单处理节点-V2";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LightLendRouteContext> processContext, LightLendRouteContext context) {
        // 获取默认的入参
        processContext.getFacts().putAll(LendRouteInputKeyV3Service.defaultFactsLight(context));

        // 获取输入项数据
        Map<String, Object> inputs = lendRouteInputKeyV3Service.getLightRouteInputKeys(context, lendRouteInputKeyV3Service.getLightRouteInput());
        if (MapUtils.isNotEmpty(inputs)) {
            processContext.getFacts().putAll(inputs);
        }

        // 轻白名单魔方处理
        try {
            return lightWhiteListMagicProcess.lightWhiteListMagicProcess(processContext, context);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("轻资产路由白名单后置处理节点-调用魔方流程异常", processContext));
            return createSuccessProcessResult();
        }
    }
}
