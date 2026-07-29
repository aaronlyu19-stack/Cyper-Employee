package cn.caijiajia.payment.service.middleware.distributedlock.idempotenttool;

import cn.caijiajia.payment.service.middleware.distributedlock.IPaymentDistributedLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
@Component
public class CreditRepayIdempotentService {

    @Autowired
    private IPaymentDistributedLock distributedLock;

    public <T> T supplier(String bizSerial, Supplier<T> supplier) {
        return distributedLock.lock("creditRepay", bizSerial, supplier);
    }
}
