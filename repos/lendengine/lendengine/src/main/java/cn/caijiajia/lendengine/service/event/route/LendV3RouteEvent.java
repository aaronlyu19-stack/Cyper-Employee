package cn.caijiajia.lendengine.service.event.route;

import org.springframework.context.ApplicationEvent;

public class LendV3RouteEvent<T> extends ApplicationEvent {
    private static final long serialVersionUID = 20432248506932428L;

    /**
     * Create a new ApplicationEvent.
     *
     * @param source the object on which the event initially occurred (never {@code null})
     */
    public LendV3RouteEvent(Object source) {
        super(source);
    }
}
