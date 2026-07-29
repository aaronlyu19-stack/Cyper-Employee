package cn.caijiajia.channelcore.components.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * <pre>
 * 通用带事务方法
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/2/4
 */
@Service
public class BaseTxService {

    private final Logger log = LoggerFactory.getLogger(getClass());

    @Resource(name = "transactionManager")
    private PlatformTransactionManager dstManager;

    /**
     * 无返回值带事务
     *
     * @param t        对象
     * @param consumer 函数
     * @param <T>      入参泛型
     */
    public <T> void accept(T t, Consumer<T> consumer) {
        TransactionStatus transaction = this.openTransaction();
        try {
            consumer.accept(t);
        } catch (Exception e) {
            log.error("tx service accept error", e);
            this.dstManager.rollback(transaction);
            throw e;
        }
        this.dstManager.commit(transaction);
    }

    /**
     * 有返回值带事务
     *
     * @param t        对象
     * @param function 函数
     * @param <T>      入参泛型
     * @param <R>      出参泛型
     * @return R
     */
    public <T, R> R apply(T t, Function<T, R> function) {
        TransactionStatus transaction = this.openTransaction();
        R result;
        try {
            result = function.apply(t);
        } catch (Exception e) {
            log.error("tx service apply error", e);
            this.dstManager.rollback(transaction);
            throw e;
        }
        this.dstManager.commit(transaction);
        return result;
    }

    private TransactionStatus openTransaction() {
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        return dstManager.getTransaction(def);
    }
}
