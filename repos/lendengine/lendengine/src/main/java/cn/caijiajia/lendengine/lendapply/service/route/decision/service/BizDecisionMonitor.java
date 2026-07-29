package cn.caijiajia.lendengine.lendapply.service.route.decision.service;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvider;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;

/**
 * @author limingliang
 */
@Slf4j
public class BizDecisionMonitor {

    private BizDecisionMonitor() {
    }

    public static <T extends IElementProvider> void elementParseError(T service, Object value) {
        LELog.warn(log, null, () -> LogPayLoad.of("业务决策结果解析失败: " + value, service.getClass().getSimpleName(), service.elementProvided().getClass().getSimpleName(), service.elementProvided().getCaption()));
    }
}
