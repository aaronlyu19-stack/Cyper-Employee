package cn.sunline.cls.base.facility.event;

import cn.caijiajia.bizevent.service.EventProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 对接事件管理平台
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/9
 */
@Component
public class EventManager {
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private EventProducer eventProducer;

    /**
     * 事件发布
     */
    public void eventProduce(String eventCode, String uid, Object messageBody) {
        try {
            eventProducer.sendAsync(eventCode, System.currentTimeMillis(), uid, messageBody);
        } catch (Exception e) {
            log.error(String.format("eventCode %s eventProduce error", eventCode), e);
        }
    }
}
