package cn.caijiajia.customercenter.customer.service.events.listeners;

import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.bo.CustomerAddressParseInfoBo;
import cn.caijiajia.customercenter.customer.service.ICustomerAddressParseService;
import cn.caijiajia.customercenter.customer.service.events.CustomerAddressParseEvent;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.NonNull;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.SmartApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 接受地址解析事件，异步处理结果落库
 *
 * @author 黄士民
 * @date 2024/5/28 14:27
 */
@EnableAsync
@Service
public class CustomerAddressParseListener implements SmartApplicationListener {

    /**
     * uid + parseType作为key
     */
    private static final String LOCK_KEY = "customerAddressParseListener:%s:%s";
    @Resource
    @Lazy
    private DistributedLock distributedLock;
    @Resource
    @Lazy
    private ICustomerAddressParseService customerAddressParseService;

    @Async(value = "commonThreadPoolTaskExecutor")
    @Override
    public void onApplicationEvent(@NonNull ApplicationEvent event) {
        CustomerAddressParseEvent customerAddressParseEvent = (CustomerAddressParseEvent) event;
        CustomerAddressParseInfoBo customerAddressParseInfoBo = customerAddressParseEvent.getCustomerAddressParseInfoBo();
        String lockKey = String.format(LOCK_KEY, customerAddressParseInfoBo.getUid(), customerAddressParseInfoBo.getParseType());

        try {
            distributedLock.lock(lockKey);
            // 开始操作客户地址解析结果
            customerAddressParseService.saveOrUpdateUserAddressParseInfo(customerAddressParseInfoBo);
        } catch (Exception e) {
            LogUtil.warn("保存地址解析结果失败", "CustomerAddressParseListener", e, customerAddressParseInfoBo);
        } finally {
            distributedLock.unlock(lockKey);
        }

    }


    @Override
    public boolean supportsEventType(@NonNull Class<? extends ApplicationEvent> eventType) {
        return CustomerAddressParseEvent.class == eventType;
    }

    @Override
    public boolean supportsSourceType(Class<?> sourceType) {
        return CustomerAddressParseInfoBo.class == sourceType;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
