package cn.caijiajia.lendengine.service.impl.event.handler;


import cn.caijiajia.lendengine.base.LEConstants;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import cn.caijiajia.lendengine.service.event.Event;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.event.handler.IEventHandler;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.IDUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Arrays;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * @author handian
 * @Date 2021/12/16 15:33
 * @Description:
 */
@Slf4j
public abstract class BaseEventHandler<V> implements IEventHandler {

    /**
     * 默认paramKey
     */
    private final static String DEFAULT_EVENT_PARAMS_KEY = "paramKey";
    @Autowired
    private IEventService eventService;

    /**
     * 获取paramKey
     *
     * @return
     */
    protected String getParamKey() {
        return DEFAULT_EVENT_PARAMS_KEY;
    }

    /**
     * 获取event类型
     *
     * @return
     */
    protected abstract String getEventType();

    /**
     * 获取event数据
     *
     * @param event
     * @return
     */
    protected String getEvenData(Event event) {
        Args.notNull(event, "event");
        String simpleName = getClass().getSimpleName();
        if (!getEventType().equals(event.getEventType())) {
            throw ExceptionUtils.innerError(simpleName + "无法处理此类型的事件：" + event.getEventType());
        }
        String jsonStr = event.getEventData().get(getParamKey());
        if (StringUtils.isBlank(jsonStr)) {
            log.warn(simpleName + "必要参数不存在，忽略处理 event:" + JSONObject.toJSONString(event));
            return null;
        }
        return jsonStr;
    }

    /**
     * 构建event
     *
     * @param v
     * @param bizSerials
     * @return
     */
    private Event buildEvent(V v, String... bizSerials) {
        Args.notNull(v, "event参数v");
        return new Event(getEventType(), LendengineCommonUtils.asMap(getParamKey(), v instanceof String ? (String) v : JSONObject.toJSONString(v)),
                (Arrays.isNullOrEmpty(bizSerials) ? IDUtils.genId() : bizSerials[0]) + "_" + getEventType());
    }

    /**
     * 保存event
     *
     * @param v
     * @param bizSerials
     * @return
     */
    public String saveEvent(V v, String... bizSerials) {
        return eventService.saveEvent(buildEvent(v, bizSerials), LEConstants.SYSTEM);
    }

}
