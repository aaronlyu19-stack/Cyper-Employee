package cn.caijiajia.fundcore.events;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Setter
@Getter
public class CreditAvailableLimitEvent<E> extends ApplicationEvent {

    private static final long serialVersionUID = -2349578320586345960L;

    public CreditAvailableLimitEvent(String bank, E source) {
        super(source);
        this.bank = bank;
        this.source = source;
    }
    private String bank;

    private E source;
}
