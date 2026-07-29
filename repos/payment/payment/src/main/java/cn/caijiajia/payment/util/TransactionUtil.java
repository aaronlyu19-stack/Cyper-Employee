package cn.caijiajia.payment.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

public abstract class TransactionUtil {

	protected Logger logger = LoggerFactory.getLogger(this.getClass());

    public abstract<T> void excute(T t);

    public <T> void transaction(DataSourceTransactionManager transactionManager,T t){
    	DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        TransactionStatus status = transactionManager.getTransaction(def);
		try {
			excute(t);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			logger.error("事务回滚:"+this.getClass().getName(),e);
			throw e;
		}
    }
}
