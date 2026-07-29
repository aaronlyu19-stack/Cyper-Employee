package cn.sunline.service.jpa;

import cn.sunline.BaseTest;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QClsTerm;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.SneakyThrows;
import org.junit.Test;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/9/9.
 */
@Profile("local")
public class JpaTest extends BaseTest {

    @PersistenceContext(unitName = "default")
    private EntityManager em;
    @Resource(name = "transactionManager")
    private PlatformTransactionManager dstManager;

    @Test
    public void test(){
        Thread t1 = new Thread(new TransactionRunner());
        Thread t2 = new Thread(new TransactionRunner());
        t1.start();
        t2.start();

        try {
            TimeUnit.SECONDS.sleep(100);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public class TransactionRunner implements Runnable {

        @Override
        public void run() {
            DefaultTransactionDefinition def = new DefaultTransactionDefinition();
            def.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
            TransactionStatus transaction = dstManager.getTransaction(def);

            QClsTerm qClsTerm=QClsTerm.clsTerm;
            String billNo = "EP202103041000035";
            String termId = "EP2021030410000350300";
            ClsTerm clsTerm=new JPAQueryFactory(em).selectFrom(qClsTerm).where(qClsTerm.billNo.eq(billNo),qClsTerm.termId.eq(termId)).fetchFirst();

            clsTerm.setPayFlag("Y");
            em.persist(clsTerm);

            try {
                TimeUnit.SECONDS.sleep(10);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            dstManager.commit(transaction);
        }
    }

}
