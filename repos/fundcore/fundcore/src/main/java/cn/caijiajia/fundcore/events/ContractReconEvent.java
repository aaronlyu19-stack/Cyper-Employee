package cn.caijiajia.fundcore.events;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

/**
 * 协议对账事件
 */
@Setter
@Getter
public class ContractReconEvent<E> extends ApplicationEvent {

    public ContractReconEvent(String bank,String assetId,E source) {
        super(source);
        this.bank = bank;
        this.source = source;
        this.assetId = assetId;
    }

    private String bank;

    private String assetId;

    private E source;

}
