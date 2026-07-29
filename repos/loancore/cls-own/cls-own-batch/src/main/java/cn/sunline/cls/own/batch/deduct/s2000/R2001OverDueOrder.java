package cn.sunline.cls.own.batch.deduct.s2000;

import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.batch.task.reader.db.DBReader;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QClsLoan;
import cn.sunline.common.KC;
import cn.sunline.dbs.KD;

/**
 * 逾期批量代收作业
 * 
 * @author pengjingbei
 */
public class R2001OverDueOrder extends DBLargeReader<String, ClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	QClsLoan q = QClsLoan.clsLoan;


	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		logger.debug("batchDate ------------" + KC.date.format(batchFacility.getSystemStatus().getBizDate(), KC.datetimePattern.DATE));
		return new JPAQueryFactory(em).select(q.billNo).from(q).where(q.overDueDate.isNotNull());

	}

	@Override
	protected ClsLoan loadItemByKey(String key) {
		return em.find(ClsLoan.class, key);
	}
}
