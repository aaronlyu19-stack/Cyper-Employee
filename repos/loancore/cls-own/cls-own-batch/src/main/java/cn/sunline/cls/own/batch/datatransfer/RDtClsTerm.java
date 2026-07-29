package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsTerm;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsTerm;

/**
 * ClsTerm表数据迁移
 * @author admin
 *
 */
public class RDtClsTerm extends DBLargeReader<String, CasSGrayscaleClsTerm> {
	private final Logger logger = LoggerFactory.getLogger(getClass());
    
	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsTerm qClsTerm = QCasSGrayscaleClsTerm.casSGrayscaleClsTerm;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qClsTerm.trm_id).from(qClsTerm);
	}

	@Override
	protected CasSGrayscaleClsTerm loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsTerm.class, key);
	}
}
