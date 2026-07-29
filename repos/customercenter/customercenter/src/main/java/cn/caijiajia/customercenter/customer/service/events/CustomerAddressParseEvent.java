package cn.caijiajia.customercenter.customer.service.events;

import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

/**
 * 客户地址解析事件
 *
 * @author 黄士民
 * @date 2024/5/28 14:30
 */
@Setter
@Getter
public class CustomerAddressParseEvent extends ApplicationEvent {

    private static final long serialVersionUID = -3999685726949412483L;

    private CustomerAddressParseInfoBo customerAddressParseInfoBo;

    public CustomerAddressParseEvent(CustomerAddressParseInfoBo bo) {
        super(bo);
        this.customerAddressParseInfoBo = bo;
    }
}
