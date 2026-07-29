package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsTermTag;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsTermTag;

/**
 * ClsTermTag表数据迁移
 * @author admin
 *
 */
public class RDtClsTermTag extends DBLargeReader<String, CasSGrayscaleClsTermTag> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsTermTag qClsTermTag = QCasSGrayscaleClsTermTag.casSGrayscaleClsTermTag;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qClsTermTag.trm_id).from(qClsTermTag);
	}

	@Override
	protected CasSGrayscaleClsTermTag loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsTermTag.class, key);
	}
}
