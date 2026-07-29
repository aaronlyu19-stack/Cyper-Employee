package cn.caijiajia.lendengine.lendcommonservice.event.publish;

import org.springframework.context.ApplicationEvent;

public class EventBo<T> extends ApplicationEvent {
    private static final long serialVersionUID = 4487061197343692536L;

    public EventBo(Object source) {
        super(source);
    }

}
