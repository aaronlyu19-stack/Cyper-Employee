package cn.caijiajia.repayfront.middleware.distributedlock.idempotenttool;

import cn.caijiajia.repayfront.middleware.distributedlock.IPaymentDistributedLock;
import cn.caijiajia.repayfront.middleware.distributedlock.constants.DistributedLockKeyCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
@Component
public class RepayAuditSubmitIdempotentService {

    @Autowired
    private IPaymentDistributedLock distributedLock;

    public <T> T supplier(String bizSerial, Supplier<T> supplier) {
        return distributedLock.lock(DistributedLockKeyCode.REPAY_AUDIT_SUBMIT, bizSerial, supplier);
    }
}
