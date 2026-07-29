package cn.caijiajia.feecalculator.service;

import cn.caijiajia.feecalculator.common.constant.Constants;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import com.google.common.collect.Maps;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class CommonService {

    public static void flowAddData(String flowScene) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put(Constants.SCENE_KEY, flowScene);
        FlowTraceContextThreadLocal.addBizData(dataMap);
    }

    public static void flowAddData(String bizSerial, String flowScene) {
        Map<String, String> dataMap = Maps.newHashMap();
        dataMap.put(Constants.SCENE_KEY, flowScene);
        dataMap.put(Constants.BIZ_FLOW_BIZ_SERIAL, bizSerial);
        FlowTraceContextThreadLocal.addBizData(dataMap);
    }
}
