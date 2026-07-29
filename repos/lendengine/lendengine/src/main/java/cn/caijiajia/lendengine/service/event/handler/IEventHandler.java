package cn.caijiajia.lendengine.service.event.handler;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.service.event.Event;

/**
 * @Auther: houjun
 * @Date: 2018/6/5 13:36
 * @Description:
 */
public interface IEventHandler {

    HandleResult handle(Event event) throws CjjServerException;

}
