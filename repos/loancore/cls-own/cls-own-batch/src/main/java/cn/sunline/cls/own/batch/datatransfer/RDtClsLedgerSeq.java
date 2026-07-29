package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLedgerSeq;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsLedgerSeq;

/**
 * ClsLedgerSeq表数据迁移
 * @author admin
 *
 */
public class RDtClsLedgerSeq extends DBLargeReader<String, CasSGrayscaleClsLedgerSeq> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsLedgerSeq qClsLedgerSeq = QCasSGrayscaleClsLedgerSeq.casSGrayscaleClsLedgerSeq;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qClsLedgerSeq.evt_id).from(qClsLedgerSeq);
	}

	@Override
	protected CasSGrayscaleClsLedgerSeq loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsLedgerSeq.class, key);
	}
}
