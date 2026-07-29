package cn.caijiajia.repayengine.service.event.handler;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.repayengine.service.event.Event;

/**
 * @author houjun
 * @date 2018/6/5 13:36
 */
public interface IEventHandler {

    HandleResult handle(Event event) throws CjjServerException;
}
