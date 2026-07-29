package cn.caijiajia.customercenter.customer.service.events;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 客户发送事件处理类
 *
 * @author 黄士民
 * @date 2024/5/28 14:26
 */
@Service
public class CustomerAddressEventService {

    @Resource
    private ApplicationContext applicationContext;


    /**
     * 开始发送地址解析结果事件
     *
     * @param customerAddressParseInfoBo 地址解析结果信息
     */
    public void pushCustomerAddressParseEventListener(CustomerAddressParseInfoBo customerAddressParseInfoBo) {
        LogUtil.info("发送地址解析事件", "CustomerAddressEventService", customerAddressParseInfoBo);
        try {
            applicationContext.publishEvent(new CustomerAddressParseEvent(customerAddressParseInfoBo));
        } catch (Exception e) {
            LogUtil.warn("发送地址解析事件异常", "CustomerAddressEventService", e, customerAddressParseInfoBo);
        }
    }

}
