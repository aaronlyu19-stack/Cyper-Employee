package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoan;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsLoan;

/**
 * cls_loan表数据迁移
 * @author admin
 *
 */
public class RDtClsLoan extends DBLargeReader<String, CasSGrayscaleClsLoan> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsLoan qCasLoan = QCasSGrayscaleClsLoan.casSGrayscaleClsLoan;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qCasLoan.bil_no).from(qCasLoan);
	}

	@Override
	protected CasSGrayscaleClsLoan loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsLoan.class, key);
	}
}
