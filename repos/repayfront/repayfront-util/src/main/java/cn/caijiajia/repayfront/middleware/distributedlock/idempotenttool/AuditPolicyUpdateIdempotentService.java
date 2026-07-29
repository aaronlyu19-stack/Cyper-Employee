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
public class AuditPolicyUpdateIdempotentService {

    @Autowired
    private IPaymentDistributedLock distributedLock;

    public <T> T supplier(Supplier<T> supplier) {
        return distributedLock.lock(DistributedLockKeyCode.AUDIT_POLICY_UPDATE, "none", supplier);
    }
}
