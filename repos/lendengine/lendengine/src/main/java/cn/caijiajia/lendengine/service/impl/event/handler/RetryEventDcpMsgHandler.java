package cn.caijiajia.lendengine.service.impl.event.handler;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.EventType;
import cn.caijiajia.lendengine.service.event.handler.HandleResult;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author handian
 * @Date: 2021/9/27 4:57 下午
 * @Description:
 */
@Slf4j
@Service
public class RetryEventDcpMsgHandler extends BaseEventHandler {

    @Autowired
    private LendFunctionService lendFunctionService;

    @Override
    public HandleResult handle(Event event) throws CjjServerException {
        String evenData = getEvenData(event);
        if (StringUtils.isBlank(evenData)) {
            return HandleResult.success();
        }
        JSONObject message = JSONObject.parseObject(evenData);
        lendFunctionService.updateBxOrderEventStatus(message.getString("orderNo"), message.getString("orderStatus"), message.getString("seqNo"));
        return HandleResult.success();
    }


    @Override
    public String getEventType() {
        return EventType.EVENT_RETRY_DCP_MSG;
    }

}
