package cn.sunline.cls.own.batch.datatransfer;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;

import cn.sunline.batch.task.reader.db.DBLargeReader;
import cn.sunline.cls.infrastructure.shared.model.CasSGrayscaleClsLoanAccount;
import cn.sunline.cls.infrastructure.shared.model.QCasSGrayscaleClsLoanAccount;

/**
 * cls_loan表数据迁移
 * @author admin
 *
 */
public class RDtClsLoanAccount extends DBLargeReader<String, CasSGrayscaleClsLoanAccount> {
	private final Logger logger = LoggerFactory.getLogger(getClass());

	@PersistenceContext(unitName = "caijiajia") 
	private EntityManager em;
	QCasSGrayscaleClsLoanAccount qCasLoan = QCasSGrayscaleClsLoanAccount.casSGrayscaleClsLoanAccount;
	
	@Override
	protected JPAQuery<String> loadKeysJPAQuery() {
		return new JPAQueryFactory(em).select(qCasLoan.loa_act_no).from(qCasLoan);
	}

	@Override
	protected CasSGrayscaleClsLoanAccount loadItemByKey(String key) {
		return em.find(CasSGrayscaleClsLoanAccount.class, key);
	}
}
