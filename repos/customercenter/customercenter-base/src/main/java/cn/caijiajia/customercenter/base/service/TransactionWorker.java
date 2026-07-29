package cn.caijiajia.customercenter.base.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

/**
 * 手动事务工具类
 *
 * @author 黄昊
 * @date 2024/5/1 1:54 PM
 */
@Slf4j
public abstract class TransactionWorker {
    public abstract <T> void execute(T t);

    /**
     * 在给定的数据源事务管理器下执行事务操作。不会抛出异常
     *
     * @param txManager 事务管理器，负责管理事务的开始、提交或回滚。
     * @param t         执行事务操作时需要传递的对象，其类型为泛型 T。
     * @param <T>       执行操作时的泛型类型。
     */
    public <T> void transaction(DataSourceTransactionManager txManager, T t) {
        // 定义事务属性，设置事务传播行为为 必需（PROPAGATION_REQUIRED）
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

        // 获取事务状态
        TransactionStatus status = txManager.getTransaction(def);
        try {
            // 执行事务操作
            execute(t);
            // 提交事务
            txManager.commit(status);
        } catch (Exception e) {
            // 发生异常时回滚事务
            txManager.rollback(status);
            log.error("事务回滚:" + this.getClass().getName(), e);
        }
    }

    /**
     * 在给定的数据源事务管理器下执行事务操作。会抛出异常
     *
     * @param txManager 事务管理器，负责管理事务的开始、提交或回滚。
     * @param t         执行事务操作时需要传递的对象，其类型为泛型 T。
     * @param <T>       执行操作时的泛型类型。
     */
    public <T> void transactionThrowException(DataSourceTransactionManager txManager, T t) {
        // 定义事务属性，设置事务传播行为为 必需（PROPAGATION_REQUIRED）
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);

        // 获取事务状态
        TransactionStatus status = txManager.getTransaction(def);
        try {
            // 执行事务操作
            execute(t);
            // 提交事务
            txManager.commit(status);
        } catch (Exception e) {
            // 发生异常时回滚事务
            txManager.rollback(status);
            log.error("事务回滚:" + this.getClass().getName(), e);
            throw e;
        }
    }

    /**
     * 在给定的数据源事务管理器下执行事务操作，并返回事务操作结果。
     *
     * @param txManager 事务管理器，负责管理事务的开始、提交或回滚。
     * @param t         传递给 execute 方法的对象，该方法具体执行事务内的业务逻辑。
     * @param <T>       执行方法中需要的参数类型。
     * @return 布尔值，表示事务是否成功提交。成功提交返回 true，若发生异常则返回 false。
     */
    public <T> Boolean transactionWithResult(DataSourceTransactionManager txManager, T t) {
        // 定义事务属性，设置传播行为为必需（PROPAGATION_REQUIRED）
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        // 获取事务状态
        TransactionStatus status = txManager.getTransaction(def);
        try {
            // 执行事务内的业务逻辑
            execute(t);
            // 提交事务
            txManager.commit(status);
        } catch (Exception e) {
            // 发生异常，回滚事务
            txManager.rollback(status);
            log.error("事务回滚:" + this.getClass().getName(), e);
            return false;
        }
        return true;
    }
}
