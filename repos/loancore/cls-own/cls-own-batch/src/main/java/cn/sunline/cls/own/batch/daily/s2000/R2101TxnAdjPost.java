package cn.sunline.cls.own.batch.daily.s2000;

import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsTxnAdjReg;
import cn.sunline.cls.infrastructure.shared.model.QClsTxnAdjReg;
import cn.sunline.cls.param.enums.TxnAdjStatus;
import com.querydsl.jpa.impl.JPAQueryFactory;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;

/**
 * 调账申请读取
 * 
 * @author yuyang
 */
public class R2101TxnAdjPost extends DBReader<String, ClsTxnAdjReg> {
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	protected List<String> loadKeys() {
		QClsTxnAdjReg q = QClsTxnAdjReg.clsTxnAdjReg;
		return new JPAQueryFactory(em).select(q.txnAdjId).from(q).where(q.txnAdjStatus.eq(TxnAdjStatus.S)).fetch();
	}
	
	@Override
	protected ClsTxnAdjReg loadItemByKey(String key) {
		return em.find(ClsTxnAdjReg.class, key);
	}
}
