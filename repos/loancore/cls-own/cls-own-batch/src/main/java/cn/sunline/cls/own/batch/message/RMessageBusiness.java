package cn.sunline.cls.own.batch.message;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.batch.utils.BatchStatusFacility;
import cn.sunline.cls.infrastructure.shared.model.ClsMessageRec;
import cn.sunline.cls.infrastructure.shared.model.QClsMessageRec;
import cn.sunline.common.KC;

/**
 * 查询消息记录表
 * 
 * @author huyc
 */
public class RMessageBusiness extends DBLargeReader<Long, ClsMessageRec> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private BatchStatusFacility batchFacility;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Value("#{env['limitCount']?:100000}")
	private long limitCount;
	
	QClsMessageRec  q = QClsMessageRec.clsMessageRec;


	@Override
	protected JPAQuery<Long> loadKeysJPAQuery() {
		logger.debug("batchDate ------------" + KC.date.format(batchFacility.getSystemStatus().getBizDate(), KC.datetimePattern.DATE));
		return new JPAQueryFactory(em).select(q.id).from(q).where(q.status.eq("F")).fetchAll();

	}

	@Override
	protected ClsMessageRec loadItemByKey(Long key) {
		return em.find(ClsMessageRec.class, key);
	}
}
