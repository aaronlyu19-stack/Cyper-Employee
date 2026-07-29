package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoanReg;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsLoanReg;

/**
 * cls_loan_reg表数据迁移
 * @author admin
 *
 */
public class RDtClsLoanReg extends DBLargeReader<String, CasSGrayscaleClsLoanReg> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsLoanReg qCasLoanReg = QCasSGrayscaleClsLoanReg.casSGrayscaleClsLoanReg;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qCasLoanReg.loa_reg_id).from(qCasLoanReg);
	}

	@Override
	protected CasSGrayscaleClsLoanReg loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsLoanReg.class, key);
	}
}
