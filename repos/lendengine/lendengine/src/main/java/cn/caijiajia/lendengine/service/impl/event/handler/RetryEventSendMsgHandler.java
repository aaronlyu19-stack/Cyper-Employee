package cn.caijiajia.lendengine.service.impl.event.handler;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.EventType;
import cn.caijiajia.lendengine.service.event.handler.HandleResult;
import cn.caijiajia.rabbitmq.client.CjjRabbitTemplate;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * @author handian
 * @Date: 2021/9/27 4:57 下午
 * @Description:
 */
@Slf4j
@Service
public class RetryEventSendMsgHandler extends BaseEventHandler {

    public final static String MSG_TOPIC = "msgTopic";
    public final static String ROUTE_KEY = "routeKey";
    public final static String MSG_BODY = "msgBody";
    public final static String MSG_DELAY = "msgDelay";
    @Resource(name = "rabbitTemplate")
    private CjjRabbitTemplate rabbitTemplate;

    @Override
    public HandleResult handle(Event event) throws CjjServerException {
        String evenData = getEvenData(event);
        if (StringUtils.isBlank(evenData)) {
            return HandleResult.success();
        }
        Map map = JSONObject.parseObject(evenData, Map.class);
        if (map.containsKey(MSG_DELAY)) {
            rabbitTemplate.convertAndSend((String) map.get(MSG_TOPIC), (String) map.get(ROUTE_KEY), map.get(MSG_BODY), Long.parseLong(String.valueOf(map.get(MSG_DELAY))));
        } else {
            rabbitTemplate.convertAndSend((String) map.get(MSG_TOPIC), (String) map.get(ROUTE_KEY), map.get(MSG_BODY));
        }
        return HandleResult.success();
    }

    @Override
    public String getEventType() {
        return EventType.EVENT_RETRY_SEND_MSG;
    }


}
