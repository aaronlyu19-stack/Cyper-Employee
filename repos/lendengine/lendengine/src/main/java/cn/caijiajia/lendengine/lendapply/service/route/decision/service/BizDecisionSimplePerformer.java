package cn.caijiajia.lendengine.lendapply.service.route.decision.service;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.IElementProvided;
import cn.caijiajia.lendengine.lendapply.service.route.decision.constants.BizDecisionConstants;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BizDecisionSimplePerformer {

    public <T extends IElementProvided> Map<String, Object> resolveFactsOutput(List<T> factProvidedList, Map<String, Object> facts, String bizDesc) {
        Map<String, Object> factsOutput = Maps.newHashMap();
        Object outputRaw;
        if (facts.containsKey(BizDecisionConstants.OUTPUT)) {
            outputRaw = MapUtils.getObject(facts, BizDecisionConstants.OUTPUT);
        } else {
            // 兼容bizflow 1.5
            outputRaw = MapUtils.getObject(facts, BizDecisionConstants.NEW_RULES_TEMPLATE_RESULT);
            // 兼容bizflow 1.5
            if (outputRaw != null && outputRaw instanceof List) {
                outputRaw = ((List<?>) outputRaw).get(0);
            }
        }
        if (!(outputRaw instanceof Map)) {
            Object finalOutputRaw = outputRaw;
            LELog.warn(log, null, () -> LogPayLoad.of("业务决策输出不合法", finalOutputRaw, bizDesc));
            return factsOutput;
        }

        Map<String, Object> outputMap = (Map<String, Object>) outputRaw;

        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            Object value = MapUtils.getObject(outputMap, key);
            factsOutput.put(key, value);
        }

        return factsOutput;
    }

    public void removeFacts(Map<String, Object> facts, List<IElementProvided> factProvidedList) {
        for (IElementProvided fact : factProvidedList) {
            String key = fact.getKey();
            facts.remove(key);
        }
    }
}
