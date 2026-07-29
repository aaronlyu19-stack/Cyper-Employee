package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoanDef;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsLoanDef;

/**
 * cls_loan_def表数据迁移
 * @author admin
 *
 */
public class RDtClsLoanDef extends DBLargeReader<String, CasSGrayscaleClsLoanDef> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsLoanDef qCasLoanDef = QCasSGrayscaleClsLoanDef.casSGrayscaleClsLoanDef;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qCasLoanDef.loa_reg_id).from(qCasLoanDef);
	}

	@Override
	protected CasSGrayscaleClsLoanDef loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsLoanDef.class, key);
	}
}
