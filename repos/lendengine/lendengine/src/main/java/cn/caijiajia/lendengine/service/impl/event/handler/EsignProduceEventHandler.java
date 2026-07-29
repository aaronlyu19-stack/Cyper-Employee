package cn.caijiajia.lendengine.service.impl.event.handler;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.EventType;
import cn.caijiajia.lendengine.service.event.handler.HandleResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * @author handian
 * @Date: 2021/9/27 4:57 下午
 * @Description: 协议生成
 */
@Slf4j
@Service
public class EsignProduceEventHandler extends BaseEventHandler {

    private final static String EVENT_PARAMS_KEY = "orderNo";

    @Autowired
    private IEsignService iesignService;

    @Override
    public HandleResult handle(Event event) throws CjjServerException {
        String evenData = getEvenData(event);
        if (StringUtils.isBlank(evenData)) {
            return HandleResult.success();
        }
        if (StringUtils.isBlank(evenData)) {
            log.warn("EsignProduceEventHandler必要参数不存在，忽略处理 event:" + JSONObject.toJSONString(event));
            return HandleResult.success();
        }
        String orderNo = evenData;
        try {
            iesignService.doProductContract(orderNo);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("协议生成异常", orderNo));
            return HandleResult.fail("协议生成异常，重试中" + e.getMessage());
        }
        return HandleResult.success();
    }


    @Override
    protected String getParamKey() {
        return EVENT_PARAMS_KEY;
    }

    @Override
    public String getEventType() {
        return EventType.EVENT_LENT_ESIGN;
    }
}
